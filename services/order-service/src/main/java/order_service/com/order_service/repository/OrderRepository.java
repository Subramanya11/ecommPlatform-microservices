package order_service.com.order_service.repository;

import order_service.com.order_service.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import jakarta.persistence.LockModeType;

public interface OrderRepository
        extends JpaRepository<CustomerOrder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o
        FROM CustomerOrder o
        WHERE o.id = :orderId
    """)
    Optional<CustomerOrder> findByIdForUpdate(
            @Param("orderId") Long orderId
    );
}