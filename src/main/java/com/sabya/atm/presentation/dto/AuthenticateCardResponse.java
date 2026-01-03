package com.sabya.atm.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticateCardResponse {
    private String cardNumber;
    private String accountNumber;
    private boolean isValid;
    private String message;
}

