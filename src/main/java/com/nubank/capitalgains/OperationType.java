package com.nubank.capitalgains;

public enum OperationType {
    BUY,
    SELL;

    public static OperationType fromString(String value) {
        return OperationType.valueOf(value.toUpperCase());
    }
}
