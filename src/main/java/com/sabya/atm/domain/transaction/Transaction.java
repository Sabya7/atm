package com.sabya.atm.domain.transaction;

import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.transaction.events.TransactionCompletedEvent;
import com.sabya.atm.domain.transaction.events.TransactionFailedEvent;
import com.sabya.atm.domain.transaction.events.TransactionInitiatedEvent;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Transaction {
    private String transactionId;
    private AccountNumber accountNumber;
    private TransactionType type;
    private Money amount;
    private TransactionStatus status;
    private String failureReason;
    private LocalDateTime timestamp;
    private String sessionId;

    private AccountNumber toAccountNumber;

    private Long version;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Transaction() {
    }

    public static Transaction initiate(
            AccountNumber accountNumber,
            TransactionType type,
            Money amount,
            String sessionId
    ) {
        Transaction transaction = new Transaction();
        transaction.transactionId = UUID.randomUUID().toString();
        transaction.accountNumber = accountNumber;
        transaction.type = type;
        transaction.amount = amount;
        transaction.status = TransactionStatus.INITIATED;
        transaction.timestamp = LocalDateTime.now();
        transaction.sessionId = sessionId;
        transaction.version = 0L;

        TransactionInitiatedEvent event = TransactionInitiatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(transaction.transactionId)
                .occurredOn(LocalDateTime.now())
                .transactionId(transaction.transactionId)
                .accountNumber(accountNumber.getValue())
                .transactionType(type.name())
                .amount(amount)
                .sessionId(sessionId)
                .build();

        transaction.domainEvents.add(event);
        return transaction;
    }

    public static Transaction initiateTransfer(
            AccountNumber fromAccountNumber,
            AccountNumber toAccountNumber,
            Money amount,
            String sessionId
    ) {
        Transaction transaction = initiate(fromAccountNumber, TransactionType.TRANSFER, amount, sessionId);
        transaction.toAccountNumber = toAccountNumber;

        transaction.domainEvents.clear();
        TransactionInitiatedEvent event = TransactionInitiatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(transaction.transactionId)
                .occurredOn(LocalDateTime.now())
                .transactionId(transaction.transactionId)
                .accountNumber(fromAccountNumber.getValue())
                .toAccountNumber(toAccountNumber.getValue())
                .transactionType(TransactionType.TRANSFER.name())
                .amount(amount)
                .sessionId(sessionId)
                .build();

        transaction.domainEvents.add(event);
        return transaction;
    }

    public static Transaction reconstruct(String transactionId, List<DomainEvent> events) {
        Transaction transaction = new Transaction();
        transaction.transactionId = transactionId;
        transaction.version = 0L;

        for (DomainEvent event : events) {
            transaction.apply(event);
        }

        return transaction;
    }

    public void complete() {
        if (status != TransactionStatus.INITIATED) {
            throw new IllegalStateException(
                    String.format("Cannot complete transaction in status: %s", status)
            );
        }

        this.status = TransactionStatus.COMPLETED;
        this.version++;

        TransactionCompletedEvent event = TransactionCompletedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.transactionId)
                .occurredOn(LocalDateTime.now())
                .transactionId(this.transactionId)
                .accountNumber(this.accountNumber.getValue())
                .transactionType(this.type.name())
                .amount(this.amount)
                .build();

        domainEvents.add(event);
    }

    public void fail(String reason) {
        if (status == TransactionStatus.COMPLETED) {
            throw new IllegalStateException("Cannot fail a completed transaction");
        }

        this.status = TransactionStatus.FAILED;
        this.failureReason = reason;
        this.version++;

        TransactionFailedEvent event = TransactionFailedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.transactionId)
                .occurredOn(LocalDateTime.now())
                .transactionId(this.transactionId)
                .accountNumber(this.accountNumber.getValue())
                .transactionType(this.type.name())
                .amount(this.amount)
                .failureReason(reason)
                .build();

        domainEvents.add(event);
    }

    public boolean isCompleted() {
        return status == TransactionStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == TransactionStatus.FAILED;
    }

    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void apply(DomainEvent event) {
        if (event instanceof TransactionInitiatedEvent initiatedEvent) {
            this.accountNumber = AccountNumber.of(initiatedEvent.getAccountNumber());
            this.type = TransactionType.valueOf(initiatedEvent.getTransactionType());
            this.amount = initiatedEvent.getAmount();
            this.status = TransactionStatus.INITIATED;
            this.timestamp = initiatedEvent.getOccurredOn();
            this.sessionId = initiatedEvent.getSessionId();
            if (initiatedEvent.getToAccountNumber() != null) {
                this.toAccountNumber = AccountNumber.of(initiatedEvent.getToAccountNumber());
            }
            this.version++;
        } else if (event instanceof TransactionCompletedEvent) {
            this.status = TransactionStatus.COMPLETED;
            this.version++;
        } else if (event instanceof TransactionFailedEvent failedEvent) {
            this.status = TransactionStatus.FAILED;
            this.failureReason = failedEvent.getFailureReason();
            this.version++;
        }
    }

    @Override
    public String toString() {
        return String.format("Transaction[%s, Type: %s, Amount: %s, Status: %s]",
                transactionId.substring(0, 8), type, amount, status);
    }
}