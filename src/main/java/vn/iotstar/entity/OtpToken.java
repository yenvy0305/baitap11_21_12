package vn.iotstar.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "otp_tokens", indexes = {
		@Index(name = "idx_otp_email_type", columnList = "email,token_type")
})
@Getter
@Setter
@NoArgsConstructor
public class OtpToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String email;

	@Column(nullable = false, length = 100)
	private String otpHash;

	@Column(name = "token_type", nullable = false, length = 30)
	private String type;

	@Column(nullable = false)
	private LocalDateTime expiresAt;

	@Column(nullable = false)
	private int attempts;

	@Column(nullable = false)
	private boolean used;

	@Column(nullable = false)
	private LocalDateTime createdAt;
}
