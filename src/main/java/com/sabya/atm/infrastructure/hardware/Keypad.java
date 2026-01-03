package com.sabya.atm.infrastructure.hardware;


public interface Keypad {
    
    
    String readPIN();
    
    
    String readAmount();
    
    
    int readOption(String[] options);
    
    
    boolean readYesNo();
}

