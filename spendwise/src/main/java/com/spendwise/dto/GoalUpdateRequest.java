package com.spendwise.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GoalUpdateRequest(
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        LocalDate desiredDate) {
}
