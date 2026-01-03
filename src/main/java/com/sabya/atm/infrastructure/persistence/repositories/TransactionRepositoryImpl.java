package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.transaction.Transaction;
import com.sabya.atm.domain.transaction.TransactionRepository;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.infrastructure.persistence.entities.TransactionEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.DomainEventEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.EventStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TransactionRepositoryImpl implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;
    private final EventStoreService eventStoreService;

    @Override
    public void save(Transaction transaction) {
        for (DomainEvent event : transaction.getDomainEvents()) {
            eventStoreService.saveEvent(event, "Transaction");
        }

        TransactionEntity entity = toEntity(transaction);
        jpaRepository.save(entity);

        transaction.clearDomainEvents();
    }

    @Override
    public Optional<Transaction> findById(String transactionId) {
        var events = eventStoreService.getEventsByAggregateId(transactionId);

        if (events.isEmpty()) {
            return Optional.empty();
        }

        Transaction transaction = Transaction.reconstruct(transactionId,
                events.stream()
                        .map(this::toDomainEvent)
                        .toList()
        );

        return Optional.of(transaction);
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        List<TransactionEntity> entities = jpaRepository.findByAccountNumberOrderByTimestampDesc(accountNumber);

        return entities.stream()
                .map(entity -> findById(entity.getTransactionId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    public List<Transaction> findBySessionId(String sessionId) {
        List<TransactionEntity> entities = jpaRepository.findBySessionIdOrderByTimestampDesc(sessionId);

        return entities.stream()
                .map(entity -> findById(entity.getTransactionId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    public List<Transaction> findRecentByAccountNumber(String accountNumber, int limit) {
        List<TransactionEntity> entities = jpaRepository.findTopByAccountNumberOrderByTimestampDesc(accountNumber, limit);

        return entities.stream()
                .map(entity -> findById(entity.getTransactionId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    public boolean existsById(String transactionId) {
        return jpaRepository.existsById(transactionId);
    }


    private TransactionEntity toEntity(Transaction transaction) {
        return TransactionEntity.builder()
                .transactionId(transaction.getTransactionId())
                .accountNumber(transaction.getAccountNumber().getValue())
                .transactionType(transaction.getType())
                .amount(transaction.getAmount().getAmount())
                .currency(transaction.getAmount().getCurrency())
                .status(transaction.getStatus())
                .failureReason(transaction.getFailureReason())
                .timestamp(transaction.getTimestamp())
                .sessionId(transaction.getSessionId())
                .toAccountNumber(transaction.getToAccountNumber() != null
                        ? transaction.getToAccountNumber().getValue()
                        : null)
                .version(transaction.getVersion())
                .build();
    }

    private DomainEvent toDomainEvent(DomainEventEntity entity) {
        throw new UnsupportedOperationException("Event deserialization not yet implemented");
    }
}