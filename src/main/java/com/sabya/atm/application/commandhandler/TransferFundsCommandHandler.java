package com.sabya.atm.application.commandhandler;

import com.sabya.atm.application.command.TransferFundsCommand;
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
public class TransferFundsCommandHandler {

    private final TransactionService transactionService;
    private final AccountRepository accountRepository;
    private final SessionRepository sessionRepository;

    public Account handle(TransferFundsCommand command) {
        if (command.getFromAccountNumber() == null || command.getFromAccountNumber().isBlank()) {
            throw new IllegalArgumentException("From account number cannot be null or empty");
        }
        if (command.getToAccountNumber() == null || command.getToAccountNumber().isBlank()) {
            throw new IllegalArgumentException("To account number cannot be null or empty");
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

        AccountNumber fromAccountNumber = AccountNumber.of(command.getFromAccountNumber());
        Account fromAccount = accountRepository
                .findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));

        if (!fromAccount.getAccountNumber().getValue().equals(session.getAccountNumber())) {
            throw new IllegalArgumentException("Account does not belong to this session");
        }

        Money amount = Money.of(command.getAmount());

        AccountNumber toAccountNumber = AccountNumber.of(command.getToAccountNumber());

        transactionService.processTransfer(fromAccount, toAccountNumber, amount);

        accountRepository.save(fromAccount);

        return fromAccount;
    }
}