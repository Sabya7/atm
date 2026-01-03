package com.sabya.atm.domain.common.exceptions;


import lombok.Getter;

@Getter
public class InvalidPINException extends DomainException {
    
    private final int remainingAttempts;
    
    public InvalidPINException(String message) {
        super(message);
        this.remainingAttempts = 0;
    }
    
    public InvalidPINException(String message, int remainingAttempts) {
        super(message);
        this.remainingAttempts = remainingAttempts;
    }

}

