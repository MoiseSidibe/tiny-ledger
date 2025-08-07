package com.tinyledger.service.ledger;

import com.tinyledger.exception.LedgerException;
import com.tinyledger.model.Account;
import com.tinyledger.model.Transaction;
import com.tinyledger.service.ComputeBalanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class InMemoryLedger implements Ledger {

    private static final String INSUFFICIENT_BALANCE_ERROR = "Insufficient balance";
    private static final Map<UUID, Account> ledgerState = new HashMap<>();
    private final ComputeBalanceService computeBalanceService;

    @Override
    public void addTransaction(UUID customerId, @Valid Transaction transaction) {
        Account account = getOrCreateAccount(customerId);
        BigDecimal updatedBalance = computeBalanceService.computeBalance(account.getBalance(), transaction);
        validatePositiveBalance(updatedBalance);
        account.setBalance(updatedBalance);
        account.getTransactions().addFirst(transaction);
    }

    @Override
    public Deque<Transaction> getTransactions(UUID customerId) {
        Account account = ledgerState.get(customerId);
        return account == null ? new ArrayDeque<>() : account.getTransactions();
    }

    @Override
    public BigDecimal getBalance(UUID customerId) {
        Account account = ledgerState.get(customerId);
        return account == null ? BigDecimal.ZERO : account.getBalance();
    }

    private Account getOrCreateAccount(UUID customerId) {
        ledgerState.putIfAbsent(customerId, Account.builder()
                .balance(BigDecimal.ZERO)
                .transactions(new ArrayDeque<>())
                .build());
        return ledgerState.get(customerId);
    }

    private void validatePositiveBalance(BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            log.error(INSUFFICIENT_BALANCE_ERROR);
            throw new LedgerException(INSUFFICIENT_BALANCE_ERROR);
        }
    }
}
