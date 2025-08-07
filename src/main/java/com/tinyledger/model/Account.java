package com.tinyledger.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Deque;

@Data
@Builder
public class Account {
    private BigDecimal balance;
    private Deque<Transaction> transactions;
}
