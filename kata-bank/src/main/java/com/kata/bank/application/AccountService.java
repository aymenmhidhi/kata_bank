// application/AccountService.java
package com.kata.bank.application;

import com.kata.bank.domain.*;
import com.kata.bank.ports.AccountRepository;

import java.time.Instant;

public class AccountService {
    private final AccountRepository repo;
    private final TimeProvider time;

    public AccountService(AccountRepository repo, TimeProvider time) {
        this.repo = repo;
        this.time = time;
    }

    public AccountId openCurrentAccount(Money overdraftLimit) {
        AccountId id = repo.nextId();
        repo.save(new CurrentAccount(id, overdraftLimit));
        return id;
    }

    public AccountId openSavingsAccount(Money depositCap) {
        AccountId id = repo.nextId();
        repo.save(new SavingsAccount(id, depositCap));
        return id;
    }

    public void deposit(AccountId id, Money amount) {
        Account acc = load(id);
        acc.deposit(amount, now());
        repo.save(acc);
    }

    public void withdraw(AccountId id, Money amount) {
        Account acc = load(id);
        acc.withdraw(amount, now());
        repo.save(acc);
    }

    public Statement monthlyStatement(AccountId id) {
        Account acc = load(id);
        return Statement.monthlySliding(acc, now());
    }

    private Account load(AccountId id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found: " + id.value()));
    }

    private Instant now() { return time.now(); }
}

