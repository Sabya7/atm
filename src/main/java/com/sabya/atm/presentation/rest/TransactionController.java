package com.sabya.atm.presentation.rest;

import com.sabya.atm.application.command.TransferFundsCommand;
import com.sabya.atm.application.command.WithdrawCashCommand;
import com.sabya.atm.application.commandhandler.TransferFundsCommandHandler;
import com.sabya.atm.application.commandhandler.WithdrawCashCommandHandler;
import com.sabya.atm.application.query.GetBalanceQuery;
import com.sabya.atm.application.query.GetTransactionHistoryQuery;
import com.sabya.atm.application.queryhandler.GetBalanceQueryHandler;
import com.sabya.atm.application.queryhandler.GetTransactionHistoryQueryHandler;
import com.sabya.atm.domain.account.Account;
import com.sabya.atm.domain.common.Money;
import com.sabya.atm.domain.transaction.Transaction;
import com.sabya.atm.presentation.dto.BalanceInquiryRequest;
import com.sabya.atm.presentation.dto.BalanceResponse;
import com.sabya.atm.presentation.dto.TransferFundsRequest;
import com.sabya.atm.presentation.dto.TransferFundsResponse;
import com.sabya.atm.presentation.dto.WithdrawCashRequest;
import com.sabya.atm.presentation.dto.WithdrawCashResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/atm")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {
    
    private final WithdrawCashCommandHandler withdrawCashCommandHandler;
    private final TransferFundsCommandHandler transferFundsCommandHandler;
    private final GetBalanceQueryHandler getBalanceQueryHandler;
    private final GetTransactionHistoryQueryHandler getTransactionHistoryQueryHandler;
    
    
    @PostMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(
        @Valid @RequestBody BalanceInquiryRequest request) {
        
        log.info("Balance inquiry request for account: {}", maskAccountNumber(request.getAccountNumber()));
        
        try {
            GetBalanceQuery query = new GetBalanceQuery(request.getAccountNumber(), request.getSessionId());
            Money balance = getBalanceQueryHandler.handle(query);
            
            BalanceResponse response = BalanceResponse.builder()
                .accountNumber(maskAccountNumber(request.getAccountNumber()))
                .balance(balance.getAmount())
                .currency(balance.getCurrency())
                .success(true)
                .message("Balance retrieved successfully")
                .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Balance inquiry failed: {}", e.getMessage());
            
            BalanceResponse response = BalanceResponse.builder()
                .accountNumber(maskAccountNumber(request.getAccountNumber()))
                .success(false)
                .message("Failed to retrieve balance: " + e.getMessage())
                .build();
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    
    @PostMapping("/withdraw")
    public ResponseEntity<WithdrawCashResponse> withdrawCash(
        @Valid @RequestBody WithdrawCashRequest request) {
        
        log.info("Withdrawal request for account: {}, amount: {}", 
            maskAccountNumber(request.getAccountNumber()), request.getAmount());
        
        try {
            WithdrawCashCommand command = new WithdrawCashCommand(
                request.getAccountNumber(),
                request.getAmount(),
                request.getSessionId()
            );
            
            Account account = withdrawCashCommandHandler.handle(command);
            


            String transactionId = "txn_" + System.currentTimeMillis();
            
            WithdrawCashResponse response = WithdrawCashResponse.builder()
                .transactionId(transactionId)
                .accountNumber(maskAccountNumber(account.getAccountNumber().getValue()))
                .amount(request.getAmount())
                .newBalance(account.getBalance().getAmount())
                .currency(account.getBalance().getCurrency())
                .success(true)
                .message("Cash withdrawal successful")
                .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Withdrawal failed: {}", e.getMessage());
            
            WithdrawCashResponse response = WithdrawCashResponse.builder()
                .accountNumber(maskAccountNumber(request.getAccountNumber()))
                .amount(request.getAmount())
                .success(false)
                .message("Withdrawal failed: " + e.getMessage())
                .build();
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    
    @PostMapping("/transfer")
    public ResponseEntity<TransferFundsResponse> transferFunds(
        @Valid @RequestBody TransferFundsRequest request) {
        
        log.info("Transfer request from account: {} to account: {}, amount: {}", 
            maskAccountNumber(request.getFromAccountNumber()),
            maskAccountNumber(request.getToAccountNumber()),
            request.getAmount());
        
        try {
            TransferFundsCommand command = new TransferFundsCommand(
                request.getFromAccountNumber(),
                request.getToAccountNumber(),
                request.getAmount(),
                request.getSessionId()
            );
            
            Account fromAccount = transferFundsCommandHandler.handle(command);
            

            String transactionId = "txn_" + System.currentTimeMillis();
            
            TransferFundsResponse response = TransferFundsResponse.builder()
                .transactionId(transactionId)
                .fromAccountNumber(maskAccountNumber(fromAccount.getAccountNumber().getValue()))
                .toAccountNumber(maskAccountNumber(request.getToAccountNumber()))
                .amount(request.getAmount())
                .newBalance(fromAccount.getBalance().getAmount())
                .currency(fromAccount.getBalance().getCurrency())
                .success(true)
                .message("Funds transfer successful")
                .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Transfer failed: {}", e.getMessage());
            
            TransferFundsResponse response = TransferFundsResponse.builder()
                .fromAccountNumber(maskAccountNumber(request.getFromAccountNumber()))
                .toAccountNumber(maskAccountNumber(request.getToAccountNumber()))
                .amount(request.getAmount())
                .success(false)
                .message("Transfer failed: " + e.getMessage())
                .build();
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    
    @PostMapping("/transactions/history")
    public ResponseEntity<Map<String, Object>> getTransactionHistory(
        @Valid @RequestBody BalanceInquiryRequest request,
        @RequestParam(defaultValue = "10") int limit) {
        
        log.info("Transaction history request for account: {}, limit: {}", 
            maskAccountNumber(request.getAccountNumber()), limit);
        
        try {
            GetTransactionHistoryQuery query = new GetTransactionHistoryQuery(
                request.getAccountNumber(),
                request.getSessionId(),
                limit
            );
            
            List<Transaction> transactions = getTransactionHistoryQueryHandler.handle(query);
            
            List<Map<String, Object>> transactionList = transactions.stream()
                .map(txn -> {
                    Map<String, Object> txnMap = new HashMap<>();
                    txnMap.put("transactionId", txn.getTransactionId());
                    txnMap.put("type", txn.getType());
                    txnMap.put("amount", txn.getAmount().getAmount());
                    txnMap.put("currency", txn.getAmount().getCurrency());
                    txnMap.put("status", txn.getStatus());
                    txnMap.put("timestamp", txn.getTimestamp());
                    if (txn.getToAccountNumber() != null) {
                        txnMap.put("toAccountNumber", txn.getToAccountNumber().getMasked());
                    }
                    return txnMap;
                })
                .collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountNumber", maskAccountNumber(request.getAccountNumber()));
            response.put("transactions", transactionList);
            response.put("count", transactionList.size());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Transaction history failed: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountNumber", maskAccountNumber(request.getAccountNumber()));
            response.put("transactions", List.of());
            response.put("success", false);
            response.put("message", "Failed to retrieve transaction history: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    private String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= 4) {
            return "****";
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
}

