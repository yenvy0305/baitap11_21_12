package vn.iotstar.dto;

import java.time.LocalDateTime;

public final class SupportChatDTO {
	private SupportChatDTO() {}

	public record Incoming(String content) {}
	public record Message(Long id, Long customerId, Long senderId, String senderName,
			String senderRole, String content, LocalDateTime sentAt) {}
	public record Room(Long customerId, String customerName, String username,
			String latestMessage, LocalDateTime latestAt) {}
}
