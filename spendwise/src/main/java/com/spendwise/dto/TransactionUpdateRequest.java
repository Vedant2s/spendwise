package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.spendwise.model.TransactionType;

public record TransactionUpdateRequest(
        TransactionType transactionType,
        LocalDate timestamp,
        BigDecimal amount,
        Long accountId,
        Long currencyId,
        Long categoryId,
        Long subCategoryId) {

    public TransactionUpdateRequest(
            TransactionType transactionType,
            LocalDate timestamp,
            BigDecimal amount,
            Long accountId,
            Long categoryId,
            Long subCategoryId) {
        this(transactionType, timestamp, amount, accountId, null, categoryId, subCategoryId);
    }
}
