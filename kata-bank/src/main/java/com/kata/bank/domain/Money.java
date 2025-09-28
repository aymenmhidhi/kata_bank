package com.kata.bank.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal value;

    public Money(BigDecimal value) {
        Objects.requireNonNull(value, "value");
        this.value = value.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Money of(double v) { return new Money(BigDecimal.valueOf(v)); }

    public BigDecimal asBigDecimal() { return value; }

    public Money add(Money o) { return new Money(value.add(o.value)); }

    public Money subtract(Money o) { return new Money(value.subtract(o.value)); }

    public Money negate() { return new Money(value.negate()); }

    public boolean isNegative() { return value.signum() < 0; }

    public boolean greaterThan(Money o) { return value.compareTo(o.value) > 0; }

    @Override public int compareTo(Money o) { return value.compareTo(o.value); }

    @Override public String toString() { return value.toPlainString(); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money m)) return false;
        return value.equals(m.value);
    }

    @Override public int hashCode() { return value.hashCode(); }
}
