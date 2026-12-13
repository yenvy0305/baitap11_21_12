package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import vn.iotstar.entity.Role;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductStatus;
import vn.iotstar.entity.User;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initializeLoginDemo(
			RoleRepository roleRepository,
			UserRepository userRepository,
			CategoryRepository categoryRepository,
			ProductRepository productRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.seed.admin.username:admin}") String adminUsername,
			@Value("${app.seed.admin.email}") String adminEmail,
			@Value("${app.seed.admin.password}") String adminPassword,
			@Value("${app.seed.user.username:user01}") String userUsername,
			@Value("${app.seed.user.email:user01@utefashion.local}") String userEmail,
			@Value("${app.seed.user.password:MemberDemo123!}") String userPassword) {
		return args -> {
			Role userRole = roleRepository.findByNameIgnoreCase("USER")
					.orElseGet(() -> roleRepository.save(new Role("USER")));
			Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
					.orElseGet(() -> roleRepository.save(new Role("ADMIN")));

			Category uncategorized = categoryRepository.findByNameIgnoreCase("Chưa phân loại")
					.orElseGet(() -> {
						Category category = new Category();
						category.setName("Chưa phân loại");
						category.setDescription("Danh mục mặc định cho sản phẩm cũ.");
						return categoryRepository.save(category);
					});
			java.util.List<Product> legacyProducts = productRepository.findAllByCategoryIsNull();
			for (Product product : legacyProducts) {
				product.setCategory(uncategorized);
				if (product.getStockQuantity() == 0) {
					product.setStatus(ProductStatus.OUT_OF_STOCK);
				}
			}
			productRepository.saveAll(legacyProducts);

			User admin = userRepository.findByEmailIgnoreCase(adminEmail).orElse(null);
			if (admin == null) {
				admin = new User();
				admin.setEmail(adminEmail.trim().toLowerCase());
				admin.setFullName("UTE Fashion Admin");
				admin.setPassword(passwordEncoder.encode(adminPassword));
				admin.setRole(adminRole);
				admin.setEnabled(true);
			}
			if (admin.getUsername() == null || admin.getUsername().isBlank()) {
				admin.setUsername(adminUsername.trim().toLowerCase());
			}
			if (admin.getImages() == null || admin.getImages().isBlank()) {
				admin.setImages("/images/avatar-admin.svg");
			}
			userRepository.save(admin);

			User sampleUser = userRepository.findByEmailIgnoreCase(userEmail).orElse(null);
			if (sampleUser == null) {
				sampleUser = new User();
				sampleUser.setEmail(userEmail.trim().toLowerCase());
				sampleUser.setFullName("Nguyễn Hữu Trung");
				sampleUser.setPassword(passwordEncoder.encode(userPassword));
				sampleUser.setRole(userRole);
				sampleUser.setEnabled(true);
			}
			if (sampleUser.getUsername() == null || sampleUser.getUsername().isBlank()) {
				sampleUser.setUsername(userUsername.trim().toLowerCase());
			}
			if (sampleUser.getImages() == null || sampleUser.getImages().isBlank()) {
				sampleUser.setImages("/images/avatar-user.svg");
			}
			userRepository.save(sampleUser);
		};
	}
}
