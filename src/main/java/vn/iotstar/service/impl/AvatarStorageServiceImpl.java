package vn.iotstar.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.service.AvatarStorageService;

@Service
public class AvatarStorageServiceImpl implements AvatarStorageService {
	private static final long MAX_IMAGE_BYTES = 2L * 1024 * 1024;
	private static final Map<String, String> EXTENSIONS = Map.of(
			"image/jpeg", ".jpg",
			"image/png", ".png",
			"image/webp", ".webp");
	private final Path avatarDirectory;

	public AvatarStorageServiceImpl(@Value("${app.upload.avatar-dir:uploads/avatars}") String avatarDirectory) {
		this.avatarDirectory = Paths.get(avatarDirectory).toAbsolutePath().normalize();
	}

	@Override
	public String store(MultipartFile image) {
		if (image == null || image.isEmpty()) {
			return null;
		}
		if (image.getSize() > MAX_IMAGE_BYTES) {
			throw new IllegalArgumentException("Ảnh đại diện không được vượt quá 2 MB.");
		}
		String extension = EXTENSIONS.get(image.getContentType());
		if (extension == null) {
			throw new IllegalArgumentException("Ảnh đại diện chỉ hỗ trợ định dạng JPG, PNG hoặc WEBP.");
		}

		String filename = UUID.randomUUID() + extension;
		try {
			Files.createDirectories(avatarDirectory);
			Path destination = avatarDirectory.resolve(filename).normalize();
			try (InputStream input = image.getInputStream()) {
				Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
			}
			return "/uploads/avatars/" + filename;
		} catch (IOException ex) {
			throw new IllegalStateException("Không lưu được ảnh đại diện trên máy chủ.", ex);
		}
	}

	@Override
	public void delete(String imageUrl) {
		if (imageUrl == null || !imageUrl.startsWith("/uploads/avatars/")) {
			return;
		}
		String filename = imageUrl.substring("/uploads/avatars/".length());
		Path imagePath = avatarDirectory.resolve(filename).normalize();
		if (!imagePath.getParent().equals(avatarDirectory)) {
			return;
		}
		try {
			Files.deleteIfExists(imagePath);
		} catch (IOException ex) {
			throw new IllegalStateException("Không xóa được ảnh đại diện cũ.", ex);
		}
	}
}
