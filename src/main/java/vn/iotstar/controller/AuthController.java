package vn.iotstar.controller;

import jakarta.validation.Valid;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.dto.VerifyOtpDTO;
import vn.iotstar.service.AuthService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Objects;

@Controller
public class AuthController {
	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}

	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("registerDTO", new RegisterDTO());
		return "auth/register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO dto,
			BindingResult result, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return "auth/register";
		}
		try {
			authService.register(dto);
			redirect.addAttribute("email", dto.getEmail());
			redirect.addFlashAttribute("success", "Mã xác nhận đã được gửi đến email của bạn.");
			return "redirect:/verify-otp";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			result.reject("register.error", ex.getMessage());
			return "auth/register";
		}
	}

	@GetMapping("/verify-otp")
	public String verifyPage(@RequestParam(required = false) String email, Model model) {
		VerifyOtpDTO dto = new VerifyOtpDTO();
		dto.setEmail(email);
		model.addAttribute("verifyOtpDTO", dto);
		return "auth/verify-otp";
	}

	@PostMapping("/verify-otp")
	public String verify(@Valid @ModelAttribute("verifyOtpDTO") VerifyOtpDTO dto,
			BindingResult result, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return "auth/verify-otp";
		}
		if (!authService.verifyRegister(dto.getEmail(), dto.getOtp())) {
			result.reject("otp.error", "Mã OTP không hợp lệ, đã hết hạn hoặc vượt quá số lần thử.");
			return "auth/verify-otp";
		}
		return "redirect:/login?verified=true";
	}

	@PostMapping("/resend-register-otp")
	public String resend(@RequestParam String email, RedirectAttributes redirect) {
		try {
			authService.resendRegisterOtp(email);
			redirect.addFlashAttribute("success", "Mã xác nhận mới đã được gửi.");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			redirect.addFlashAttribute("errorMessage", ex.getMessage());
		}
		redirect.addAttribute("email", email);
		return "redirect:/verify-otp";
	}

	@GetMapping("/forgot-password")
	public String forgot(Model model) {
		model.addAttribute("forgotPasswordDTO", new ForgotPasswordDTO());
		return "auth/forgot-password";
	}

	@PostMapping("/forgot-password")
	public String forgot(@Valid @ModelAttribute("forgotPasswordDTO") ForgotPasswordDTO dto,
			BindingResult result, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return "auth/forgot-password";
		}
		try {
			authService.forgotPassword(dto.getEmail());
			redirect.addAttribute("email", dto.getEmail());
			redirect.addFlashAttribute("success", "Mã OTP đặt lại mật khẩu đã được gửi.");
			return "redirect:/reset-password";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			result.reject("forgot.error", ex.getMessage());
			return "auth/forgot-password";
		}
	}

	@GetMapping("/reset-password")
	public String resetPage(@RequestParam(required = false) String email, Model model) {
		ResetPasswordDTO dto = new ResetPasswordDTO();
		dto.setEmail(email);
		model.addAttribute("resetPasswordDTO", dto);
		return "auth/reset-password";
	}

	@PostMapping("/reset-password")
	public String reset(@Valid @ModelAttribute("resetPasswordDTO") ResetPasswordDTO dto,
			BindingResult result, RedirectAttributes redirect) {
		if (!Objects.equals(dto.getPassword(), dto.getConfirmPassword())) {
			result.reject("password.error", "Mật khẩu xác nhận không khớp.");
		}
		if (result.hasErrors()) {
			return "auth/reset-password";
		}
		if (!authService.resetPassword(dto.getEmail(), dto.getOtp(), dto.getPassword())) {
			result.reject("otp.error", "OTP không hợp lệ, đã hết hạn hoặc vượt quá số lần thử.");
			return "auth/reset-password";
		}
		return "redirect:/login?reset=true";
	}
}
