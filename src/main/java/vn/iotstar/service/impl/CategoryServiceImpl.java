package vn.iotstar.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.mapper.CategoryMapper;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {
	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;
	private final CategoryMapper categoryMapper;

	public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository,
			CategoryMapper categoryMapper) {
		this.categoryRepository = categoryRepository;
		this.productRepository = productRepository;
		this.categoryMapper = categoryMapper;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<CategoryDTO> findAll(String keyword, int page, int size) {
		Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
				Sort.by(Sort.Direction.ASC, "name"));
		return categoryRepository.search(normalize(keyword), pageable).map(this::toDtoWithCount);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CategoryDTO> findActive() {
		return categoryRepository.findAllByActiveTrueOrderByNameAsc().stream().map(categoryMapper::toDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CategoryDTO findById(Long id) {
		return toDtoWithCount(getCategory(id));
	}

	@Override
	@Transactional
	public CategoryDTO create(CategoryDTO dto) {
		String name = cleanName(dto.getName());
		if (categoryRepository.existsByNameIgnoreCase(name)) {
			throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
		}
		Category category = categoryMapper.toEntity(dto);
		category.setName(name);
		category.setDescription(cleanDescription(dto.getDescription()));
		return categoryMapper.toDto(categoryRepository.save(category));
	}

	@Override
	@Transactional
	public CategoryDTO update(Long id, CategoryDTO dto) {
		Category category = getCategory(id);
		String name = cleanName(dto.getName());
		if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
		}
		category.setName(name);
		category.setDescription(cleanDescription(dto.getDescription()));
		category.setActive(dto.isActive());
		return toDtoWithCount(categoryRepository.save(category));
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Category category = getCategory(id);
		if (productRepository.countByCategoryId(id) > 0) {
			throw new IllegalArgumentException("Danh mục đang có sản phẩm. Hãy ngưng hoạt động danh mục thay vì xóa.");
		}
		categoryRepository.delete(category);
	}

	private CategoryDTO toDtoWithCount(Category category) {
		CategoryDTO dto = categoryMapper.toDto(category);
		dto.setProductCount(productRepository.countByCategoryId(category.getId()));
		return dto;
	}

	private Category getCategory(Long id) {
		return categoryRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục."));
	}

	private String cleanName(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Tên danh mục không được để trống.");
		}
		return value.trim();
	}

	private String cleanDescription(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}

	private String normalize(String keyword) {
		return keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
	}
}
