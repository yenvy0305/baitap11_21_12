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

import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.service.CategoryService;

@Controller
@RequestMapping("/categories")
public class CategoryController {
	private final CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping
	public String list(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, Model model) {
		model.addAttribute("categories", categoryService.findAll(keyword, page, size));
		model.addAttribute("keyword", keyword);
		model.addAttribute("size", size);
		return "categories/list";
	}

	@GetMapping("/create")
	public String create(Model model) {
		CategoryDTO dto = new CategoryDTO();
		dto.setActive(true);
		model.addAttribute("categoryDTO", dto);
		model.addAttribute("mode", "create");
		return "categories/form";
	}

	@PostMapping("/create")
	public String create(@Valid @ModelAttribute("categoryDTO") CategoryDTO dto,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("mode", "create");
			return "categories/form";
		}
		try {
			categoryService.create(dto);
			redirect.addFlashAttribute("success", "Đã tạo danh mục.");
			return "redirect:/categories";
		} catch (IllegalArgumentException ex) {
			result.reject("category.error", ex.getMessage());
			model.addAttribute("mode", "create");
			return "categories/form";
		}
	}

	@GetMapping("/edit/{id}")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("categoryDTO", categoryService.findById(id));
		model.addAttribute("mode", "edit");
		return "categories/form";
	}

	@PostMapping("/edit/{id}")
	public String edit(@PathVariable Long id, @Valid @ModelAttribute("categoryDTO") CategoryDTO dto,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("mode", "edit");
			return "categories/form";
		}
		try {
			categoryService.update(id, dto);
			redirect.addFlashAttribute("success", "Đã cập nhật danh mục.");
			return "redirect:/categories";
		} catch (IllegalArgumentException ex) {
			result.reject("category.error", ex.getMessage());
			model.addAttribute("mode", "edit");
			return "categories/form";
		}
	}

	@PostMapping("/delete/{id}")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			categoryService.delete(id);
			redirect.addFlashAttribute("success", "Đã xóa danh mục.");
		} catch (IllegalArgumentException ex) {
			redirect.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/categories";
	}
}
