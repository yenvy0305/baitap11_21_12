package vn.iotstar.web;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import vn.iotstar.dto.UserDTO;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

@ControllerAdvice
public class CurrentUserAdvice {

	private final UserRepository userRepository;
	private final UserMapper userMapper;

	public CurrentUserAdvice(UserRepository userRepository, UserMapper userMapper) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
	}

	@ModelAttribute
	public void addCurrentUser(Authentication authentication, Model model) {
		if (authentication == null || !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			model.addAttribute("currentUser", null);
			return;
		}

		String login = authentication.getName();
		UserDTO currentUser = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(login, login)
				.map(userMapper::toDto)
				.orElse(null);
		model.addAttribute("currentUser", currentUser);
	}
}
