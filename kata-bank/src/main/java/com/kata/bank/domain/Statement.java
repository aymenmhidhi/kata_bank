package com.kata.bank.domain;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;

public record Statement(
        AccountType accountType,
        Money balanceAtEmission,
        List<Transaction> operations
) {
    public static Statement monthlySliding(Account account, Instant now) {
        ZonedDateTime zNow = now.atZone(ZoneOffset.UTC);
        ZonedDateTime zFrom = zNow.minusMonths(1);
        Instant from = zFrom.toInstant();

        List<Transaction> ops = account.history().stream()
                .filter(t -> !t.at().isBefore(from) && !t.at().isAfter(now))
                .sorted(
                        Comparator.comparing(Transaction::at)
                                .thenComparingLong(Transaction::sequence)
                                .reversed() // => date DESC puis sequence DESC
                )
                .toList();

        return new Statement(account.type(), account.balance(), ops);
    }
}
