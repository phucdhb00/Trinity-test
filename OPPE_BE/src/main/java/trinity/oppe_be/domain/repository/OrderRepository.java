package trinity.oppe_be.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import trinity.oppe_be.domain.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
