package com.sabya.atm.domain.authentication;

import lombok.Value;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Pattern;

@Value
public class PIN {
    static Pattern PIN_PATTERN = Pattern.compile("^\\d{4,6}$");
    static String HASH_ALGO = "SHA-256";
    String hashedValue;

    private PIN(String hashedValue) {
        if (hashedValue == null || hashedValue.isBlank()) {
            throw new IllegalArgumentException("Hashed PIN cannot be null or empty");
        }
        this.hashedValue = hashedValue;
    }

    public static PIN fromPlainText(String plainPin) {
        validateFormat(plainPin);
        String hashed = hashPin(plainPin);
        return new PIN(hashed);
    }

    public static PIN fromHashed(String hashedValue) {
        return new PIN(hashedValue);
    }

    public boolean verify(String plainPin) {
        if (plainPin == null) {
            return false;
        }
        String hashedInput = hashPin(plainPin);
        return this.hashedValue.equals(hashedInput);
    }

    public String getMasked() {
        return "****";
    }

    public static boolean isValidFormat(String pin) {
        if (pin == null) {
            return false;
        }
        return PIN_PATTERN.matcher(pin).matches();
    }

    private static void validateFormat(String pin) {
        if (!isValidFormat(pin)) {
            throw new IllegalArgumentException(
                    "PIN must be 4-6 digits"
            );
        }
    }

    private static String hashPin(String plainPin) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGO);
            byte[] hashBytes = digest.digest(plainPin.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }

    @Override
    public String toString() {
        return getMasked();
    }
}
