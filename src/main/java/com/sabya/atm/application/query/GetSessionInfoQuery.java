package com.sabya.atm.application.query;

import lombok.Getter;

import java.util.UUID;

@Getter
public class GetSessionInfoQuery implements Query {
    private UUID queryId;
    private String sessionId;

    public GetSessionInfoQuery() {
        this.queryId = UUID.randomUUID();
    }

    public GetSessionInfoQuery(String sessionId) {
        this();
        this.sessionId = sessionId;
    }
}