package vn.iotstar.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.iotstar.dto.UserDTO;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {
	private final UserService userService;
	private final RoleRepository roleRepository;

	public UserController(UserService userService, RoleRepository roleRepository) {
		this.userService = userService;
		this.roleRepository = roleRepository;
	}

	@GetMapping
	public String list(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, Model model) {
		model.addAttribute("users", userService.findAll(keyword, page, size));
		model.addAttribute("keyword", keyword);
		model.addAttribute("size", size);
		return "users/list";
	}

	@GetMapping("/create")
	public String create(Model model) {
		UserDTO dto = new UserDTO();
		dto.setEnabled(true);
		dto.setRoleName("USER");
		model.addAttribute("userDTO", dto);
		model.addAttribute("mode", "create");
		addRoles(model);
		return "users/form";
	}

	@PostMapping("/create")
	public String create(@Valid @ModelAttribute("userDTO") UserDTO dto, BindingResult result,
			Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("mode", "create");
			addRoles(model);
			return "users/form";
		}
		try {
			userService.create(dto);
			redirect.addFlashAttribute("success", "Đã tạo tài khoản người dùng.");
			return "redirect:/users";
		} catch (IllegalArgumentException ex) {
			result.reject("user.error", ex.getMessage());
			model.addAttribute("mode", "create");
			addRoles(model);
			return "users/form";
		}
	}

	@GetMapping("/edit/{id}")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("userDTO", userService.findById(id));
		model.addAttribute("mode", "edit");
		addRoles(model);
		return "users/form";
	}

	@PostMapping("/edit/{id}")
	public String edit(@PathVariable Long id, @Valid @ModelAttribute("userDTO") UserDTO dto,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("mode", "edit");
			addRoles(model);
			return "users/form";
		}
		try {
			userService.update(id, dto);
			redirect.addFlashAttribute("success", "Đã cập nhật tài khoản.");
			return "redirect:/users";
		} catch (IllegalArgumentException ex) {
			result.reject("user.error", ex.getMessage());
			model.addAttribute("mode", "edit");
			addRoles(model);
			return "users/form";
		}
	}

	@PostMapping("/delete/{id}")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			userService.delete(id);
			redirect.addFlashAttribute("success", "Đã xóa tài khoản.");
		} catch (IllegalArgumentException ex) {
			redirect.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/users";
	}

	private void addRoles(Model model) {
		model.addAttribute("roles", roleRepository.findAllByOrderByNameAsc());
	}
}
