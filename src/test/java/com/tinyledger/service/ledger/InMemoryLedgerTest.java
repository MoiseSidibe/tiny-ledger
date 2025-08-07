package com.tinyledger.service.ledger;

import com.tinyledger.exception.LedgerException;
import com.tinyledger.model.Transaction;
import com.tinyledger.model.TransactionType;
import com.tinyledger.service.ComputeBalanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Deque;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryLedgerTest {

    private InMemoryLedger underTest;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        underTest = new InMemoryLedger(new ComputeBalanceService());
        customerId = UUID.randomUUID();
    }

    @Test
    void shouldAddDepositTransactionAndUpdateBalance() {
        Transaction deposit = new Transaction(
                new BigDecimal("100.00"),
                TransactionType.DEPOSIT,
                LocalDateTime.now());

        underTest.addTransaction(customerId, deposit);

        BigDecimal balance = underTest.getBalance(customerId);
        assertEquals(new BigDecimal("100.00"), balance);

        Deque<Transaction> transactions = underTest.getTransactions(customerId);
        assertEquals(1, transactions.size());
        assertEquals(deposit, transactions.getFirst());
    }

    @Test
    void shouldAddWithdrawalTransactionAndUpdateBalance() {
        // First deposit
        underTest.addTransaction(customerId, new Transaction(
                new BigDecimal("150.00"),
                TransactionType.DEPOSIT,
                LocalDateTime.now()));

        // Then withdraw
        Transaction withdrawal = new Transaction(
                new BigDecimal("50.00"),
                TransactionType.WITHDRAW,
                LocalDateTime.now());

        underTest.addTransaction(customerId, withdrawal);

        BigDecimal balance = underTest.getBalance(customerId);
        assertEquals(new BigDecimal("100.00"), balance);

        Deque<Transaction> transactions = underTest.getTransactions(customerId);
        assertEquals(2, transactions.size());
        assertEquals(withdrawal, transactions.getFirst());
    }

    @Test
    void shouldReturnZeroBalanceForUnknownCustomer() {
        UUID unknownCustomer = UUID.randomUUID();
        assertEquals(BigDecimal.ZERO, underTest.getBalance(unknownCustomer));
    }

    @Test
    void shouldReturnEmptyTransactionHistoryForUnknownCustomer() {
        UUID unknownCustomer = UUID.randomUUID();
        assertTrue(underTest.getTransactions(unknownCustomer).isEmpty());
    }

    @Test
    void shouldThrowExceptionForOverdraft() {
        Transaction withdrawal = new Transaction(
                new BigDecimal("20.00"),
                TransactionType.WITHDRAW,
                LocalDateTime.now());

        LedgerException ex = assertThrows(LedgerException.class, ()
                -> underTest.addTransaction(customerId, withdrawal));

        assertTrue(ex.getMessage().contains("Insufficient balance"));
    }
}