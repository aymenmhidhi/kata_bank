
package com.kata.bank.ports;

import com.kata.bank.domain.Account;
import com.kata.bank.domain.AccountId;

import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findById(AccountId id);
    void save(Account account);
    AccountId nextId();
}

