package com.sabya.atm.application.command;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
public class AuthenticateCardCommand implements Command {
    private UUID commandId;
    private String cardNumber;

    public AuthenticateCardCommand() {
        this.commandId = UUID.randomUUID();
    }

    public AuthenticateCardCommand(String cardNumber) {
        this();
        this.cardNumber = cardNumber;
    }
}