package vn.iotstar.controller;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.iotstar.dto.SupportChatDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.SupportChatService;

@RestController
@RequestMapping("/api/support")
public class SupportChatController {
	private final SupportChatService chatService;

	public SupportChatController(SupportChatService chatService) {
		this.chatService = chatService;
	}

	@GetMapping("/me/messages")
	@PreAuthorize("hasRole('USER')")
	public List<SupportChatDTO.Message> myMessages(@AuthenticationPrincipal CustomUserDetails user) {
		return chatService.history(user.getId());
	}

	@GetMapping("/rooms")
	@PreAuthorize("hasRole('ADMIN')")
	public List<SupportChatDTO.Room> rooms() {
		return chatService.rooms();
	}

	@GetMapping("/rooms/{customerId}/messages")
	@PreAuthorize("hasRole('ADMIN')")
	public List<SupportChatDTO.Message> roomMessages(@PathVariable Long customerId) {
		if (!chatService.isCustomer(customerId)) throw new AccessDeniedException("Không tìm thấy khách hàng.");
		return chatService.history(customerId);
	}
}
