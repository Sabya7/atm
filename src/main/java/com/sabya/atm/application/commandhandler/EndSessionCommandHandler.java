package com.sabya.atm.application.commandhandler;

import com.sabya.atm.application.command.EndSessionCommand;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EndSessionCommandHandler {

    private final SessionRepository sessionRepository;

    public void handle(EndSessionCommand command) {
        if (command.getSessionId() == null || command.getSessionId().isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty");
        }

        Session session = sessionRepository
                .findById(command.getSessionId())
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        session.expire();

        sessionRepository.save(session);
    }
}
