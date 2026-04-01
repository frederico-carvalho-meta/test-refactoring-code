package br.com.lojasrenner.isldevolution.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.entity.Store;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o "
            + "JOIN FETCH o.targetStore "
            + "WHERE o.targetStore = :targetStore "
            + "AND (o.code IN (:orderCodes))")
    List<Order> findOrdersByStoreAndCodesIn(@Param("targetStore") Store targetStore,
                                            @Param("orderCodes") List<String> orderCodes);
    
    Optional<Order> findByCode(String orderCode);

    @Query("SELECT DISTINCT o FROM Order o "
            + "LEFT JOIN FETCH o.customer "
            + "LEFT JOIN FETCH o.items i "
            + "LEFT JOIN FETCH i.product "
            + "WHERE o.code = :orderCode")
    Optional<Order> findByCodeWithItems(@Param("orderCode") String orderCode);

    @Query("SELECT DISTINCT o FROM Order o "
            + "LEFT JOIN FETCH o.customer "
            + "LEFT JOIN FETCH o.items i "
            + "LEFT JOIN FETCH i.product "
            + "JOIN o.targetStore s "
            + "WHERE o.code = :orderCode "
            + "AND s.code = :storeCode")
    Optional<Order> findByCodeWithItemsAndStore(@Param("orderCode") String orderCode,
                                                @Param("storeCode") String storeCode);
}