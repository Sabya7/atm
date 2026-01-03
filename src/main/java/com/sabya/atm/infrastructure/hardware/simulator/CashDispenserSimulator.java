package com.sabya.atm.infrastructure.hardware.simulator;

import com.sabya.atm.domain.common.Money;
import com.sabya.atm.infrastructure.hardware.CashDispenser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
@Slf4j
public class CashDispenserSimulator implements CashDispenser {
    
    private Money totalCapacity;
    private Money currentCash;
    private static final Money LOW_CASH_THRESHOLD = Money.of(500.0);
    private static final double LOW_CASH_PERCENTAGE = 20.0;
    
    public CashDispenserSimulator() {
        this.totalCapacity = Money.of(10000.0);
        this.currentCash = Money.of(5000.0);
    }
    
    @Override
    public boolean dispenseCash(Money amount) {
        if (amount == null || !amount.isPositive()) {
            log.error("Cash dispenser: Invalid amount to dispense");
            return false;
        }
        
        if (!hasSufficientCash(amount)) {
            log.error("Cash dispenser: Insufficient cash. Available: {}, Requested: {}", 
                currentCash, amount);
            return false;
        }
        
        try {
            Thread.sleep(100);
            
            currentCash = currentCash.subtract(amount);
            
            log.info("Cash dispenser: Dispensed {}. Remaining: {}", amount, currentCash);
            
            if (isCashLevelLow()) {
                log.warn("Cash dispenser: Cash level is low! Current: {}", currentCash);
            }
            
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Cash dispenser: Interrupted during cash dispensing", e);
            return false;
        }
    }
    
    @Override
    public Money getAvailableCash() {
        return currentCash;
    }
    
    @Override
    public boolean isCashLevelLow() {
        boolean lowByAmount = currentCash.isLessThan(LOW_CASH_THRESHOLD);
        boolean lowByPercentage = getCashLevelPercentage() < LOW_CASH_PERCENTAGE;
        
        return lowByAmount || lowByPercentage;
    }
    
    @Override
    public double getCashLevelPercentage() {
        if (totalCapacity.isZero()) {
            return 0.0;
        }
        
        BigDecimal percentage = currentCash.getAmount()
            .divide(totalCapacity.getAmount(), 4, java.math.RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        return percentage.doubleValue();
    }
    
    @Override
    public boolean hasSufficientCash(Money amount) {
        if (amount == null) {
            return false;
        }
        
        return currentCash.isGreaterThanOrEqual(amount);
    }
    

    public void replenishCash(Money amount) {
        if (amount == null || !amount.isPositive()) {
            log.error("Cash dispenser: Invalid amount to replenish");
            return;
        }
        
        Money newAmount = currentCash.add(amount);
        
        if (newAmount.isGreaterThan(totalCapacity)) {
            log.warn("Cash dispenser: Replenishment would exceed capacity. Setting to maximum.");
            currentCash = totalCapacity;
        } else {
            currentCash = newAmount;
        }
        
        log.info("Cash dispenser: Replenished {}. New total: {}", amount, currentCash);
    }
    

    public void setCapacity(Money capacity) {
        if (capacity == null || !capacity.isPositive()) {
            log.error("Cash dispenser: Invalid capacity");
            return;
        }
        
        this.totalCapacity = capacity;
        
        if (currentCash.isGreaterThan(totalCapacity)) {
            currentCash = totalCapacity;
        }
        
        log.info("Cash dispenser: Capacity set to {}", totalCapacity);
    }
    

    public void reset() {
        log.info("Cash dispenser: Simulator reset");
        this.totalCapacity = Money.of(10000.0);
        this.currentCash = Money.of(5000.0);
    }
}

