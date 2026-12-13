package vn.iotstar.config;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cloudinary.Cloudinary;

@Configuration
public class CloudinaryConfig {
	@Bean
	@ConditionalOnProperty(name = "cloudinary.enabled", havingValue = "true")
	Cloudinary cloudinary(
			@Value("${cloudinary.cloud-name:}") String cloudName,
			@Value("${cloudinary.api-key:}") String apiKey,
			@Value("${cloudinary.api-secret:}") String apiSecret) {
		if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
			throw new IllegalStateException("CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY và CLOUDINARY_API_SECRET cần được cấu hình.");
		}
		return new Cloudinary(Map.of("cloud_name", cloudName, "api_key", apiKey, "api_secret", apiSecret));
	}
}
