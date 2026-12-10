package com.spendwise.dto;

import java.math.BigDecimal;

public record SubCategoryBudgetCreationRequest(
        Long subCategoryId,
        BigDecimal maxAllotedBudget) {
}
