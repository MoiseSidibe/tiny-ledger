package com.tinyledger.component.model;

import com.tinyledger.model.TransactionType;

import java.math.BigDecimal;

public record TransactionRow(int index, TransactionType type, BigDecimal amount) {
}
