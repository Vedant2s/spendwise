package com.spendwise.dto;

import java.math.BigDecimal;

public record CategoryBudgetUpdateRequest(
        Long accountId,
        Long categoryId,
        String name,
        BigDecimal maxAllotedBudget) {
}
