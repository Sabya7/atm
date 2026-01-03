package com.sabya.atm.application.command;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
public class EndSessionCommand implements Command {
    private UUID commandId;
    private String sessionId;

    public EndSessionCommand() {
        this.commandId = UUID.randomUUID();
    }

    public EndSessionCommand(String sessionId) {
        this();
        this.sessionId = sessionId;
    }
}
