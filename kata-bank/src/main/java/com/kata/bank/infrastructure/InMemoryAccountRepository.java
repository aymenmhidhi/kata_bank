package com.kata.bank.infrastructure;

import com.kata.bank.domain.Account;
import com.kata.bank.domain.AccountId;
import com.kata.bank.ports.AccountRepository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {
    private final Map<String, Account> store = new ConcurrentHashMap<>();

    @Override public Optional<Account> findById(AccountId id) { return Optional.ofNullable(store.get(id.value())); }

    @Override public void save(Account account) { store.put(account.id().value(), account); }

    @Override public AccountId nextId() { return new AccountId(UUID.randomUUID().toString()); }
}

