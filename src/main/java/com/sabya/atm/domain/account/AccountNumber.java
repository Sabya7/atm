package com.sabya.atm.domain.account;

import lombok.Value;

import java.util.regex.Pattern;

@Value
public class AccountNumber {
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^\\d{8,12}$");

    String value;

    private AccountNumber(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (!isValid(value)) {
            throw new IllegalArgumentException(
                    "Invalid account number format. Must be 8-12 digits."
            );
        }
        this.value = value;
    }

    public static AccountNumber of(String value) {
        return new AccountNumber(value);
    }

    public static boolean isValid(String accountNumber) {
        if (accountNumber == null) {
            return false;
        }
        return ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches();
    }

    public String getMasked() {
        if (value.length() <= 4) {
            return "****";
        }
        int lastDigits = 4;
        String lastPart = value.substring(value.length() - lastDigits);
        return "****" + lastPart;
    }

    @Override
    public String toString() {
        return getMasked();
    }
}