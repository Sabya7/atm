package com.sabya.atm.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthenticateCardRequest {
    @NotBlank(message = "Card number is required")
    private String cardNumber;
}

