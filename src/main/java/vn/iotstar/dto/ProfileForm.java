package vn.iotstar.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileForm {
	@NotBlank(message = "Họ và tên không được để trống.")
	@Size(max = 150, message = "Họ và tên tối đa 150 ký tự.")
	private String fullName;

	@Pattern(regexp = "^$|^(0\\d{9}|\\+84\\d{9})$", message = "Số điện thoại cần có dạng 0xxxxxxxxx hoặc +84xxxxxxxxx.")
	private String phone;

	private String username;
	private String email;
	private String images;
	private String currentPassword;
	private String newPassword;
	private String confirmPassword;
	private MultipartFile avatar;
}
