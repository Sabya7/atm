package com.sabya.atm.application.queryhandler;

import com.sabya.atm.application.query.GetSessionInfoQuery;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetSessionInfoQueryHandler {

    private final SessionRepository sessionRepository;

    public Session handle(GetSessionInfoQuery query) {
        if (query.getSessionId() == null || query.getSessionId().isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty");
        }

        return sessionRepository
                .findById(query.getSessionId())
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
    }
}