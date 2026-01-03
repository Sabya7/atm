package com.sabya.atm.domain.transaction.events;

import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.Money;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TransactionFailedEvent implements DomainEvent {
    private UUID eventId;
    private LocalDateTime occurredOn;
    private String aggregateId;

    private String transactionId;
    private String accountNumber;
    private String transactionType;
    private Money amount;
    private String failureReason;

    @Override
    public String getEventType() {
        return "TransactionFailedEvent";
    }
}