package com.sabya.atm.domain.authentication;

import com.sabya.atm.domain.authentication.events.SessionExpiredEvent;
import com.sabya.atm.domain.authentication.events.SessionStartedEvent;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.exceptions.SessionExpiredException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Session {
    private String sessionId;
    private String cardNumber;
    private String accountNumber;
    private LocalDateTime startTime;
    private LocalDateTime expiryTime;
    private boolean isActive;
    private static final int SESSION_TIMEOUT_MINUTES = 2;

    private Long version;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Session() {
    }

    public static Session start(String cardNumber, String accountNumber) {
        Session session = new Session();
        session.sessionId = UUID.randomUUID().toString();
        session.cardNumber = cardNumber;
        session.accountNumber = accountNumber;
        session.startTime = LocalDateTime.now();
        session.expiryTime = session.startTime.plusMinutes(SESSION_TIMEOUT_MINUTES);
        session.isActive = true;
        session.version = 0L;

        SessionStartedEvent event = SessionStartedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(session.sessionId)
                .occurredOn(LocalDateTime.now())
                .sessionId(session.sessionId)
                .cardNumber(cardNumber)
                .accountNumber(accountNumber)
                .build();

        session.domainEvents.add(event);
        return session;
    }

    public static Session reconstruct(String sessionId, List<DomainEvent> events) {
        Session session = new Session();
        session.sessionId = sessionId;
        session.version = 0L;

        for (DomainEvent event : events) {
            session.apply(event);
        }

        return session;
    }

    public void validate() {
        if (!isActive) {
            throw new SessionExpiredException("Session is not active");
        }
        if (isExpired()) {
            expire();
            throw new SessionExpiredException("Session has expired");
        }
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryTime);
    }

    public void expire() {
        if (!isActive) {
            return;
        }

        this.isActive = false;
        this.version++;

        SessionExpiredEvent event = SessionExpiredEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.sessionId)
                .occurredOn(LocalDateTime.now())
                .sessionId(this.sessionId)
                .cardNumber(this.cardNumber)
                .accountNumber(this.accountNumber)
                .build();

        domainEvents.add(event);
    }

    public void extend() {
        validate();
        this.expiryTime = LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES);
        this.version++;
    }

    public long getRemainingSeconds() {
        if (!isActive || isExpired()) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), expiryTime).getSeconds();
    }

    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void apply(DomainEvent event) {
        if (event instanceof SessionStartedEvent startedEvent) {
            this.cardNumber = startedEvent.getCardNumber();
            this.accountNumber = startedEvent.getAccountNumber();
            this.startTime = startedEvent.getOccurredOn();
            this.expiryTime = startTime.plusMinutes(SESSION_TIMEOUT_MINUTES);
            this.isActive = true;
            this.version++;
        } else if (event instanceof SessionExpiredEvent) {
            this.isActive = false;
            this.version++;
        }
    }

    @Override
    public String toString() {
        return String.format("Session[%s, Card: %s, Active: %s, Expires: %s]",
                sessionId.substring(0, 8), maskCardNumber(), isActive, expiryTime);
    }

    private String maskCardNumber() {
        if (cardNumber == null || cardNumber.length() <= 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}