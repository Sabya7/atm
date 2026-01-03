package com.sabya.atm.application.command;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class WithdrawCashCommand implements Command {
    private UUID commandId;
    private String accountNumber;
    private BigDecimal amount;
    private String sessionId;

    public WithdrawCashCommand() {
        this.commandId = UUID.randomUUID();
    }

    public WithdrawCashCommand(String accountNumber, BigDecimal amount, String sessionId) {
        this();
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.sessionId = sessionId;
    }
}