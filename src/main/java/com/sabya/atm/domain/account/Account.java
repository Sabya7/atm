package com.sabya.atm.domain.account;

import com.sabya.atm.domain.account.events.AccountBalanceUpdatedEvent;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.common.exceptions.InsufficientFundsException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Account {
    private String accountId;
    private AccountNumber accountNumber;
    private AccountType accountType;
    private Money balance;
    private Long version;

    private final List<DomainEvent> domainEvents = new ArrayList<>();


    private Account() {
    }

    public static Account create(AccountNumber accountNumber, AccountType accountType, Money initialBalance) {
        Account account = new Account();
        account.accountId = UUID.randomUUID().toString();
        account.accountNumber = accountNumber;
        account.accountType = accountType;
        account.balance = initialBalance != null ? initialBalance : Money.zero();
        account.version = 0L;
        return account;
    }

    public static Account reconstruct(String accountId, List<DomainEvent> events) {
        Account account = new Account();
        account.accountId = accountId;
        account.version = 0L;

        for (DomainEvent event : events) {
            account.apply(event);
        }

        return account;
    }

    public void withdraw(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (!hasSufficientFunds(amount)) {
            throw new InsufficientFundsException(
                    accountNumber.getValue(),
                    amount.getAmount().doubleValue(),
                    balance.getAmount().doubleValue()
            );
        }

        Money oldBalance = this.balance;
        this.balance = this.balance.subtract(amount);
        this.version++;

        AccountBalanceUpdatedEvent event = AccountBalanceUpdatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.accountId)
                .occurredOn(LocalDateTime.now())
                .accountId(this.accountId)
                .accountNumber(this.accountNumber.getValue())
                .oldBalance(oldBalance)
                .newBalance(this.balance)
                .transactionType("WITHDRAWAL")
                .amount(amount)
                .build();

        domainEvents.add(event);
    }

    public void deposit(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Money oldBalance = this.balance;
        this.balance = this.balance.add(amount);
        this.version++;

        AccountBalanceUpdatedEvent event = AccountBalanceUpdatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(this.accountId)
                .occurredOn(LocalDateTime.now())
                .accountId(this.accountId)
                .accountNumber(this.accountNumber.getValue())
                .oldBalance(oldBalance)
                .newBalance(this.balance)
                .transactionType("DEPOSIT")
                .amount(amount)
                .build();

        domainEvents.add(event);
    }

    public boolean hasSufficientFunds(Money amount) {
        return balance.isGreaterThanOrEqual(amount);
    }



    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    private void apply(DomainEvent event) {
        if (event instanceof AccountBalanceUpdatedEvent balanceEvent) {
            this.balance = balanceEvent.getNewBalance();
            this.version++;
        }
    }

    @Override
    public String toString() {
        return String.format("Account[%s, %s, Balance: %s]",
                accountNumber.getMasked(), accountType, balance);
    }
}
