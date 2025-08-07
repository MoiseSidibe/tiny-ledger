package com.tinyledger.service;

import com.tinyledger.model.*;
import com.tinyledger.service.ledger.Ledger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class LedgerServiceTest {

    private Ledger ledger;
    private LedgerService underTest;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        ledger = mock(Ledger.class);
        underTest = new LedgerService(ledger);
        customerId = UUID.randomUUID();
    }

    @Test
    void shouldDelegateAddTransactionToLedger() {
        TransactionRequest request = new TransactionRequest(
                customerId,
                new BigDecimal("100.00"),
                TransactionType.DEPOSIT);

        underTest.addTransaction(request);

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(ledger, times(1)).addTransaction(eq(customerId), transactionCaptor.capture());

        Transaction captured = transactionCaptor.getValue();
        assertEquals(request.amount(), captured.amount());
        assertEquals(request.type(), captured.type());
        assertNotNull(captured.date());
    }

    @Test
    void shouldReturnTransactionsFromLedger() {
        Deque<Transaction> expectedTransactions = new ArrayDeque<>();
        expectedTransactions.add(new Transaction(new BigDecimal("10.00"), TransactionType.DEPOSIT, LocalDateTime.now()));

        when(ledger.getTransactions(customerId)).thenReturn(expectedTransactions);

        Deque<Transaction> result = underTest.getTransactions(customerId);

        assertEquals(expectedTransactions, result);
        verify(ledger).getTransactions(customerId);
    }

    @Test
    void shouldReturnBalanceFromLedger() {
        BigDecimal rawBalance = new BigDecimal("250.00");
        when(ledger.getBalance(customerId)).thenReturn(rawBalance);

        Balance result = underTest.getBalance(customerId);

        assertEquals(rawBalance, result.balance());
        verify(ledger).getBalance(customerId);
    }
}