package com.sabya.atm.application.queryhandler;

import com.sabya.atm.application.query.GetBalanceQuery;
import com.sabya.atm.domain.account.Account;
import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.account.AccountRepository;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.common.exceptions.SessionExpiredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GetBalanceQueryHandler {

    private final AccountRepository accountRepository;
    private final SessionRepository sessionRepository;


    public Money handle(GetBalanceQuery query) {
        if (query.getAccountNumber() == null || query.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (query.getSessionId() == null || query.getSessionId().isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty");
        }

        Session session = sessionRepository
                .findById(query.getSessionId())
                .orElseThrow(() -> new SessionExpiredException("Session not found"));

        session.validate();

        AccountNumber accountNumber = AccountNumber.of(query.getAccountNumber());
        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        if (!account.getAccountNumber().getValue().equals(session.getAccountNumber())) {
            throw new IllegalArgumentException("Account does not belong to this session");
        }

        return account.getBalance();
    }
}