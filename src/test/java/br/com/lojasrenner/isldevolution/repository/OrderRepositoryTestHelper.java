package br.com.lojasrenner.isldevolution.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import br.com.lojasrenner.isldevolution.entity.Order;

public interface OrderRepositoryTestHelper extends JpaRepository<Order, Long> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "" +
            "update ISL_ORDER_OWNER.ORDERR " +
            "set NFE_EXCEPTION_FLOW = :nfeExceptionFlow " +
            "where ID = :id ")
    void updateOrder(@Param("id") Long id, @Param("nfeExceptionFlow") Boolean nfeExceptionFlow);
}