package com.sabya.atm.infrastructure.hardware.simulator;

import com.sabya.atm.domain.transaction.Transaction;
import com.sabya.atm.infrastructure.hardware.ReceiptPrinter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class ReceiptPrinterSimulator implements ReceiptPrinter {
    
    private static final double LOW_PAPER_THRESHOLD = 10.0;
    private double paperLevelPercentage = 100.0;
    private boolean operational = true;
    private final Path receiptDirectory;
    
    public ReceiptPrinterSimulator() {
        this.receiptDirectory = Paths.get("receipts");
        try {
            if (!Files.exists(receiptDirectory)) {
                Files.createDirectories(receiptDirectory);
            }
        } catch (IOException e) {
            log.error("Failed to create receipts directory", e);
        }
    }
    
    @Override
    public boolean printReceipt(Transaction transaction) {
        if (!operational) {
            log.error("Receipt printer: Printer is not operational");
            return false;
        }
        
        if (transaction == null) {
            log.error("Receipt printer: Cannot print receipt for null transaction");
            return false;
        }
        
        if (isPaperLevelLow()) {
            log.warn("Receipt printer: Paper level is low! Cannot print receipt.");
            return false;
        }
        
        try {
            Thread.sleep(50);
            
            String receiptContent = generateReceiptContent(transaction);
            
            String fileName = String.format("receipt_%s_%s.txt",
                transaction.getTransactionId(),
                transaction.getTimestamp().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
            );
            
            Path receiptFile = receiptDirectory.resolve(fileName);
            
            try (FileWriter writer = new FileWriter(receiptFile.toFile())) {
                writer.write(receiptContent);
            }
            
            paperLevelPercentage = Math.max(0, paperLevelPercentage - 0.1);
            
            log.info("Receipt printer: Receipt printed successfully - {}", fileName);
            log.debug("Receipt content:\n{}", receiptContent);
            
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Receipt printer: Interrupted during printing", e);
            return false;
        } catch (IOException e) {
            log.error("Receipt printer: Failed to write receipt file", e);
            return false;
        }
    }
    
    @Override
    public boolean isPaperLevelLow() {
        return paperLevelPercentage < LOW_PAPER_THRESHOLD;
    }
    
    @Override
    public double getPaperLevelPercentage() {
        return paperLevelPercentage;
    }
    
    @Override
    public boolean isOperational() {
        return operational;
    }
    

    private String generateReceiptContent(Transaction transaction) {
        StringBuilder receipt = new StringBuilder();
        
        receipt.append("Transaction ID: ").append(transaction.getTransactionId()).append("\n");
        receipt.append("Date: ").append(transaction.getTimestamp().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        receipt.append("Account: ").append(transaction.getAccountNumber().getMasked()).append("\n");
        receipt.append("Type: ").append(transaction.getType()).append("\n");
        receipt.append("Amount: ").append(transaction.getAmount()).append("\n");
        receipt.append("Status: ").append(transaction.getStatus()).append("\n");
        
        if (transaction.getType() == com.sabya.atm.domain.transaction.TransactionType.TRANSFER 
            && transaction.getToAccountNumber() != null) {
            receipt.append("To Account: ").append(transaction.getToAccountNumber().getMasked()).append("\n");
        }
        
        if (transaction.getFailureReason() != null) {
            receipt.append("Failure Reason: ").append(transaction.getFailureReason()).append("\n");
        }
        
        receipt.append("\n");
        
        return receipt.toString();
    }

    public void refillPaper(double percentage) {
        if (percentage < 0 || percentage > 100) {
            log.error("Receipt printer: Invalid paper refill percentage");
            return;
        }
        
        paperLevelPercentage = Math.min(100.0, paperLevelPercentage + percentage);
        log.info("Receipt printer: Paper refilled. New level: {}%", paperLevelPercentage);
    }
    

    public void setOperational(boolean operational) {
        this.operational = operational;
        log.info("Receipt printer: Operational status set to {}", operational);
    }
    

    public void reset() {
        log.info("Receipt printer: Simulator reset");
        this.paperLevelPercentage = 100.0;
        this.operational = true;
    }
}

