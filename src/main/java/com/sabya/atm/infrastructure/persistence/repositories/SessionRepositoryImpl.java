package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.infrastructure.persistence.entities.SessionEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.EventStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SessionRepositoryImpl implements SessionRepository {

    private final SessionJpaRepository jpaRepository;
    private final EventStoreService eventStoreService;

    @Override
    public void save(Session session) {
        for (DomainEvent event : session.getDomainEvents()) {
            eventStoreService.saveEvent(event, "Session");
        }

        SessionEntity entity = toEntity(session);
        jpaRepository.save(entity);

        session.clearDomainEvents();
    }

    @Override
    public Optional<Session> findById(String sessionId) {
        var events = eventStoreService.getEventsByAggregateId(sessionId);

        if (events.isEmpty()) {
            return Optional.empty();
        }

        Session session = Session.reconstruct(sessionId,
                events.stream()
                        .map(this::toDomainEvent)
                        .toList()
        );

        return Optional.of(session);
    }

    @Override
    public Optional<Session> findActiveByCardNumber(String cardNumber) {
        Optional<SessionEntity> entityOpt = jpaRepository.findByCardNumberAndIsActive(cardNumber, true);

        if (entityOpt.isEmpty()) {
            return Optional.empty();
        }

        return findById(entityOpt.get().getSessionId());
    }

    @Override
    public boolean existsById(String sessionId) {
        return jpaRepository.existsById(sessionId);
    }

    @Override
    public void delete(String sessionId) {
        jpaRepository.deleteById(sessionId);
    }

    @Override
    public void deleteExpiredSessions() {
        jpaRepository.deleteByIsActiveFalseAndExpiryTimeBefore(LocalDateTime.now());
    }


    private SessionEntity toEntity(Session session) {
        return SessionEntity.builder()
                .sessionId(session.getSessionId())
                .cardNumber(session.getCardNumber())
                .accountNumber(session.getAccountNumber())
                .startTime(session.getStartTime())
                .expiryTime(session.getExpiryTime())
                .isActive(session.isActive())
                .version(session.getVersion())
                .build();
    }

    private DomainEvent toDomainEvent(com.sabya.atm.infrastructure.persistence.eventstore.DomainEventEntity entity) {
        throw new UnsupportedOperationException("Event deserialization not yet implemented");
    }
}