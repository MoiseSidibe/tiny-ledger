package com.tinyledger.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(@NotNull @Positive BigDecimal amount, @NotNull TransactionType type,
                          @NotNull LocalDateTime date) {
}
