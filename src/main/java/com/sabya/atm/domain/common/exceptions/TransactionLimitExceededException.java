package com.sabya.atm.domain.common.exceptions;

public class TransactionLimitExceededException extends DomainException {
    
    public TransactionLimitExceededException(String message) {
        super(message);
    }
    
    public TransactionLimitExceededException(String limitType, double limit, double requestedAmount) {
        super(String.format(
            "%s limit exceeded. Limit: %.2f, Requested: %.2f",
            limitType, limit, requestedAmount
        ));
    }
}

