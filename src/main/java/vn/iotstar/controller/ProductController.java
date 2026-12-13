package vn.iotstar.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Value;
import java.util.ArrayList;
import java.util.List;

import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.ProductStatus;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;

@Controller
@RequestMapping("/products")
public class ProductController {
	private final ProductService productService;
	private final CategoryService categoryService;
	private final boolean cloudinaryEnabled;

	public ProductController(ProductService productService, CategoryService categoryService,
			@Value("${cloudinary.enabled:false}") boolean cloudinaryEnabled) {
		this.productService = productService;
		this.categoryService = categoryService;
		this.cloudinaryEnabled = cloudinaryEnabled;
	}

	@GetMapping
	public String list(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, Model model) {
		model.addAttribute("products", productService.findAll(keyword, page, size));
		model.addAttribute("keyword", keyword);
		model.addAttribute("size", size);
		return "products/list";
	}

	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("productDTO", new ProductDTO());
		model.addAttribute("mode", "create");
		addFormOptions(model, null);
		return "products/form";
	}

	@PostMapping("/create")
	public String create(@Valid @ModelAttribute("productDTO") ProductDTO dto, BindingResult result,
			@RequestParam(required = false) MultipartFile image,
			@AuthenticationPrincipal CustomUserDetails currentUser,
			Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("mode", "create");
			addFormOptions(model, dto.getCategoryId());
			return "products/form";
		}
		try {
			productService.create(dto, currentUser.getId(), image);
			redirect.addFlashAttribute("success", "Đã tạo sản phẩm.");
			return "redirect:/products";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			result.reject("product.error", ex.getMessage());
			model.addAttribute("mode", "create");
			addFormOptions(model, dto.getCategoryId());
			return "products/form";
		}
	}

	@GetMapping("/edit/{id}")
	public String edit(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails currentUser,
			Model model) {
		ProductDTO dto = productService.findById(id);
		ensureCanManage(dto, currentUser);
		model.addAttribute("productDTO", dto);
		model.addAttribute("mode", "edit");
		addFormOptions(model, dto.getCategoryId());
		return "products/form";
	}

	@PostMapping("/edit/{id}")
	public String edit(@PathVariable Long id, @Valid @ModelAttribute("productDTO") ProductDTO dto,
			BindingResult result, @RequestParam(required = false) MultipartFile image,
			@AuthenticationPrincipal CustomUserDetails currentUser, Model model,
			RedirectAttributes redirect) {
		ProductDTO existing = productService.findById(id);
		ensureCanManage(existing, currentUser);
		if (result.hasErrors()) {
			model.addAttribute("mode", "edit");
			model.addAttribute("productDTO", existing);
			addFormOptions(model, existing.getCategoryId());
			return "products/form";
		}
		try {
			productService.update(id, dto, image);
			redirect.addFlashAttribute("success", "Đã cập nhật sản phẩm.");
			return "redirect:/products";
		} catch (IllegalArgumentException | IllegalStateException ex) {
			result.reject("product.error", ex.getMessage());
			model.addAttribute("mode", "edit");
			model.addAttribute("productDTO", existing);
			addFormOptions(model, existing.getCategoryId());
			return "products/form";
		}
	}

	@PostMapping("/delete/{id}")
	public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails currentUser,
			RedirectAttributes redirect) {
		ProductDTO product = productService.findById(id);
		ensureCanManage(product, currentUser);
		try {
			productService.delete(id);
			redirect.addFlashAttribute("success", "Đã xóa sản phẩm.");
		} catch (IllegalStateException ex) {
			redirect.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/products";
	}

	private void ensureCanManage(ProductDTO product, CustomUserDetails currentUser) {
		boolean admin = currentUser.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority).anyMatch("ROLE_ADMIN"::equals);
		if (!admin && !product.getUserId().equals(currentUser.getId())) {
			throw new AccessDeniedException("Bạn chỉ được quản lý sản phẩm của mình.");
		}
	}

	private void addFormOptions(Model model, Long selectedCategoryId) {
		List<CategoryDTO> categories = new ArrayList<>(categoryService.findActive());
		if (selectedCategoryId != null && categories.stream().noneMatch(c -> selectedCategoryId.equals(c.getId()))) {
			categories.add(0, categoryService.findById(selectedCategoryId));
		}
		model.addAttribute("categories", categories);
		model.addAttribute("statuses", ProductStatus.values());
		model.addAttribute("cloudinaryEnabled", cloudinaryEnabled);
	}
}
