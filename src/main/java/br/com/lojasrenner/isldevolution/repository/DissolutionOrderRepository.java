package br.com.lojasrenner.isldevolution.repository;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

public interface DissolutionOrderRepository extends JpaRepository<Order, Long> {

    @Query(value =
            "SELECT o FROM Order o " +
                    "WHERE o.status = 'PENDING' " +
                    "AND o.deliveryType = 'RETIRE' " +
                    "AND o.expirationDate < :maxDate " +
                    "AND o.expirationDate IS NOT NULL " +
                    "ORDER BY o.expirationDate ASC")
    List<Order> findExpiredRetireOrders(@Param("maxDate") LocalDate maxDate);

    @Query(value =
            "SELECT o FROM Order o " +
                    "WHERE o.logisticsStatus IN ('EM_DEVOLUCAO', 'DEVOLUCAO_ACORDO_COMERCIAL') " +
                    "AND o.status NOT IN ('EXPIRED', 'CANCELED', 'STORE_CREDIT_GENERATED') " +
                    "ORDER BY o.expirationDate ASC")
    List<Order> findOrdersWithDeliveryFailure();

    @Query(value =
            "SELECT o FROM Order o " +
                    "WHERE o.status IN ('EXPIRED', 'UNSUCCESSFUL_DELIVERY') " +
                    "AND o.dissolutionDate <= :maxDate " +
                    "ORDER BY o.dissolutionDate ASC")
    List<Order> findOrdersForLossesQueue(@Param("maxDate") ZonedDateTime maxDate);

    @Transactional
    @Modifying
    @Query("UPDATE Order o SET o.status = :status, o.storeCreditCode = :storeCreditCode, " +
            "o.updatedAt = CURRENT_TIMESTAMP WHERE o.id = :orderId")
    void updateOrderWithVT(@Param("orderId") Long orderId,
                           @Param("status") OrderStatus status,
                           @Param("storeCreditCode") String storeCreditCode);

    @Transactional
    @Modifying
    @Query("UPDATE Order o SET o.status = 'LOSSES_QUEUE', " +
            "o.updatedAt = CURRENT_TIMESTAMP WHERE o.id = :orderId")
    void moveToLossesQueue(@Param("orderId") Long orderId);
}
