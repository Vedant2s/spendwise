package com.spendwise.dto;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        String name,
        Type type,
        String accountNumber,
        BigDecimal initialBalance,
        Long currencyId) {
}
