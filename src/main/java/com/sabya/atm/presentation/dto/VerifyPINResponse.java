package com.sabya.atm.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPINResponse {
    private String sessionId;
    private boolean verified;
    private String message;
    private int remainingAttempts;
}

