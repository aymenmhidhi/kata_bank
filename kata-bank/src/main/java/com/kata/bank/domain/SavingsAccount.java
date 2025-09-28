package com.kata.bank.domain;

import java.time.Instant;

public final class SavingsAccount extends Account {
    private final Money depositCap; // plafond

    public SavingsAccount(AccountId id, Money depositCap) {
        super(id);
        if (depositCap == null || depositCap.isNegative()) {
            throw new IllegalArgumentException("Deposit cap must be >= 0");
        }
        this.depositCap = depositCap;
    }

    @Override public AccountType type() { return AccountType.SAVINGS; }

    @Override
    public void deposit(Money amount, Instant now) {
        requirePositive(amount);
        Money newBalance = balance.add(amount);
        if (newBalance.greaterThan(depositCap)) {
            throw new IllegalStateException("Deposit cap exceeded");
        }
        balance = newBalance;
        history.add(new Transaction(now, TransactionType.DEPOSIT, amount, balance, ++seqCounter));
    }

    @Override
    public void withdraw(Money amount, Instant now) {
        requirePositive(amount);
        if (amount.greaterThan(balance)) {
            throw new IllegalStateException("Insufficient funds on savings account");
        }
        balance = balance.subtract(amount);
        history.add(new Transaction(now, TransactionType.WITHDRAWAL, amount, balance, ++seqCounter));
    }
}
