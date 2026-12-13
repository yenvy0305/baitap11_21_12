package vn.iotstar.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
	private Long id;

	@NotBlank
	private String username;

	@Email
	@NotBlank
	private String email;

	@NotBlank
	private String fullName;
	private String images;
	private String phone;

	private Long roleId;
	private String roleName;
	private boolean enabled;
	private LocalDateTime createdAt;
	private long productCount;
	private String password;
}
