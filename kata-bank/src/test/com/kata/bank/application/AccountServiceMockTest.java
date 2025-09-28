package com.kata.bank.application;

import com.kata.bank.domain.*;
import com.kata.bank.ports.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceMockTest {

    @Mock
    AccountRepository repo;

    @Mock
    TimeProvider time;

    @InjectMocks
    AccountService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void openCurrentAccount_savesNewAccount() {
        // Arrange
        AccountId fakeId = new AccountId("id-123");
        when(repo.nextId()).thenReturn(fakeId);
        AccountId result = service.openCurrentAccount(Money.of(100));
        assertEquals("id-123", result.value());
        verify(repo).save(any(CurrentAccount.class));
    }

    @Test
    void deposit_addsMoneyAndSaves() {
        AccountId id = new AccountId("acc-1");
        CurrentAccount acc = new CurrentAccount(id, Money.ZERO);
        when(repo.findById(id)).thenReturn(Optional.of(acc));
        when(time.now()).thenReturn(Instant.parse("2025-01-01T12:00:00Z"));
        service.deposit(id, Money.of(50));
        assertEquals("50.00", acc.balance().toString());
        verify(repo).save(acc);
    }

    @Test
    void withdraw_fails_when_insufficientFunds() {
        AccountId id = new AccountId("acc-2");
        CurrentAccount acc = new CurrentAccount(id, Money.ZERO);
        acc.deposit(Money.of(10), Instant.now());
        when(repo.findById(id)).thenReturn(Optional.of(acc));
        when(time.now()).thenReturn(Instant.parse("2025-01-01T12:00:00Z"));

        assertThrows(IllegalStateException.class, () -> service.withdraw(id, Money.of(20)));

        verify(repo, never()).save(acc);
    }
}

