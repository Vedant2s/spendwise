package com.spendwise.dto;

import java.math.BigDecimal;

public record SubCategoryBudgetUpdateRequest(
        Long subCategoryId,
        BigDecimal maxAllotedBudget) {
}
