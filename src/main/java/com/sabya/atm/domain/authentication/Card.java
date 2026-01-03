package com.sabya.atm.domain.authentication;

import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.authentication.events.CardInsertedEvent;
import com.sabya.atm.domain.authentication.events.CardRetainedEvent;
import com.sabya.atm.domain.authentication.events.CardValidatedEvent;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.exceptions.InvalidCardException;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Card {
    private String cardId;
    private String cardNumber;
    private AccountNumber accountNumber;
    private LocalDate expiryDate;
    private boolean isActive;
    private boolean isRetained;
    private Long version;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Card() {
    }

    public static Card create(String cardNumber, AccountNumber accountNumber, LocalDate expiryDate) {
        Card card = new Card();
        card.cardId = UUID.randomUUID().toString();
        card.cardNumber = cardNumber;
        card.accountNumber = accountNumber;
        card.expiryDate = expiryDate;
        card.isActive = true;
        card.isRetained = false;
        card.version = 0L;
        return card;
    }

    public static Card reconstruct(String cardId, List<DomainEvent> events) {
        Card card = new Card();
        card.cardId = cardId;
        card.version = 0L;

        for (DomainEvent event : events) {
            card.apply(event);
        }

        return card;
    }

    public void validate() {
        if (isRetained) {
            throw new InvalidCardException(cardNumber, "Card has been retained");
        }
        if (!isActive) {
            throw new InvalidCardException(cardNumber, "Card is not active");
        }
        if (isExpired()) {
            throw new InvalidCardException(cardNumber, "Card has expired");
        }

        CardValidatedEvent event = CardValidatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.cardId)
                .occurredOn(LocalDateTime.now())
                .cardNumber(this.cardNumber)
                .accountNumber(this.accountNumber.getValue())
                .build();

        domainEvents.add(event);
        this.version++;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public void retain(String reason) {
        if (isRetained) {
            return;
        }

        this.isRetained = true;
        this.isActive = false;
        this.version++;

        CardRetainedEvent event = CardRetainedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.cardId)
                .occurredOn(LocalDateTime.now())
                .cardNumber(this.cardNumber)
                .accountNumber(this.accountNumber.getValue())
                .reason(reason)
                .build();

        domainEvents.add(event);
    }

    public void deactivate() {
        this.isActive = false;
        this.version++;
    }

    public void markAsInserted() {
        CardInsertedEvent event = CardInsertedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.cardId)
                .occurredOn(LocalDateTime.now())
                .cardNumber(this.cardNumber)
                .accountNumber(this.accountNumber.getValue())
                .build();

        domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void apply(DomainEvent event) {
        if (event instanceof CardRetainedEvent) {
            this.isRetained = true;
            this.isActive = false;
            this.version++;
        } else if (event instanceof CardValidatedEvent) {
            this.version++;
        }
    }

    @Override
    public String toString() {
        return String.format("Card[%s, Account: %s, Expiry: %s, Active: %s, Retained: %s]",
                maskCardNumber(), accountNumber.getMasked(), expiryDate, isActive, isRetained);
    }

    private String maskCardNumber() {
        if (cardNumber == null || cardNumber.length() <= 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}
