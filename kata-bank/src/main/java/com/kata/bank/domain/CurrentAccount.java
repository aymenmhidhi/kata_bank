package com.kata.bank.domain;

import java.time.Instant;

public final class CurrentAccount extends Account {
    private final Money overdraftLimit; // ZERO si pas d'autorisation

    public CurrentAccount(AccountId id, Money overdraftLimit) {
        super(id);
        this.overdraftLimit = (overdraftLimit == null) ? Money.ZERO : overdraftLimit;
    }

    @Override public AccountType type() { return AccountType.CURRENT; }

    @Override
    public void withdraw(Money amount, Instant now) {
        requirePositive(amount);
        Money newBalance = balance.subtract(amount);
        if (newBalance.compareTo(overdraftLimit.negate()) < 0) {
            throw new IllegalStateException("Insufficient funds with overdraft limit");
        }
        balance = newBalance;
        history.add(new Transaction(now, TransactionType.WITHDRAWAL, amount, balance, ++seqCounter));
    }
}
