package com.sabya.atm.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawCashResponse {
    private String transactionId;
    private String accountNumber;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String currency;
    private boolean success;
    private String message;
}

