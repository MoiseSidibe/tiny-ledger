package com.tinyledger.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tinyledger.model.*;
import com.tinyledger.service.LedgerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LedgerController.class)
class LedgerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LedgerService ledgerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldAddTransactionAndReturn200() throws Exception {
        UUID customerId = UUID.randomUUID();
        TransactionRequest request = new TransactionRequest(customerId, new BigDecimal("100.0"), TransactionType.DEPOSIT);

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(ledgerService, times(1)).addTransaction(request);
    }

    @Test
    void shouldFailToAddInvalidTransactionRequestAndReturn400() throws Exception {
        UUID customerId = UUID.randomUUID();
        //Transaction amount must be greater than 0
        TransactionRequest invalidRequest = new TransactionRequest(customerId, BigDecimal.ZERO, TransactionType.DEPOSIT);

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(ledgerService, never()).addTransaction(any());
    }

    @Test
    void shouldReturnTransactionHistory() throws Exception {
        UUID customerId = UUID.randomUUID();
        Deque<Transaction> transactions = new ArrayDeque<>();
        transactions.add(new Transaction(new BigDecimal("100.0"), TransactionType.DEPOSIT, LocalDateTime.now()));

        when(ledgerService.getTransactions(customerId)).thenReturn(transactions);

        mockMvc.perform(get("/api/ledger/{customerId}/transactions", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value("100.0"))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));

        verify(ledgerService, times(1)).getTransactions(customerId);
    }

    @Test
    void shouldReturnBalance() throws Exception {
        UUID customerId = UUID.randomUUID();
        Balance balance = new Balance(new BigDecimal("250.0"));

        when(ledgerService.getBalance(customerId)).thenReturn(balance);

        mockMvc.perform(get("/api/ledger/{customerId}/balance", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value("250.0"));

        verify(ledgerService, times(1)).getBalance(customerId);
    }
}