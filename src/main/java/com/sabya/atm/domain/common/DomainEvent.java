package com.sabya.atm.domain.common;

import java.time.LocalDateTime;
import java.util.UUID;


public interface DomainEvent {

    UUID getEventId();
    
    LocalDateTime getOccurredOn();
    
    String getEventType();
    
    String getAggregateId();
}

