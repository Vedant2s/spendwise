package com.spendwise.dto;

import java.math.BigDecimal;


public record CurrencyOptionResponse(
        Long currencyId,
        String currencyCode,
        char symbol,
        BigDecimal exchangeRate) {
}
