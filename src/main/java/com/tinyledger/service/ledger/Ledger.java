package com.tinyledger.service.ledger;

import com.tinyledger.model.Transaction;

import java.math.BigDecimal;
import java.util.Deque;
import java.util.UUID;

public interface Ledger {
    void addTransaction(UUID customerId, Transaction transaction);

    Deque<Transaction> getTransactions(UUID customerId);

    BigDecimal getBalance(UUID customerId);
}
