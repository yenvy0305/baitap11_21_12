package vn.iotstar.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.entity.OtpToken;
import vn.iotstar.repository.OtpTokenRepository;
import vn.iotstar.service.EmailService;
import vn.iotstar.service.OtpService;

@Service
public class OtpServiceImpl implements OtpService {
	private static final int MAX_ATTEMPTS = 5;
	private static final int OTP_MINUTES = 5;
	private final OtpTokenRepository tokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final SecureRandom random = new SecureRandom();

	public OtpServiceImpl(OtpTokenRepository tokenRepository, PasswordEncoder passwordEncoder,
			EmailService emailService) {
		this.tokenRepository = tokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
	}

	@Override
	@Transactional
	public void sendRegisterOtp(String email) {
		send(email, "REGISTER", "UTE Fashion - Xác nhận đăng ký");
	}

	@Override
	@Transactional
	public void sendResetPasswordOtp(String email) {
		send(email, "RESET_PASSWORD", "UTE Fashion - Đặt lại mật khẩu");
	}

	private void send(String email, String type, String subject) {
		String normalizedEmail = normalize(email);
		tokenRepository.deleteByEmailAndType(normalizedEmail, type);
		String otp = "%06d".formatted(random.nextInt(1_000_000));
		OtpToken token = new OtpToken();
		token.setEmail(normalizedEmail);
		token.setOtpHash(passwordEncoder.encode(otp));
		token.setType(type);
		token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_MINUTES));
		token.setAttempts(0);
		token.setUsed(false);
		token.setCreatedAt(LocalDateTime.now());
		tokenRepository.save(token);
		emailService.sendOtp(normalizedEmail, otp, subject);
	}

	@Override
	@Transactional
	public boolean verifyRegisterOtp(String email, String otp) {
		return verify(email, otp, "REGISTER");
	}

	@Override
	@Transactional
	public boolean verifyResetPasswordOtp(String email, String otp) {
		return verify(email, otp, "RESET_PASSWORD");
	}

	private boolean verify(String email, String otp, String type) {
		OtpToken token = tokenRepository
				.findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(normalize(email), type)
				.orElse(null);
		if (token == null || token.getExpiresAt().isBefore(LocalDateTime.now())
				|| token.getAttempts() >= MAX_ATTEMPTS) {
			return false;
		}

		token.setAttempts(token.getAttempts() + 1);
		if (!passwordEncoder.matches(otp, token.getOtpHash())) {
			tokenRepository.save(token);
			return false;
		}
		token.setUsed(true);
		tokenRepository.save(token);
		return true;
	}

	private String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
