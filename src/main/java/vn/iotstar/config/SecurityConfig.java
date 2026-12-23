package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			UserDetailsService userDetailsService,
			@Value("${app.security.remember-me-key}") String rememberMeKey) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/register", "/verify-otp", "/resend-register-otp",
						"/forgot-password", "/reset-password", "/css/**", "/js/**", "/images/**",
						"/uploads/avatars/**", "/error", "/access-denied", "/favicon.ico").permitAll()
				.requestMatchers("/ws/**").authenticated()
				.requestMatchers("/categories/**", "/users/**").hasRole("ADMIN")
				.requestMatchers("/products/**").hasRole("ADMIN")
				.requestMatchers("/dashboard").authenticated()
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				.usernameParameter("username")
				.passwordParameter("password")
				.defaultSuccessUrl("/dashboard", true)
				.failureUrl("/login?error=true")
				.permitAll())
			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/login?logout=true")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID", "remember-me")
				.permitAll())
			.rememberMe(remember -> remember
				.key(rememberMeKey)
				.rememberMeParameter("remember-me")
				.tokenValiditySeconds(14 * 24 * 60 * 60)
				.userDetailsService(userDetailsService))
			.sessionManagement(session -> session
				.maximumSessions(1)
				.maxSessionsPreventsLogin(false))
			.exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
		return http.build();
	}
}
