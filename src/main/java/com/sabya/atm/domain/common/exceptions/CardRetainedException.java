package com.sabya.atm.domain.common.exceptions;


public class CardRetainedException extends DomainException {
    
    public CardRetainedException(String message) {
        super(message);
    }
    
    public CardRetainedException(String cardNumber, String reason) {
        super(String.format("Card %s has been retained. Reason: %s", cardNumber, reason));
    }
}

