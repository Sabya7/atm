package com.sabya.atm.application.command;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class TransferFundsCommand implements Command {
    private UUID commandId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;
    private String sessionId;

    public TransferFundsCommand() {
        this.commandId = UUID.randomUUID();
    }

    public TransferFundsCommand(String fromAccountNumber, String toAccountNumber,
                                BigDecimal amount, String sessionId) {
        this();
        this.fromAccountNumber = fromAccountNumber;
        this.toAccountNumber = toAccountNumber;
        this.amount = amount;
        this.sessionId = sessionId;
    }
}
