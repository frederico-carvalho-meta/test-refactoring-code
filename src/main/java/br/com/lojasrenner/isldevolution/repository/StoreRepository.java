package br.com.lojasrenner.isldevolution.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.lojasrenner.isldevolution.entity.Store;

public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findOneByCode(String code);
}