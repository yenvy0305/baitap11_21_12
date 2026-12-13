package vn.iotstar.service.impl;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.OtpService;

@Service
public class AuthServiceImpl implements AuthService {
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final OtpService otpService;

	public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
			PasswordEncoder passwordEncoder, OtpService otpService) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		this.otpService = otpService;
	}

	@Override
	@Transactional
	public void register(RegisterDTO dto) {
		String username = normalize(dto.getUsername());
		String email = normalize(dto.getEmail());
		if (userRepository.existsByUsernameIgnoreCase(username)) {
			throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
		}
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new IllegalArgumentException("Email đã được sử dụng.");
		}
		if (!dto.getPassword().equals(dto.getConfirmPassword())) {
			throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
		}

		Role userRole = roleRepository.findByNameIgnoreCase("USER")
				.orElseThrow(() -> new IllegalStateException("Chưa khởi tạo role USER."));
		User user = new User();
		user.setUsername(username);
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setFullName(dto.getFullName().trim());
		user.setImages("/images/avatar-user.svg");
		user.setRole(userRole);
		user.setEnabled(false);
		userRepository.save(user);
		otpService.sendRegisterOtp(email);
	}

	@Override
	@Transactional
	public boolean verifyRegister(String email, String otp) {
		User user = userRepository.findByEmailIgnoreCase(normalize(email)).orElse(null);
		if (user == null || user.isEnabled() || !otpService.verifyRegisterOtp(email, otp)) {
			return false;
		}
		user.setEnabled(true);
		return true;
	}

	@Override
	@Transactional
	public void resendRegisterOtp(String email) {
		User user = userRepository.findByEmailIgnoreCase(normalize(email))
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản chờ xác nhận."));
		if (user.isEnabled()) {
			throw new IllegalArgumentException("Tài khoản này đã được xác nhận.");
		}
		otpService.sendRegisterOtp(user.getEmail());
	}

	@Override
	@Transactional
	public void forgotPassword(String email) {
		String normalizedEmail = normalize(email);
		User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
				.orElseThrow(() -> new IllegalArgumentException("Email chưa được đăng ký."));
		if (!user.isEnabled()) {
			throw new IllegalArgumentException("Tài khoản chưa được xác nhận OTP.");
		}
		otpService.sendResetPasswordOtp(normalizedEmail);
	}

	@Override
	@Transactional
	public boolean resetPassword(String email, String otp, String password) {
		String normalizedEmail = normalize(email);
		User user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
		if (user == null || !user.isEnabled() || !otpService.verifyResetPasswordOtp(normalizedEmail, otp)) {
			return false;
		}
		user.setPassword(passwordEncoder.encode(password));
		return true;
	}

	private String normalize(String value) {
		return value.trim().toLowerCase(Locale.ROOT);
	}
}
