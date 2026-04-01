package br.com.lojasrenner.isldevolution.repository;

import br.com.lojasrenner.isldevolution.entity.DissolutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;

public interface DissolutionLogRepository extends JpaRepository<DissolutionLog, Long> {

    List<DissolutionLog> findByOrderCode(String orderCode);

    List<DissolutionLog> findByActionType(String actionType);

    @Query("SELECT dl FROM DissolutionLog dl " +
            "WHERE dl.executedAt BETWEEN :startDate AND :endDate " +
            "ORDER BY dl.executedAt DESC")
    List<DissolutionLog> findByPeriod(@Param("startDate") ZonedDateTime startDate,
                                      @Param("endDate") ZonedDateTime endDate);

    @Query("SELECT dl FROM DissolutionLog dl " +
            "WHERE dl.executionResult = 'FAILED' " +
            "ORDER BY dl.executedAt DESC")
    List<DissolutionLog> findFailedOperations();

    @Query("SELECT dl FROM DissolutionLog dl " +
            "WHERE dl.executionResult = 'PENDING' " +
            "AND dl.attemptNumber < dl.maxRetries " +
            "ORDER BY dl.executedAt ASC")
    List<DissolutionLog> findPendingRetries();
}
