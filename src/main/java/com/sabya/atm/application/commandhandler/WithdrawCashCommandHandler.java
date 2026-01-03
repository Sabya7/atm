package com.sabya.atm.application.commandhandler;

import com.sabya.atm.application.command.WithdrawCashCommand;
import com.sabya.atm.domain.account.Account;
import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.account.AccountRepository;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.common.exceptions.SessionExpiredException;
import com.sabya.atm.domain.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WithdrawCashCommandHandler {

    private final TransactionService transactionService;
    private final AccountRepository accountRepository;
    private final SessionRepository sessionRepository;


    public Account handle(WithdrawCashCommand command) {
        if (command.getAccountNumber() == null || command.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (command.getAmount() == null || command.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (command.getSessionId() == null || command.getSessionId().isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty");
        }

        Session session = sessionRepository
                .findById(command.getSessionId())
                .orElseThrow(() -> new SessionExpiredException("Session not found"));

        session.validate();
        AccountNumber accountNumber = AccountNumber.of(command.getAccountNumber());
        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        if (!account.getAccountNumber().getValue().equals(session.getAccountNumber())) {
            throw new IllegalArgumentException("Account does not belong to this session");
        }

        Money amount = Money.of(command.getAmount());

        transactionService.processWithdrawal(account, amount);

        accountRepository.save(account);

        return account;
    }
}