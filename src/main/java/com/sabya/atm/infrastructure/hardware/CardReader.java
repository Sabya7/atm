package com.sabya.atm.infrastructure.hardware;


public interface CardReader {
    
    
    String readCard();
    
    
    boolean ejectCard();
    
    
    boolean retainCard();
    
    
    boolean isCardInserted();
}

