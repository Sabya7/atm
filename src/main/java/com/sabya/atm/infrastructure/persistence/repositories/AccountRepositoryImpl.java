package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.domain.account.Account;
import com.sabya.atm.domain.account.AccountNumber;
import com.sabya.atm.domain.account.AccountRepository;
import com.sabya.atm.domain.common.DomainEvent;
import com.sabya.atm.infrastructure.persistence.entities.AccountEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.DomainEventEntity;
import com.sabya.atm.infrastructure.persistence.eventstore.EventStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountJpaRepository jpaRepository;
    private final EventStoreService eventStoreService;

    @Override
    public void save(Account account) {
        for (DomainEvent event : account.getDomainEvents()) {
            eventStoreService.saveEvent(event, "Account");
        }

        AccountEntity entity = toEntity(account);
        jpaRepository.save(entity);

        account.clearDomainEvents();
    }

    @Override
    public Optional<Account> findById(String accountId) {
        var events = eventStoreService.getEventsByAggregateId(accountId);

        if (events.isEmpty()) {
            return Optional.empty();
        }

        Account account = Account.reconstruct(accountId,
                events.stream()
                        .map(this::toDomainEvent)
                        .toList()
        );

        return Optional.of(account);
    }

    @Override
    public Optional<Account> findByAccountNumber(AccountNumber accountNumber) {
        Optional<AccountEntity> entityOpt = jpaRepository.findByAccountNumber(accountNumber.getValue());

        if (entityOpt.isEmpty()) {
            return Optional.empty();
        }

        return findById(entityOpt.get().getAccountId());
    }

    @Override
    public boolean existsByAccountNumber(AccountNumber accountNumber) {
        return jpaRepository.existsByAccountNumber(accountNumber.getValue());
    }

    @Override
    public void delete(String accountId) {
        jpaRepository.deleteById(accountId);
    }


    private AccountEntity toEntity(Account account) {
        return AccountEntity.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber().getValue())
                .accountType(account.getAccountType())
                .balance(account.getBalance().getAmount())
                .currency(account.getBalance().getCurrency())
                .version(account.getVersion())
                .build();
    }

    private DomainEvent toDomainEvent(DomainEventEntity entity) {
        throw new UnsupportedOperationException("Event deserialization not yet implemented");
    }
}