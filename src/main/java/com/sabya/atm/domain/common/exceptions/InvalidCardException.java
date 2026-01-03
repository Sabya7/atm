package com.sabya.atm.domain.common.exceptions;

public class InvalidCardException extends DomainException {
    
    public InvalidCardException(String message) {
        super(message);
    }
    
    public InvalidCardException(String cardNumber, String reason) {
        super(String.format("Invalid card %s. Reason: %s", cardNumber, reason));
    }
}

