package com.kata.bank.domain;

import java.time.Instant;

public interface TimeProvider {
    Instant now();
}
