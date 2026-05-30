package com.budget.application.models;

import com.budget.application.Exceptions.InvalidTransactionTypeException;

public enum TransactionType {
    EARNING, SPENDING;

    public static TransactionType fromString(String typeStr) {
        if (typeStr == null) {
            throw new InvalidTransactionTypeException("Transaction type cannot be null");
        }
        try {
            return TransactionType.valueOf(typeStr.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new InvalidTransactionTypeException("Invalid transaction type: '" + typeStr + "'. Must be EARNING or SPENDING.");
        }
    }
}