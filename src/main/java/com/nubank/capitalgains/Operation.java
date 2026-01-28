package com.nubank.capitalgains;

import java.math.BigDecimal;

public record Operation(
        OperationType operationType,
        BigDecimal unitCost,
        int quantity
) {
    public Operation {
        if (operationType == null) {
            throw new IllegalArgumentException("Operation type cannot be null");
        }

        if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("unitCost must be positive");
        }

        if (unitCost.scale() > 2) {
            throw new IllegalArgumentException("unitCost must have at most 2 decimals");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
    }
}