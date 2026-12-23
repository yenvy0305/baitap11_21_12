package vn.iotstar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import vn.iotstar.entity.SupportMessage;

public interface SupportMessageRepository extends JpaRepository<SupportMessage, Long> {
	List<SupportMessage> findByCustomerIdOrderBySentAtAsc(Long customerId);

	@Query("select distinct m.customer.id from SupportMessage m order by m.customer.id")
	List<Long> findCustomerIdsWithMessages();

	List<SupportMessage> findTop1ByCustomerIdOrderBySentAtDesc(Long customerId);
}
