package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	@EntityGraph(attributePaths = "user")
	@Query("""
			select p from Product p
			where lower(p.name) like lower(concat('%', :keyword, '%'))
			   or lower(coalesce(p.description, '')) like lower(concat('%', :keyword, '%'))
			""")
	Page<Product> search(@Param("keyword") String keyword, Pageable pageable);

	@EntityGraph(attributePaths = "user")
	java.util.Optional<Product> findWithUserById(Long id);

	long countByUserId(Long userId);
}
