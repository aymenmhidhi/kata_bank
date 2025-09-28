package com.kata.bank.application;

import com.kata.bank.domain.*;
import com.kata.bank.infrastructure.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private static class FixedTime implements TimeProvider {
        private Instant now;
        FixedTime(Instant start) { this.now = start; }
        public void plusDays(long d){ now = now.plusSeconds(d*86400); }
        @Override public Instant now() { return now; }
    }

    InMemoryAccountRepository repo;
    FixedTime time;
    AccountService service;

    @BeforeEach
    void setup() {
        repo = new InMemoryAccountRepository();
        time = new FixedTime(Instant.parse("2025-01-01T12:00:00Z"));
        service = new AccountService(repo, time);
    }

    @Test
    void feature1_deposit_and_withdraw_ok_when_enough_balance() {
        AccountId id = service.openCurrentAccount(Money.ZERO);
        service.deposit(id, Money.of(100));
        service.withdraw(id, Money.of(40));
        Statement st = service.monthlyStatement(id);
        assertEquals("60.00", st.balanceAtEmission().toString());
        assertEquals(2, st.operations().size());
        assertEquals(TransactionType.WITHDRAWAL, st.operations().get(0).type());
        assertEquals(TransactionType.DEPOSIT, st.operations().get(1).type());
    }

    @Test
    void feature1_withdraw_fails_when_insufficient_funds() {
        AccountId id = service.openCurrentAccount(Money.ZERO);
        service.deposit(id, Money.of(30));
        assertThrows(IllegalStateException.class, () -> service.withdraw(id, Money.of(31)));
    }

    @Test
    void feature2_overdraft_allows_negative_balance_within_limit() {
        AccountId id = service.openCurrentAccount(Money.of(200));
        service.deposit(id, Money.of(100));
        service.withdraw(id, Money.of(250));
        assertEquals("-150.00", service.monthlyStatement(id).balanceAtEmission().toString());
        assertThrows(IllegalStateException.class, () -> service.withdraw(id, Money.of(60)));
    }

    @Test
    void feature3_savings_has_deposit_cap_and_no_overdraft() {
        AccountId id = service.openSavingsAccount(Money.of(500));
        service.deposit(id, Money.of(400));
        assertThrows(IllegalStateException.class, () -> service.deposit(id, Money.of(150)));
        assertThrows(IllegalStateException.class, () -> service.withdraw(id, Money.of(450)));
        service.withdraw(id, Money.of(100)); // OK -> 300
        assertEquals("300.00", service.monthlyStatement(id).balanceAtEmission().toString());
    }

    @Test
    void feature4_monthly_statement_is_sliding_and_sorted_desc() {
        AccountId id = service.openCurrentAccount(Money.ZERO);
        service.deposit(id, Money.of(10));
        time.plusDays(10);
        service.deposit(id, Money.of(5));
        time.plusDays(25);
        service.withdraw(id, Money.of(3));

        Statement st = service.monthlyStatement(id);
        assertEquals(2, st.operations().size()); // seules J+10 et J+35
        assertEquals(TransactionType.WITHDRAWAL, st.operations().get(0).type()); // antéchronologique
        assertEquals("12.00", st.balanceAtEmission().toString());
    }
}

