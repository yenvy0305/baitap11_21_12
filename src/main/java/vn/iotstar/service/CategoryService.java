package vn.iotstar.service;

import java.util.List;

import org.springframework.data.domain.Page;

import vn.iotstar.dto.CategoryDTO;

public interface CategoryService {
	Page<CategoryDTO> findAll(String keyword, int page, int size);
	List<CategoryDTO> findActive();
	CategoryDTO findById(Long id);
	CategoryDTO create(CategoryDTO dto);
	CategoryDTO update(Long id, CategoryDTO dto);
	void delete(Long id);
}
