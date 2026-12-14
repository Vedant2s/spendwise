package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.spendwise.model.TransactionType;

public record TransactionCreationRequest(
        TransactionType transactionType,
        LocalDate timestamp,
        BigDecimal amount,
        Long accountId,
        Long categoryId,
        Long subCategoryId) {
}
