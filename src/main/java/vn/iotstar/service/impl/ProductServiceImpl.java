package vn.iotstar.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductStatus;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.CloudinaryUploadResult;
import vn.iotstar.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final UserRepository userRepository;
	private final ProductMapper productMapper;
	private final CloudinaryService cloudinaryService;

	public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, UserRepository userRepository,
			ProductMapper productMapper, CloudinaryService cloudinaryService) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
		this.userRepository = userRepository;
		this.productMapper = productMapper;
		this.cloudinaryService = cloudinaryService;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<ProductDTO> findAll(String keyword, int page, int size) {
		Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
				Sort.by(Sort.Direction.DESC, "id"));
		return productRepository.search(keyword == null ? "" : keyword.trim(), pageable).map(productMapper::toDto);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<ProductDTO> findCatalog(String keyword, Long categoryId, int page, int size) {
		Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 24),
				Sort.by(Sort.Direction.DESC, "id"));
		String normalizedKeyword = keyword == null ? "" : keyword.trim();
		return productRepository.searchCatalog(normalizedKeyword, categoryId, ProductStatus.INACTIVE, pageable)
				.map(productMapper::toDto);
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDTO findById(Long id) {
		return productRepository.findWithUserById(id).map(productMapper::toDto)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
	}

	@Override
	@Transactional
	public ProductDTO create(ProductDTO dto, Long ownerId, MultipartFile image) {
		User owner = userRepository.findById(ownerId)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ sở hữu sản phẩm."));
		Product product = productMapper.toEntity(dto);
		product.setUser(owner);
		product.setCategory(getCategory(dto.getCategoryId(), true));
		applyInventoryAndStatus(product, dto);
		product.setImageUrl("/images/product-placeholder.svg");
		if (image != null && !image.isEmpty()) {
			CloudinaryUploadResult upload = cloudinaryService.upload(image);
			product.setImageUrl(upload.url());
			product.setImagePublicId(upload.publicId());
		}
		return productMapper.toDto(productRepository.save(product));
	}

	@Override
	@Transactional
	public ProductDTO update(Long id, ProductDTO dto, MultipartFile image) {
		Product product = productRepository.findWithUserById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
		product.setName(dto.getName().trim());
		product.setDescription(dto.getDescription());
		product.setPrice(dto.getPrice());
		product.setCategory(getCategory(dto.getCategoryId(),
				product.getCategory() != null && product.getCategory().getId().equals(dto.getCategoryId())));
		applyInventoryAndStatus(product, dto);
		if (image != null && !image.isEmpty()) {
			CloudinaryUploadResult upload = cloudinaryService.upload(image);
			String previousPublicId = product.getImagePublicId();
			product.setImageUrl(upload.url());
			product.setImagePublicId(upload.publicId());
			if (previousPublicId != null && !previousPublicId.isBlank()) {
				cloudinaryService.delete(previousPublicId);
			}
		}
		return productMapper.toDto(productRepository.save(product));
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
		if (product.getImagePublicId() != null && !product.getImagePublicId().isBlank()) {
			cloudinaryService.delete(product.getImagePublicId());
		}
		productRepository.delete(product);
	}

	@Override
	@Transactional(readOnly = true)
	public long countProducts() {
		return productRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public long countByUser(Long userId) {
		return productRepository.countByUserId(userId);
	}

	private Category getCategory(Long id, boolean allowInactive) {
		if (id == null) {
			throw new IllegalArgumentException("Vui lòng chọn danh mục sản phẩm.");
		}
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại."));
		if (!category.isActive() && !allowInactive) {
			throw new IllegalArgumentException("Danh mục đã ngưng hoạt động. Hãy chọn danh mục khác.");
		}
		return category;
	}

	private void applyInventoryAndStatus(Product product, ProductDTO dto) {
		int quantity = Math.max(dto.getStockQuantity(), 0);
		ProductStatus status = dto.getStatus() == null ? ProductStatus.ACTIVE : dto.getStatus();
		if (status == ProductStatus.OUT_OF_STOCK || quantity == 0) {
			quantity = 0;
			status = ProductStatus.OUT_OF_STOCK;
		}
		product.setStockQuantity(quantity);
		product.setStatus(status);
	}
}
