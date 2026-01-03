package com.sabya.atm.domain.authentication.events;

import com.sabya.atm.domain.common.DomainEvent;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SessionExpiredEvent implements DomainEvent {
    private UUID eventId;
    private LocalDateTime occurredOn;
    private String aggregateId;

    private String sessionId;
    private String cardNumber;
    private String accountNumber;

    @Override
    public String getEventType() {
        return "SessionExpiredEvent";
    }
}
