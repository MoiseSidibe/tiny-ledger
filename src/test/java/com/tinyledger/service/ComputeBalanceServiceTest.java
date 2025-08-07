package com.tinyledger.service;

import com.tinyledger.model.Transaction;
import com.tinyledger.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComputeBalanceServiceTest {

    private ComputeBalanceService underTest;

    @BeforeEach
    void setUp() {
        underTest = new ComputeBalanceService();
    }

    @ParameterizedTest(name = "Deposit: current={0}, amount={1} → expected={2}")
    @CsvSource({
            "100.00, 50.00, 150.00",
            "0.00, 10.00, 10.00",
            "200.50, 49.50, 250.00"
    })
    void shouldComputeBalanceForDepositCorrectly(String currentBalanceStr, String depositAmountStr, String expectedBalanceStr) {
        BigDecimal currentBalance = new BigDecimal(currentBalanceStr);
        BigDecimal depositAmount = new BigDecimal(depositAmountStr);
        BigDecimal expectedBalance = new BigDecimal(expectedBalanceStr);

        Transaction depositTransaction = new Transaction(depositAmount, TransactionType.DEPOSIT, LocalDateTime.now());

        BigDecimal result = underTest.computeBalance(currentBalance, depositTransaction);

        assertEquals(expectedBalance, result);
    }

    @ParameterizedTest(name = "Withdraw: current={0}, amount={1} → expected={2}")
    @CsvSource({
            "100.00, 40.00, 60.00",
            "500.00, 500.00, 0.00",
            "0.00, 100.00, -100.00"
    })
    void shouldComputeBalanceForWithdrawalCorrectly(String currentBalanceStr, String withdrawalAmountStr, String expectedBalanceStr) {
        BigDecimal currentBalance = new BigDecimal(currentBalanceStr);
        BigDecimal withdrawalAmount = new BigDecimal(withdrawalAmountStr);
        BigDecimal expectedBalance = new BigDecimal(expectedBalanceStr);

        Transaction withdrawalTransaction = new Transaction(withdrawalAmount, TransactionType.WITHDRAW, LocalDateTime.now());

        BigDecimal result = underTest.computeBalance(currentBalance, withdrawalTransaction);

        assertEquals(expectedBalance, result);
    }
}