package com.sabya.atm.infrastructure.hardware;

import com.sabya.atm.domain.transaction.Transaction;


public interface ReceiptPrinter {
    

    boolean printReceipt(Transaction transaction);
    

    boolean isPaperLevelLow();
    

    double getPaperLevelPercentage();
    

    boolean isOperational();
}

