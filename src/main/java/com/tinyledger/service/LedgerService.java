package com.tinyledger.service;

import com.tinyledger.model.*;
import com.tinyledger.service.ledger.Ledger;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Deque;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final Ledger ledger;

    public void addTransaction(@Valid TransactionRequest transactionRequest) {
        Transaction transaction = new Transaction(transactionRequest.amount(), transactionRequest.type(), LocalDateTime.now());
        ledger.addTransaction(transactionRequest.customerId(), transaction);
        // TODO: Handle transactions involving multiple customers, such as transfers.
        //  This would require creating separate transaction records for both the sender and the receiver.
    }

    public Deque<Transaction> getTransactions(UUID customerId) {
        return ledger.getTransactions(customerId);
    }

    public Balance getBalance(UUID customerId) {
        return new Balance(ledger.getBalance(customerId));
    }
}
