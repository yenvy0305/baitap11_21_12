package vn.iotstar.service.impl;

import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.ProfileForm;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.AvatarStorageService;
import vn.iotstar.service.ProfileService;

@Service
public class ProfileServiceImpl implements ProfileService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AvatarStorageService avatarStorageService;

	public ProfileServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AvatarStorageService avatarStorageService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.avatarStorageService = avatarStorageService;
	}

	@Override
	@Transactional(readOnly = true)
	public ProfileForm findForm(Long userId) {
		User user = getUser(userId);
		ProfileForm form = new ProfileForm();
		form.setFullName(user.getFullName());
		form.setPhone(user.getPhone());
		form.setUsername(user.getUsername());
		form.setEmail(user.getEmail());
		form.setImages(user.getImages());
		return form;
	}

	@Override
	@Transactional
	public void update(Long userId, ProfileForm form) {
		User user = getUser(userId);
		String fullName = form.getFullName() == null ? "" : form.getFullName().trim();
		if (fullName.isBlank()) {
			throw new IllegalArgumentException("Họ và tên không được để trống.");
		}

		String newPassword = form.getNewPassword();
		if (newPassword != null && !newPassword.isBlank()) {
			if (form.getCurrentPassword() == null || form.getCurrentPassword().isBlank()
					|| !passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
				throw new IllegalArgumentException("Mật khẩu hiện tại chưa chính xác.");
			}
			if (newPassword.length() < 6) {
				throw new IllegalArgumentException("Mật khẩu mới cần ít nhất 6 ký tự.");
			}
			if (!Objects.equals(newPassword, form.getConfirmPassword())) {
				throw new IllegalArgumentException("Mật khẩu mới và xác nhận mật khẩu không khớp.");
			}
		}

		String oldImage = user.getImages();
		String newImage = avatarStorageService.store(form.getAvatar());
		user.setFullName(fullName);
		String phone = form.getPhone() == null ? "" : form.getPhone().trim();
		user.setPhone(phone.isBlank() ? null : phone);
		if (newImage != null) {
			user.setImages(newImage);
		}
		if (newPassword != null && !newPassword.isBlank()) {
			user.setPassword(passwordEncoder.encode(newPassword));
		}
		userRepository.saveAndFlush(user);
		if (newImage != null && !Objects.equals(oldImage, newImage)) {
			avatarStorageService.delete(oldImage);
		}
	}

	private User getUser(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
	}
}
