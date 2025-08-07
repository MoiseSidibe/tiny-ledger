package com.tinyledger.model;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionRequest(@NotNull UUID customerId, @Positive BigDecimal amount, @NotNull TransactionType type) {
}
