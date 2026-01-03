package com.sabya.atm.infrastructure.hardware;

import com.sabya.atm.domain.common.Money;


public interface CashDispenser {
    
    
    boolean dispenseCash(Money amount);
    
    
    Money getAvailableCash();
    
    
    boolean isCashLevelLow();
    
    
    double getCashLevelPercentage();
    
    
    boolean hasSufficientCash(Money amount);
}

