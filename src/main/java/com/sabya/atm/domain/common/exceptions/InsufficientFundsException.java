package com.sabya.atm.domain.common.exceptions;


public class InsufficientFundsException extends DomainException {
    
    public InsufficientFundsException(String message) {
        super(message);
    }
    
    public InsufficientFundsException(String accountNumber, double requestedAmount, double availableBalance) {
        super(String.format(
            "Insufficient funds in account %s. Requested: %.2f, Available: %.2f",
            accountNumber, requestedAmount, availableBalance
        ));
    }
}

