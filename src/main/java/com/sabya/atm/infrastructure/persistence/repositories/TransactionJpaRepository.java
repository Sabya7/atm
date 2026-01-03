package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.infrastructure.persistence.entities.TransactionEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, String> {

    List<TransactionEntity> findByAccountNumberOrderByTimestampDesc(String accountNumber);

    List<TransactionEntity> findBySessionIdOrderByTimestampDesc(String sessionId);


    List<TransactionEntity> findTopNByAccountNumberOrderByTimestampDesc(String accountNumber, int limit);

    default List<TransactionEntity> findTopByAccountNumberOrderByTimestampDesc(String accountNumber, int limit) {
        return findByAccountNumberOrderByTimestampDesc(accountNumber)
                .stream()
                .limit(limit)
                .toList();
    }
}