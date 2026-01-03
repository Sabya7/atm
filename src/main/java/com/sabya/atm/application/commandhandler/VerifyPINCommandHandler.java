package com.sabya.atm.application.commandhandler;

import com.sabya.atm.application.command.VerifyPINCommand;
import com.sabya.atm.domain.authentication.Card;
import com.sabya.atm.domain.authentication.CardRepository;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.services.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerifyPINCommandHandler {

    private final AuthenticationService authenticationService;
    private final CardRepository cardRepository;

    public Session handle(VerifyPINCommand command) {
        if (command.getCardNumber() == null || command.getCardNumber().isBlank()) {
            throw new IllegalArgumentException("Card number cannot be null or empty");
        }
        if (command.getPin() == null || command.getPin().isBlank()) {
            throw new IllegalArgumentException("PIN cannot be null or empty");
        }

        Card card = cardRepository
                .findByCardNumber(command.getCardNumber())
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));

        authenticationService.verifyPIN(card, command.getPin());

        cardRepository.save(card);

        return authenticationService.createSession(card);
    }
}