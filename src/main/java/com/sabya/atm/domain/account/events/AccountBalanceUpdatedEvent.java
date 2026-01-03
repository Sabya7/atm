package com.sabya.atm.domain.account.events;

import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.Money;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AccountBalanceUpdatedEvent implements DomainEvent {
    private UUID eventId;
    private LocalDateTime occurredOn;
    private String aggregateId;

    private String accountId;
    private String accountNumber;
    private Money oldBalance;
    private Money newBalance;
    private String transactionType;
    private Money amount;

    @Override
    public String getEventType() {
        return "AccountBalanceUpdatedEvent";
    }
}