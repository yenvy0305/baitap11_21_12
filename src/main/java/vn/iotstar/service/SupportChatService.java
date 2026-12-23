package vn.iotstar.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.SupportChatDTO;
import vn.iotstar.entity.SupportMessage;
import vn.iotstar.entity.User;
import vn.iotstar.repository.SupportMessageRepository;
import vn.iotstar.repository.UserRepository;

@Service
public class SupportChatService {
	private final SupportMessageRepository messageRepository;
	private final UserRepository userRepository;

	public SupportChatService(SupportMessageRepository messageRepository, UserRepository userRepository) {
		this.messageRepository = messageRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<SupportChatDTO.Message> history(Long customerId) {
		return messageRepository.findByCustomerIdOrderBySentAtAsc(customerId).stream()
				.map(this::toMessage).toList();
	}

	@Transactional
	public SupportChatDTO.Message save(Long customerId, Long senderId, String content) {
		String cleanContent = content == null ? "" : content.trim();
		if (cleanContent.isEmpty() || cleanContent.length() > 2000) {
			throw new IllegalArgumentException("Tin nhắn phải có từ 1 đến 2000 ký tự.");
		}
		User customer = userRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng."));
		User sender = userRepository.findById(senderId)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người gửi."));
		SupportMessage message = new SupportMessage();
		message.setCustomer(customer);
		message.setSender(sender);
		message.setContent(cleanContent);
		return toMessage(messageRepository.save(message));
	}

	@Transactional(readOnly = true)
	public List<SupportChatDTO.Room> rooms() {
		List<SupportChatDTO.Room> rooms = new ArrayList<>();
		for (Long customerId : messageRepository.findCustomerIdsWithMessages()) {
			User customer = userRepository.findById(customerId).orElse(null);
			List<SupportMessage> latest = messageRepository.findTop1ByCustomerIdOrderBySentAtDesc(customerId);
			if (customer != null && !latest.isEmpty()) {
				SupportMessage message = latest.get(0);
				rooms.add(new SupportChatDTO.Room(customerId, customer.getFullName(), customer.getUsername(),
						message.getContent(), message.getSentAt()));
			}
		}
		rooms.sort(Comparator.comparing(SupportChatDTO.Room::latestAt).reversed());
		return rooms;
	}

	@Transactional(readOnly = true)
	public boolean isCustomer(Long userId) {
		return userRepository.findById(userId)
				.map(user -> "USER".equalsIgnoreCase(user.getRole().getName())).orElse(false);
	}

	private SupportChatDTO.Message toMessage(SupportMessage message) {
		return new SupportChatDTO.Message(message.getId(), message.getCustomer().getId(),
				message.getSender().getId(), message.getSender().getFullName(),
				message.getSender().getRole().getName(), message.getContent(), message.getSentAt());
	}
}
