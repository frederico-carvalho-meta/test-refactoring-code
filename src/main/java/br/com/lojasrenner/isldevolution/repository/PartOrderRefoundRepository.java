package br.com.lojasrenner.isldevolution.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.lojasrenner.isldevolution.entity.PartOrderRefound;

public interface PartOrderRefoundRepository extends JpaRepository<PartOrderRefound, String> {

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
            "FROM PartOrderRefound r " +
            "WHERE r.externalId = :externalId")
    boolean existsByExternalId(@Param("externalId") String externalId);

    @Query("SELECT DISTINCT r.externalId FROM PartOrderRefound r " +
            "WHERE r.externalId IN (:externalIds)")
    List<String> findExternalIdsWithRefound(@Param("externalIds") List<String> externalIds);
}



