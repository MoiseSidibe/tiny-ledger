package com.tinyledger.service;


import com.tinyledger.model.Transaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ComputeBalanceService {

    public BigDecimal computeBalance(@NotNull BigDecimal currentBalance, @Valid Transaction transaction) {
        return switch (transaction.type()) {
            case DEPOSIT -> computeBalanceForDeposit(currentBalance, transaction.amount());
            case WITHDRAW -> computeBalanceForWithdrawal(currentBalance, transaction.amount());
        };
    }

    private BigDecimal computeBalanceForDeposit(BigDecimal currentBalance, BigDecimal transactionAmount) {
        return currentBalance.add(transactionAmount);
    }

    private BigDecimal computeBalanceForWithdrawal(BigDecimal currentBalance, BigDecimal transactionAmount) {
        return currentBalance.subtract(transactionAmount);
    }
}
