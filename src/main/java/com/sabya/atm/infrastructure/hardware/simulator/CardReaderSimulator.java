package com.sabya.atm.infrastructure.hardware.simulator;

import com.sabya.atm.infrastructure.hardware.CardReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class CardReaderSimulator implements CardReader {
    
    private String currentCardNumber;
    private boolean cardInserted;
    private boolean cardRetained;
    
    @Override
    public String readCard() {
        if (cardRetained) {
            log.warn("Card reader: Attempted to read retained card");
            return null;
        }
        
        if (cardInserted && currentCardNumber != null) {
            log.info("Card reader: Card read successfully - {}", maskCardNumber(currentCardNumber));
            return currentCardNumber;
        }
        
        log.warn("Card reader: No card inserted");
        return null;
    }
    
    @Override
    public boolean ejectCard() {
        if (!cardInserted) {
            log.warn("Card reader: No card to eject");
            return false;
        }
        
        if (cardRetained) {
            log.warn("Card reader: Cannot eject retained card");
            return false;
        }
        
        log.info("Card reader: Card ejected - {}", maskCardNumber(currentCardNumber));
        cardInserted = false;
        currentCardNumber = null;
        return true;
    }
    
    @Override
    public boolean retainCard() {
        if (!cardInserted) {
            log.warn("Card reader: No card to retain");
            return false;
        }
        
        log.warn("Card reader: Card retained for security - {}", maskCardNumber(currentCardNumber));
        cardRetained = true;
        cardInserted = false;
        return true;
    }
    
    @Override
    public boolean isCardInserted() {
        return cardInserted && !cardRetained;
    }
    

    public void simulateCardInsertion(String cardNumber) {
        if (cardInserted) {
            log.warn("Card reader: Card already inserted");
            return;
        }
        
        log.info("Card reader: Card inserted - {}", maskCardNumber(cardNumber));
        this.currentCardNumber = cardNumber;
        this.cardInserted = true;
        this.cardRetained = false;
    }
    

    public void reset() {
        log.info("Card reader: Simulator reset");
        this.currentCardNumber = null;
        this.cardInserted = false;
        this.cardRetained = false;
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() <= 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}

