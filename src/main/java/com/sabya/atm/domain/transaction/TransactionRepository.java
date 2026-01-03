package com.sabya.atm.domain.transaction;

import java.util.List;
import java.util.Optional;


public interface TransactionRepository {

    void save(Transaction transaction);

    Optional<Transaction> findById(String transactionId);

    List<Transaction> findByAccountNumber(String accountNumber);

    List<Transaction> findBySessionId(String sessionId);

    List<Transaction> findRecentByAccountNumber(String accountNumber, int limit);

    boolean existsById(String transactionId);
}