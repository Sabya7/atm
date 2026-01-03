package com.sabya.atm.domain.authentication;

import java.util.Optional;


public interface SessionRepository {

    void save(Session session);

    Optional<Session> findById(String sessionId);

    Optional<Session> findActiveByCardNumber(String cardNumber);

    boolean existsById(String sessionId);

    void delete(String sessionId);

    void deleteExpiredSessions();
}