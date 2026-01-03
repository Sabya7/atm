package com.sabya.atm.application.query;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GetTransactionHistoryQuery implements Query {
    private UUID queryId;
    private String accountNumber;
    private String sessionId;
    private int limit;

    public GetTransactionHistoryQuery() {
        this.queryId = UUID.randomUUID();
        this.limit = 10;
    }

    public GetTransactionHistoryQuery(String accountNumber, String sessionId) {
        this();
        this.accountNumber = accountNumber;
        this.sessionId = sessionId;
    }

    public GetTransactionHistoryQuery(String accountNumber, String sessionId, int limit) {
        this();
        this.accountNumber = accountNumber;
        this.sessionId = sessionId;
        this.limit = limit;
    }
}
