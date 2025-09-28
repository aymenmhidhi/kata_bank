package com.kata.bank.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {
    protected final AccountId id;
    protected Money balance = Money.ZERO;
    protected final List<Transaction> history = new ArrayList<>();
    protected long seqCounter = 0L; // séquence pour ordre déterministe

    protected Account(AccountId id) { this.id = id; }

    public AccountId id() { return id; }
    public Money balance() { return balance; }
    public List<Transaction> history() { return Collections.unmodifiableList(history); }

    public abstract AccountType type();

    public void deposit(Money amount, Instant now) {
        requirePositive(amount);
        balance = balance.add(amount);
        history.add(new Transaction(now, TransactionType.DEPOSIT, amount, balance, ++seqCounter));
    }

    public abstract void withdraw(Money amount, Instant now);

    protected static void requirePositive(Money amount) {
        if (amount.asBigDecimal().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
