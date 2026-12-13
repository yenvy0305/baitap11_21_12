package vn.iotstar.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductDTO {
	private Long id;

	@NotBlank(message = "Tên sản phẩm không được để trống")
	private String name;

	private String description;

	@NotNull(message = "Giá không được để trống")
	@DecimalMin(value = "0.0", message = "Giá phải lớn hơn hoặc bằng 0")
	private BigDecimal price;

	@NotNull(message = "Vui lòng chọn danh mục.")
	private Long categoryId;
	private String categoryName;

	@Min(value = 0, message = "Số lượng tồn kho không được âm.")
	private int stockQuantity;

	@NotNull(message = "Vui lòng chọn trạng thái sản phẩm.")
	private vn.iotstar.entity.ProductStatus status = vn.iotstar.entity.ProductStatus.ACTIVE;

	private String imageUrl;
	private Long userId;
	private String username;
	private LocalDateTime createdAt;
	private MultipartFile image;
}
