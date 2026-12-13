package vn.iotstar.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AvatarResourceConfig implements WebMvcConfigurer {
	private final String avatarDirectory;

	public AvatarResourceConfig(@Value("${app.upload.avatar-dir:uploads/avatars}") String avatarDirectory) {
		this.avatarDirectory = avatarDirectory;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		Path path = Paths.get(avatarDirectory).toAbsolutePath().normalize();
		String location = path.toUri().toString();
		if (!location.endsWith("/")) {
			location += "/";
		}
		registry.addResourceHandler("/uploads/avatars/**").addResourceLocations(location);
	}
}
