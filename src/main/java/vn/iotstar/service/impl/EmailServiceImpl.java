package vn.iotstar.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import vn.iotstar.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {
	private final JavaMailSender mailSender;
	private final String fromAddress;

	public EmailServiceImpl(JavaMailSender mailSender,
			@Value("${spring.mail.username:}") String fromAddress) {
		this.mailSender = mailSender;
		this.fromAddress = fromAddress;
	}

	@Override
	public void sendOtp(String email, String otp, String subject) {
		if (fromAddress.isBlank()) {
			throw new IllegalStateException("Cấu hình MAIL_USERNAME và MAIL_PASSWORD trong file .env trước khi gửi OTP.");
		}
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(email);
		message.setSubject(subject);
		message.setText("""
				Xin chào,

				Mã xác nhận của bạn là: %s
				Mã có hiệu lực trong 5 phút và chỉ sử dụng một lần.

				Nếu bạn không yêu cầu thao tác này, hãy bỏ qua email.
				""".formatted(otp));
		try {
			mailSender.send(message);
		} catch (MailException ex) {
			throw new IllegalStateException("Không gửi được email OTP. Kiểm tra cấu hình SMTP trong .env.", ex);
		}
	}
}
