package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.domain.authentication.Card;
import com.sabya.atm.domain.authentication.CardRepository;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.infrastructure.persistence.entities.CardEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.DomainEventEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.EventStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CardRepositoryImpl implements CardRepository {

    private final CardJpaRepository jpaRepository;
    private final EventStoreService eventStoreService;

    @Override
    public void save(Card card) {
        for (DomainEvent event : card.getDomainEvents()) {
            eventStoreService.saveEvent(event, "Card");
        }

        CardEntity entity = toEntity(card);
        jpaRepository.save(entity);

        card.clearDomainEvents();
    }

    @Override
    public Optional<Card> findById(String cardId) {
        var events = eventStoreService.getEventsByAggregateId(cardId);

        if (events.isEmpty()) {
            return Optional.empty();
        }

        Card card = Card.reconstruct(cardId,
                events.stream()
                        .map(this::toDomainEvent)
                        .toList()
        );

        return Optional.of(card);
    }

    @Override
    public Optional<Card> findByCardNumber(String cardNumber) {
        Optional<CardEntity> entityOpt = jpaRepository.findByCardNumber(cardNumber);

        if (entityOpt.isEmpty()) {
            return Optional.empty();
        }

        return findById(entityOpt.get().getCardId());
    }

    @Override
    public boolean existsByCardNumber(String cardNumber) {
        return jpaRepository.existsByCardNumber(cardNumber);
    }

    @Override
    public void delete(String cardId) {
        jpaRepository.deleteById(cardId);
    }


    private CardEntity toEntity(Card card) {
        return CardEntity.builder()
                .cardId(card.getCardId())
                .cardNumber(card.getCardNumber())
                .accountNumber(card.getAccountNumber().getValue())
                .expiryDate(card.getExpiryDate())
                .isActive(card.isActive())
                .isRetained(card.isRetained())
                .version(card.getVersion())
                .build();
    }

    private DomainEvent toDomainEvent(DomainEventEntity entity) {
        throw new UnsupportedOperationException("Event deserialization not yet implemented");
    }
}