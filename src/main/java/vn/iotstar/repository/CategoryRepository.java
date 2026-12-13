package vn.iotstar.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	Optional<Category> findByNameIgnoreCase(String name);
	boolean existsByNameIgnoreCase(String name);
	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
	List<Category> findAllByActiveTrueOrderByNameAsc();

	@Query("select c from Category c where lower(c.name) like lower(concat('%', :keyword, '%')) "
			+ "or lower(coalesce(c.description, '')) like lower(concat('%', :keyword, '%'))")
	Page<Category> search(@Param("keyword") String keyword, Pageable pageable);
}
