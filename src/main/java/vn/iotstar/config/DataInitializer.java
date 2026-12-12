package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initializeLoginDemo(
			RoleRepository roleRepository,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.seed.admin.email}") String adminEmail,
			@Value("${app.seed.admin.password}") String adminPassword) {
		return args -> {
			roleRepository.findByNameIgnoreCase("USER")
					.orElseGet(() -> roleRepository.save(new Role("USER")));
			Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
					.orElseGet(() -> roleRepository.save(new Role("ADMIN")));

			if (!userRepository.existsByEmailIgnoreCase(adminEmail)) {
				User admin = new User();
				admin.setEmail(adminEmail.trim().toLowerCase());
				admin.setFullName("UTE Fashion Admin");
				admin.setPassword(passwordEncoder.encode(adminPassword));
				admin.setRole(adminRole);
				admin.setEnabled(true);
				userRepository.save(admin);
			}
		};
	}
}
