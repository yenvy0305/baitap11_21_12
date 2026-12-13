package vn.iotstar.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
public class HomeController {
	private final UserService userService;
	private final ProductService productService;

	public HomeController(UserService userService, ProductService productService) {
		this.userService = userService;
		this.productService = productService;
	}

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("userCount", userService.countUsers());
		model.addAttribute("productCount", productService.countProducts());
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
