package com.sabya.atm.application.query;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GetAccountInfoQuery implements Query {
    private UUID queryId;
    private String accountNumber;
    private String sessionId;

    public GetAccountInfoQuery() {
        this.queryId = UUID.randomUUID();
    }

    public GetAccountInfoQuery(String accountNumber, String sessionId) {
        this();
        this.accountNumber = accountNumber;
        this.sessionId = sessionId;
    }
}