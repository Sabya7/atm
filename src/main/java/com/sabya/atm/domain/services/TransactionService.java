package com.sabya.atm.domain.services;

import com.sabya.atm.domain.account.Account;
import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.account.AccountRepository;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.common.exceptions.DomainException;
import com.sabya.atm.domain.common.exceptions.InsufficientFundsException;
import com.sabya.atm.domain.common.exceptions.TransactionLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;

    private static final Money DAILY_WITHDRAWAL_LIMIT = Money.of(500.0);
    private static final Money PER_TRANSACTION_WITHDRAWAL_LIMIT = Money.of(300.0);
    private static final Money DAILY_TRANSFER_LIMIT = Money.of(2000.0);
    private static final Money PER_TRANSACTION_TRANSFER_LIMIT = Money.of(1000.0);


    public void processWithdrawal(Account account, Money amount) {
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        if (amount.isGreaterThan(PER_TRANSACTION_WITHDRAWAL_LIMIT)) {
            throw new TransactionLimitExceededException(
                    "Per-transaction withdrawal limit",
                    PER_TRANSACTION_WITHDRAWAL_LIMIT.getAmount().doubleValue(),
                    amount.getAmount().doubleValue()
            );
        }

        if (!account.hasSufficientFunds(amount)) {
            throw new InsufficientFundsException(
                    account.getAccountNumber().getValue(),
                    amount.getAmount().doubleValue(),
                    account.getBalance().getAmount().doubleValue()
            );
        }

        account.withdraw(amount);

        accountRepository.save(account);
    }

    public void processTransfer(
            Account fromAccount,
            AccountNumber toAccountNumber,
            Money amount
    ) {
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        if (amount.isGreaterThan(PER_TRANSACTION_TRANSFER_LIMIT)) {
            throw new TransactionLimitExceededException(
                    "Per-transaction transfer limit",
                    PER_TRANSACTION_TRANSFER_LIMIT.getAmount().doubleValue(),
                    amount.getAmount().doubleValue()
            );
        }

        if (!fromAccount.hasSufficientFunds(amount)) {
            throw new InsufficientFundsException(
                    fromAccount.getAccountNumber().getValue(),
                    amount.getAmount().doubleValue(),
                    fromAccount.getBalance().getAmount().doubleValue()
            );
        }

        Account toAccount = accountRepository
                .findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new DomainException(
                        String.format("Destination account not found: %s", toAccountNumber.getValue())
                ));

        if (fromAccount.getAccountNumber().equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }


    public boolean isWithinWithdrawalLimits(Money amount) {
        return amount.isLessThanOrEqual(PER_TRANSACTION_WITHDRAWAL_LIMIT);
    }


    public boolean isWithinTransferLimits(Money amount) {
        return amount.isLessThanOrEqual(PER_TRANSACTION_TRANSFER_LIMIT);
    }

    public Money getPerTransactionWithdrawalLimit() {
        return PER_TRANSACTION_WITHDRAWAL_LIMIT;
    }

    public Money getPerTransactionTransferLimit() {
        return PER_TRANSACTION_TRANSFER_LIMIT;
    }
}
