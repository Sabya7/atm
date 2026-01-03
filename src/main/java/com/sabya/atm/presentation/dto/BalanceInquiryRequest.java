package com.sabya.atm.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BalanceInquiryRequest {
    @NotBlank(message = "Account number is required")
    private String accountNumber;
    
    @NotBlank(message = "Session ID is required")
    private String sessionId;
}

