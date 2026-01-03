package com.sabya.atm.application.commandhandler;

import com.sabya.atm.application.command.AuthenticateCardCommand;
import com.sabya.atm.domain.authentication.Card;
import com.sabya.atm.domain.services.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticateCardCommandHandler {

    private final AuthenticationService authenticationService;

    public Card handle(AuthenticateCardCommand command) {
        if (command.getCardNumber() == null || command.getCardNumber().isBlank()) {
            throw new IllegalArgumentException("Card number cannot be null or empty");
        }

        Card card = authenticationService.validateCard(command.getCardNumber());

        card.markAsInserted();

        return card;
    }
}
