package com.tinyledger.model;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record Balance(@PositiveOrZero BigDecimal balance) {
}
