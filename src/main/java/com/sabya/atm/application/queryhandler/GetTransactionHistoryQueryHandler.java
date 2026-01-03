package com.sabya.atm.application.queryhandler;

import com.sabya.atm.application.query.GetTransactionHistoryQuery;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.domain.authentication.SessionRepository;
import com.sabya.atm.domain.common.exceptions.SessionExpiredException;
import com.sabya.atm.domain.transaction.Transaction;
import com.sabya.atm.domain.transaction.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class GetTransactionHistoryQueryHandler {

    private final TransactionRepository transactionRepository;
    private final SessionRepository sessionRepository;


    public List<Transaction> handle(GetTransactionHistoryQuery query) {
        if (query.getAccountNumber() == null || query.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (query.getSessionId() == null || query.getSessionId().isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be null or empty");
        }
        if (query.getLimit() <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        Session session = sessionRepository
                .findById(query.getSessionId())
                .orElseThrow(() -> new SessionExpiredException("Session not found"));

        session.validate();

        if (!query.getAccountNumber().equals(session.getAccountNumber())) {
            throw new IllegalArgumentException("Account does not belong to this session");
        }

        return transactionRepository.findRecentByAccountNumber(
                query.getAccountNumber(),
                query.getLimit()
        );
    }
}