package com.sabya.atm.infrastructure.persistence.eventstore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sabya.atm.domain.common.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventStoreService {
    
    private final EventStoreRepository eventStoreRepository;
    private final ObjectMapper objectMapper;
    

    @Transactional
    public void saveEvent(DomainEvent event, String aggregateType) {
        try {
            Integer currentVersion = eventStoreRepository.getLatestVersion(event.getAggregateId());
            Integer nextVersion = currentVersion + 1;
            
            String eventData = objectMapper.writeValueAsString(event);
            
            DomainEventEntity entity = DomainEventEntity.builder()
                .eventId(event.getEventId())
                .aggregateId(event.getAggregateId())
                .aggregateType(aggregateType)
                .eventType(event.getEventType())
                .eventData(eventData)
                .eventVersion(nextVersion)
                .occurredOn(event.getOccurredOn())
                .build();
            
            eventStoreRepository.save(entity);
            
            log.debug("Saved event {} for aggregate {}", event.getEventType(), event.getAggregateId());
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize event {}", event.getEventType(), e);
            throw new RuntimeException("Failed to save event", e);
        }
    }

    @Transactional(readOnly = true)
    public List<DomainEventEntity> getEventsByAggregateId(String aggregateId) {
        return eventStoreRepository.findByAggregateIdOrderByOccurredOnAsc(aggregateId);
    }
    

    @Transactional(readOnly = true)
    public List<DomainEventEntity> getEventsByType(String eventType) {
        return eventStoreRepository.findByEventTypeOrderByOccurredOnAsc(eventType);
    }
    

    @Transactional(readOnly = true)
    public Integer getLatestVersion(String aggregateId) {
        return eventStoreRepository.getLatestVersion(aggregateId);
    }
}

