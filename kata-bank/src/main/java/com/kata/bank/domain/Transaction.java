package com.kata.bank.domain;

import java.time.Instant;
import java.util.Objects;

public record Transaction(
        Instant at,
        TransactionType type,
        Money amount,
        Money balanceAfter,
        long sequence
) {
        public Transaction {
                Objects.requireNonNull(at);
                Objects.requireNonNull(type);
                Objects.requireNonNull(amount);
                Objects.requireNonNull(balanceAfter);
        }
}
