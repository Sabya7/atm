package com.sabya.atm.infrastructure.persistence.eventstore;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;


@Repository
public interface EventStoreRepository extends JpaRepository<DomainEventEntity, UUID> {
    

    List<DomainEventEntity> findByAggregateIdOrderByOccurredOnAsc(String aggregateId);
    

    List<DomainEventEntity> findByEventTypeOrderByOccurredOnAsc(String eventType);
    

    @Query("SELECT e FROM DomainEventEntity e WHERE e.aggregateId = :aggregateId AND e.eventVersion > :version ORDER BY e.occurredOn ASC")
    List<DomainEventEntity> findEventsAfterVersion(
        @Param("aggregateId") String aggregateId,
        @Param("version") Integer version
    );
    

    @Query("SELECT COALESCE(MAX(e.eventVersion), 0) FROM DomainEventEntity e WHERE e.aggregateId = :aggregateId")
    Integer getLatestVersion(@Param("aggregateId") String aggregateId);
}

