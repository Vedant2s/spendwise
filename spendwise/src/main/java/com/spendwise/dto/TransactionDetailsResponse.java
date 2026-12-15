package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.spendwise.model.TransactionType;

import lombok.Builder;

@Builder
public record TransactionDetailsResponse(
        Long transactionId,
        TransactionType transactionType,
        LocalDate timestamp,
        BigDecimal amount,
        Long accountId,
        Long currencyId,
        String currencyCode,
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory) {
}
