package vn.iotstar.web;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.databind.ObjectMapper;
import vn.iotstar.dto.SupportChatDTO;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.VirtualAssistantService;

@Component
public class VirtualAssistantWebSocketHandler extends TextWebSocketHandler {
	private final ObjectMapper objectMapper;
	private final UserRepository userRepository;
	private final VirtualAssistantService assistantService;

	public VirtualAssistantWebSocketHandler(ObjectMapper objectMapper, UserRepository userRepository,
			VirtualAssistantService assistantService) {
		this.objectMapper = objectMapper;
		this.userRepository = userRepository;
		this.assistantService = assistantService;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		Principal principal = session.getPrincipal();
		boolean isCustomer = principal != null && userRepository
				.findByUsernameIgnoreCaseOrEmailIgnoreCase(principal.getName(), principal.getName())
				.map(user -> "USER".equalsIgnoreCase(user.getRole().getName())).orElse(false);
		if (!isCustomer) session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Cần đăng nhập tài khoản khách hàng."));
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
		try {
			SupportChatDTO.Incoming incoming = objectMapper.readValue(textMessage.getPayload(), SupportChatDTO.Incoming.class);
			String answer = assistantService.answer(incoming == null ? null : incoming.content());
			String json = objectMapper.writeValueAsString(new AssistantReply("Trợ lý ảo", answer, LocalDateTime.now()));
			synchronized (session) { if (session.isOpen()) session.sendMessage(new TextMessage(json)); }
		} catch (IOException ex) {
			synchronized (session) {
				if (session.isOpen()) session.sendMessage(new TextMessage("{\"error\":\"Tin nhắn không hợp lệ.\"}"));
			}
		}
	}

	private record AssistantReply(String senderName, String content, LocalDateTime sentAt) {}
}
