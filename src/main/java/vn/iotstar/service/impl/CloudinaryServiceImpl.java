package vn.iotstar.service.impl;

import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;

import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.CloudinaryUploadResult;

@Service
public class CloudinaryServiceImpl implements CloudinaryService {
	private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
	private final ObjectProvider<Cloudinary> cloudinaryProvider;

	public CloudinaryServiceImpl(ObjectProvider<Cloudinary> cloudinaryProvider) {
		this.cloudinaryProvider = cloudinaryProvider;
	}

	@Override
	public CloudinaryUploadResult upload(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Vui lòng chọn ảnh sản phẩm.");
		}
		if (file.getSize() > MAX_IMAGE_BYTES) {
			throw new IllegalArgumentException("Ảnh không được vượt quá 5 MB.");
		}
		String contentType = file.getContentType();
		if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
			throw new IllegalArgumentException("Chỉ chấp nhận tệp hình ảnh.");
		}
		Cloudinary cloudinary = cloudinaryProvider.getIfAvailable();
		if (cloudinary == null) {
			throw new IllegalStateException("Cloudinary chưa được cấu hình. Thêm thông tin CLOUDINARY_* vào .env.");
		}
		try {
			Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
					Map.of("folder", "ute-fashion/products", "resource_type", "image"));
			return new CloudinaryUploadResult(String.valueOf(result.get("secure_url")),
					String.valueOf(result.get("public_id")));
		} catch (Exception ex) {
			throw new IllegalStateException("Tải ảnh lên Cloudinary thất bại.", ex);
		}
	}

	@Override
	public void delete(String publicId) {
		if (publicId == null || publicId.isBlank()) {
			return;
		}
		Cloudinary cloudinary = cloudinaryProvider.getIfAvailable();
		if (cloudinary == null) {
			throw new IllegalStateException("Cloudinary chưa được cấu hình để xóa ảnh.");
		}
		try {
			cloudinary.uploader().destroy(publicId, Map.of("resource_type", "image"));
		} catch (Exception ex) {
			throw new IllegalStateException("Xóa ảnh trên Cloudinary thất bại.", ex);
		}
	}
}
