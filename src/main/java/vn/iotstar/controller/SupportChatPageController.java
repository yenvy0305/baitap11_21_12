package vn.iotstar.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import vn.iotstar.security.CustomUserDetails;

@Controller
public class SupportChatPageController {
	@GetMapping("/support/chat")
	@PreAuthorize("hasRole('USER')")
	public String chooseSupportMode() {
		return "support/choose";
	}

	@GetMapping("/support/human")
	@PreAuthorize("hasRole('USER')")
	public String customerChat(@AuthenticationPrincipal CustomUserDetails user, Model model) {
		model.addAttribute("customerId", user.getId());
		model.addAttribute("customerName", user.getFullName());
		return "support/chat";
	}

	@GetMapping("/support/assistant")
	@PreAuthorize("hasRole('USER')")
	public String assistantChat() {
		return "support/assistant";
	}

	@GetMapping("/support/inbox")
	@PreAuthorize("hasRole('ADMIN')")
	public String adminInbox() {
		return "support/inbox";
	}
}
