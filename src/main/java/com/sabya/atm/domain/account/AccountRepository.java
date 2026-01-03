package com.sabya.atm.domain.account;

import java.util.Optional;

public interface AccountRepository {

    void save(Account account);

    Optional<Account> findById(String accountId);

    Optional<Account> findByAccountNumber(AccountNumber accountNumber);

    boolean existsByAccountNumber(AccountNumber accountNumber);

    void delete(String accountId);
}
