package vn.iotstar.service.impl;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.UserService;

@Service
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
			UserMapper userMapper, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<UserDTO> findAll(String keyword, int page, int size) {
		Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
				Sort.by(Sort.Direction.DESC, "id"));
		return userRepository.search(normalizeKeyword(keyword), pageable).map(user -> {
			UserDTO dto = userMapper.toDto(user);
			dto.setProductCount(userRepository.countProductsByUserId(user.getId()));
			return dto;
		});
	}

	@Override
	@Transactional(readOnly = true)
	public UserDTO findById(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng."));
		UserDTO dto = userMapper.toDto(user);
		dto.setProductCount(userRepository.countProductsByUserId(id));
		return dto;
	}

	@Override
	@Transactional
	public UserDTO create(UserDTO dto) {
		String username = normalize(dto.getUsername());
		String email = normalize(dto.getEmail());
		if (userRepository.existsByUsernameIgnoreCase(username)) {
			throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
		}
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new IllegalArgumentException("Email đã được sử dụng.");
		}
		if (dto.getPassword() == null || dto.getPassword().length() < 6) {
			throw new IllegalArgumentException("Mật khẩu ban đầu cần ít nhất 6 ký tự.");
		}

		User user = userMapper.toEntity(dto);
		user.setUsername(username);
		user.setEmail(email);
		user.setFullName(dto.getFullName().trim());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setImages("/images/avatar-user.svg");
		user.setRole(findRole(dto.getRoleName()));
		user.setEnabled(dto.isEnabled());
		return userMapper.toDto(userRepository.save(user));
	}

	@Override
	@Transactional
	public UserDTO update(Long id, UserDTO dto) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng."));
		String username = normalize(dto.getUsername());
		String email = normalize(dto.getEmail());

		if (!user.getUsername().equalsIgnoreCase(username)
				&& userRepository.existsByUsernameIgnoreCase(username)) {
			throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
		}
		if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
			throw new IllegalArgumentException("Email đã được sử dụng.");
		}

		user.setUsername(username);
		user.setEmail(email);
		user.setFullName(dto.getFullName().trim());
		user.setEnabled(dto.isEnabled());
		user.setRole(findRole(dto.getRoleName()));
		if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
			if (dto.getPassword().length() < 6) {
				throw new IllegalArgumentException("Mật khẩu mới cần ít nhất 6 ký tự.");
			}
			user.setPassword(passwordEncoder.encode(dto.getPassword()));
		}
		return userMapper.toDto(userRepository.save(user));
	}

	@Override
	@Transactional
	public void delete(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng."));
		if (userRepository.countProductsByUserId(id) > 0) {
			throw new IllegalArgumentException("Người dùng đang sở hữu sản phẩm. Hãy xóa sản phẩm trước.");
		}
		userRepository.delete(user);
	}

	@Override
	@Transactional(readOnly = true)
	public long countUsers() {
		return userRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public long countProducts(Long userId) {
		return userRepository.countProductsByUserId(userId);
	}

	private Role findRole(String roleName) {
		String name = roleName == null || roleName.isBlank() ? "USER" : roleName.trim();
		return roleRepository.findByNameIgnoreCase(name)
				.orElseThrow(() -> new IllegalArgumentException("Vai trò không hợp lệ."));
	}

	private String normalizeKeyword(String keyword) {
		return keyword == null ? "" : keyword.trim();
	}

	private String normalize(String value) {
		return value.trim().toLowerCase(Locale.ROOT);
	}
}
