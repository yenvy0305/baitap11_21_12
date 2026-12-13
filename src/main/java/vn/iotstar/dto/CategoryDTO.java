package vn.iotstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryDTO {
	private Long id;

	@NotBlank(message = "Tên danh mục không được để trống.")
	@Size(max = 100, message = "Tên danh mục tối đa 100 ký tự.")
	private String name;

	@Size(max = 500, message = "Mô tả danh mục tối đa 500 ký tự.")
	private String description;
	private boolean active = true;
	private long productCount;
}
