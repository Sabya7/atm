package com.sabya.atm.domain.services;

import com.sabya.atm.domain.authentication.Card;
import com.sabya.atm.domain.authentication.CardRepository;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import com.sabya.atm.domain.common.exceptions.CardRetainedException;
import com.sabya.atm.domain.common.exceptions.InvalidCardException;
import com.sabya.atm.domain.common.exceptions.InvalidPINException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final CardRepository cardRepository;
    private final SessionRepository sessionRepository;

    private static final int MAX_PIN_ATTEMPTS = 3;

    public Card validateCard(String cardNumber) {
        Card card = cardRepository
                .findByCardNumber(cardNumber)
                .orElseThrow(() -> new InvalidCardException(
                        cardNumber,
                        "Card not found"
                ));

        card.validate();

        cardRepository.save(card);

        return card;
    }


    public void verifyPIN(Card card, String plainPin) {
        if (card.isRetained()) {
            throw new CardRetainedException(
                    card.getCardNumber(),
                    "Card has been retained"
            );
        }

        boolean isValid = verifyPINAgainstSystem(card, plainPin);

        if (!isValid) {
            handleFailedPINAttempt(card);
            return;
        }

    }


    public Session createSession(Card card) {
        Optional<Session> existingSession = sessionRepository
                .findActiveByCardNumber(card.getCardNumber());

        if (existingSession.isPresent()) {
            Session session = existingSession.get();
            if (session.isExpired()) {
                session.expire();
                sessionRepository.save(session);
            } else {
                session.extend();
                sessionRepository.save(session);
                return session;
            }
        }

        Session session = Session.start(
                card.getCardNumber(),
                card.getAccountNumber().getValue()
        );

        sessionRepository.save(session);
        return session;
    }

    public void endSession(String sessionId) {
        Session session = sessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        session.expire();
        sessionRepository.save(session);
    }

    public Session validateSession(String sessionId) {
        Session session = sessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        session.validate();
        return session;
    }

    private boolean verifyPINAgainstSystem(Card card, String plainPin) {
        return true;
    }


    private void handleFailedPINAttempt(Card card) {

        int remainingAttempts = getRemainingAttempts(card);

        if (remainingAttempts <= 1) {
            card.retain("Too many failed PIN attempts");
            cardRepository.save(card);
            throw new CardRetainedException(
                    card.getCardNumber(),
                    "Card retained due to too many failed PIN attempts"
            );
        } else {
            throw new InvalidPINException(
                    String.format("Invalid PIN. %d attempts remaining", remainingAttempts - 1),
                    remainingAttempts - 1
            );
        }
    }

    private int getRemainingAttempts(Card card) {
        return MAX_PIN_ATTEMPTS;
    }
}