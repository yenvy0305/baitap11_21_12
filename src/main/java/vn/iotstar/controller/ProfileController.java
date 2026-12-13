package vn.iotstar.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.iotstar.dto.ProfileForm;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProfileService;

@Controller
@RequestMapping("/account/profile")
public class ProfileController {
	private final ProfileService profileService;

	public ProfileController(ProfileService profileService) {
		this.profileService = profileService;
	}

	@GetMapping
	public String edit(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
		model.addAttribute("profileForm", profileService.findForm(currentUser.getId()));
		return "account/profile";
	}

	@PostMapping
	public String update(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
			@AuthenticationPrincipal CustomUserDetails currentUser, Model model,
			RedirectAttributes redirect) {
		if (result.hasErrors()) {
			restoreReadOnlyFields(form, currentUser.getId());
			return "account/profile";
		}
		try {
			profileService.update(currentUser.getId(), form);
			redirect.addFlashAttribute("success", "Đã cập nhật trang cá nhân.");
			return "redirect:/account/profile";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			result.reject("profile.error", ex.getMessage());
			restoreReadOnlyFields(form, currentUser.getId());
			return "account/profile";
		}
	}

	private void restoreReadOnlyFields(ProfileForm form, Long userId) {
		ProfileForm saved = profileService.findForm(userId);
		form.setUsername(saved.getUsername());
		form.setEmail(saved.getEmail());
		form.setImages(saved.getImages());
	}
}
