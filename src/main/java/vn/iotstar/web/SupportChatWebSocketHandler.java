package vn.iotstar.web;

import java.io.IOException;
import java.security.Principal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.databind.ObjectMapper;

import vn.iotstar.dto.SupportChatDTO;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.SupportChatService;

@Component
public class SupportChatWebSocketHandler extends TextWebSocketHandler {
	private final ObjectMapper objectMapper;
	private final UserRepository userRepository;
	private final SupportChatService chatService;
	private final ConcurrentHashMap<Long, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();

	public SupportChatWebSocketHandler(ObjectMapper objectMapper, UserRepository userRepository,
			SupportChatService chatService) {
		this.objectMapper = objectMapper;
		this.userRepository = userRepository;
		this.chatService = chatService;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		Long customerId = roomId(session);
		User account = account(session.getPrincipal());
		if (customerId == null || account == null || !chatService.isCustomer(customerId)
				|| (!"ADMIN".equalsIgnoreCase(account.getRole().getName())
						&& !account.getId().equals(customerId))) {
			session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Không có quyền vào phòng chat."));
			return;
		}
		session.getAttributes().put("customerId", customerId);
		rooms.computeIfAbsent(customerId, ignored -> new CopyOnWriteArraySet<>()).add(session);
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
		Object roomValue = session.getAttributes().get("customerId");
		User sender = account(session.getPrincipal());
		if (!(roomValue instanceof Long customerId) || sender == null) {
			session.close(CloseStatus.NOT_ACCEPTABLE);
			return;
		}
		try {
			SupportChatDTO.Incoming incoming = objectMapper.readValue(textMessage.getPayload(), SupportChatDTO.Incoming.class);
			if (incoming == null) {
				sendError(session, "Tin nhắn không hợp lệ.");
				return;
			}
			SupportChatDTO.Message saved = chatService.save(customerId, sender.getId(), incoming.content());
			TextMessage outgoing = new TextMessage(objectMapper.writeValueAsString(saved));
			for (WebSocketSession recipient : rooms.getOrDefault(customerId, Set.of())) {
				if (recipient.isOpen()) {
					synchronized (recipient) { recipient.sendMessage(outgoing); }
				}
			}
		} catch (IllegalArgumentException ex) {
			sendError(session, ex.getMessage());
		} catch (IOException ex) {
			sendError(session, "Không thể xử lý tin nhắn.");
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		Object roomValue = session.getAttributes().get("customerId");
		if (roomValue instanceof Long customerId) {
			Set<WebSocketSession> sessions = rooms.get(customerId);
			if (sessions != null) {
				sessions.remove(session);
				if (sessions.isEmpty()) rooms.remove(customerId, sessions);
			}
		}
	}

	private User account(Principal principal) {
		if (principal == null) return null;
		return userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(principal.getName(), principal.getName())
				.orElse(null);
	}

	private Long roomId(WebSocketSession session) {
		String path = session.getUri() == null ? "" : session.getUri().getPath();
		try { return Long.valueOf(path.substring(path.lastIndexOf('/') + 1)); }
		catch (RuntimeException ex) { return null; }
	}

	private void sendError(WebSocketSession session, String message) throws IOException {
		if (session.isOpen()) {
			synchronized (session) {
				session.sendMessage(new TextMessage(objectMapper.writeValueAsString(java.util.Map.of("error", message))));
			}
		}
	}
}
