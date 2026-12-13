package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductStatus;

public interface ProductRepository extends JpaRepository<Product, Long> {
	@EntityGraph(attributePaths = {"user", "category"})
	@Query("""
			select p from Product p
			where lower(p.name) like lower(concat('%', :keyword, '%'))
			   or lower(coalesce(p.description, '')) like lower(concat('%', :keyword, '%'))
			   or lower(coalesce(p.category.name, '')) like lower(concat('%', :keyword, '%'))
			""")
	Page<Product> search(@Param("keyword") String keyword, Pageable pageable);

	@EntityGraph(attributePaths = {"user", "category"})
	@Query("""
			select p from Product p
			where p.status <> :excludedStatus
			  and p.category.active = true
			  and (:categoryId is null or p.category.id = :categoryId)
			  and (:keyword = ''
			       or lower(p.name) like lower(concat('%', :keyword, '%'))
			       or lower(coalesce(p.description, '')) like lower(concat('%', :keyword, '%'))
			       or lower(p.category.name) like lower(concat('%', :keyword, '%')))
			""")
	Page<Product> searchCatalog(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
			@Param("excludedStatus") ProductStatus excludedStatus, Pageable pageable);

	@EntityGraph(attributePaths = {"user", "category"})
	java.util.Optional<Product> findWithUserById(Long id);

	long countByUserId(Long userId);
	long countByCategoryId(Long categoryId);
	java.util.List<Product> findAllByCategoryIsNull();
}
