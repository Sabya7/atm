package com.sabya.atm.domain.common.exceptions;


public class SessionExpiredException extends DomainException {
    
    public SessionExpiredException(String message) {
        super(message);
    }
}

