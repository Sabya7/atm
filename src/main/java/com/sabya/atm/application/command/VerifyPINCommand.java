package com.sabya.atm.application.command;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
public class VerifyPINCommand implements Command {
    private UUID commandId;
    private String cardNumber;
    private String pin;

    public VerifyPINCommand() {
        this.commandId = UUID.randomUUID();
    }

    public VerifyPINCommand(String cardNumber, String pin) {
        this();
        this.cardNumber = cardNumber;
        this.pin = pin;
    }
}