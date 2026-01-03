package com.sabya.atm.application.query;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GetBalanceQuery implements Query {
    private UUID queryId;
    private String accountNumber;
    private String sessionId;

    public GetBalanceQuery() {
        this.queryId = UUID.randomUUID();
    }

    public GetBalanceQuery(String accountNumber, String sessionId) {
        this();
        this.accountNumber = accountNumber;
        this.sessionId = sessionId;
    }
}
