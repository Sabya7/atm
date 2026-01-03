package com.sabya.atm.infrastructure.hardware.simulator;

import com.sabya.atm.infrastructure.hardware.Keypad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Scanner;
import java.util.regex.Pattern;

@Component
@Slf4j
public class KeypadSimulator implements Keypad {
    
    private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{4,6}$");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    
    private final Scanner scanner;
    
    public KeypadSimulator() {
        this.scanner = new Scanner(System.in);
    }
    
    @Override
    public String readPIN() {
        log.info("Keypad: Please enter PIN (4-6 digits): ");
        
        String input = scanner.nextLine().trim();
        
        if (PIN_PATTERN.matcher(input).matches()) {
            log.info("Keypad: PIN entered (masked)");
            return input;
        } else {
            log.warn("Keypad: Invalid PIN format");
            throw new IllegalArgumentException("Invalid PIN format. Must be 4-6 digits.");
        }
    }
    
    @Override
    public String readAmount() {
        log.info("Keypad: Please enter amount: ");
        
        String input = scanner.nextLine().trim();
        
        if (AMOUNT_PATTERN.matcher(input).matches()) {
            log.info("Keypad: Amount entered: {}", input);
            return input;
        } else {
            log.warn("Keypad: Invalid amount format");
            throw new IllegalArgumentException("Invalid amount format.");
        }
    }
    
    @Override
    public int readOption(String[] options) {
        if (options == null || options.length == 0) {
            throw new IllegalArgumentException("No options available");
        }
        
        log.info("Keypad: Please select an option:");
        for (int i = 0; i < options.length; i++) {
            log.info("  {}: {}", i + 1, options[i]);
        }
        
        try {
            String input = scanner.nextLine().trim();
            int choice = Integer.parseInt(input);
            
            if (choice < 1 || choice > options.length) {
                log.warn("Keypad: Invalid option selected: {}", choice);
                throw new IllegalArgumentException(
                    String.format("Invalid option. Please select 1-%d", options.length)
                );
            }
            
            log.info("Keypad: Option selected: {} - {}", choice, options[choice - 1]);
            return choice;
        } catch (NumberFormatException e) {
            log.warn("Keypad: Invalid input for option selection");
            throw new IllegalArgumentException("Invalid option. Please enter a number.");
        }
    }
    
    @Override
    public boolean readYesNo() {
        log.info("Keypad: Please enter (Y)es or (N)o: ");
        
        String input = scanner.nextLine().trim().toUpperCase();
        
        if (input.equals("Y") || input.equals("YES")) {
            log.info("Keypad: Yes selected");
            return true;
        } else if (input.equals("N") || input.equals("NO")) {
            log.info("Keypad: No selected");
            return false;
        } else {
            log.warn("Keypad: Invalid input for yes/no");
            throw new IllegalArgumentException("Invalid input. Please enter Y or N.");
        }
    }
    

    public void simulatePINEntry(String pin) {
        log.info("Keypad: Simulated PIN entry (masked)");
    }

    public void simulateAmountEntry(String amount) {
        log.info("Keypad: Simulated amount entry: {}", amount);
    }
}

