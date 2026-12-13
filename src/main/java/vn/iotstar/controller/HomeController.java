package vn.iotstar.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
public class HomeController {
	private final UserService userService;
	private final ProductService productService;
	private final CategoryService categoryService;

	public HomeController(UserService userService, ProductService productService, CategoryService categoryService) {
		this.userService = userService;
		this.productService = productService;
		this.categoryService = categoryService;
	}

	@GetMapping("/")
	public String home(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "12") int size, Model model) {
		model.addAttribute("userCount", userService.countUsers());
		model.addAttribute("productCount", productService.countProducts());
		model.addAttribute("catalogProducts", productService.findCatalog(keyword, categoryId, page, size));
		model.addAttribute("catalogCategories", categoryService.findActive());
		model.addAttribute("keyword", keyword);
		model.addAttribute("selectedCategoryId", categoryId);
		model.addAttribute("size", size);
		return "home";
	}

	@GetMapping("/dashboard")
	public String dashboard(Model model, @AuthenticationPrincipal CustomUserDetails currentUser) {
		model.addAttribute("userCount", userService.countUsers());
		model.addAttribute("productCount", productService.countProducts());
		model.addAttribute("myProductCount", userService.countProducts(currentUser.getId()));
		return "dashboard";
	}

	@GetMapping("/access-denied")
	public String accessDenied() {
		return "access-denied";
	}
}
