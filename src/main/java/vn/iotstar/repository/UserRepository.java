package vn.iotstar.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	@EntityGraph(attributePaths = "role")
	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	@EntityGraph(attributePaths = "role")
	Optional<User> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);

	boolean existsByUsernameIgnoreCase(String username);

	@Query("""
			select u from User u
			where lower(u.username) like lower(concat('%', :keyword, '%'))
			   or lower(u.email) like lower(concat('%', :keyword, '%'))
			   or lower(u.fullName) like lower(concat('%', :keyword, '%'))
			""")
	Page<User> search(@Param("keyword") String keyword, Pageable pageable);

	@Query("select count(p) from Product p where p.user.id = :userId")
	long countProductsByUserId(@Param("userId") Long userId);
}
