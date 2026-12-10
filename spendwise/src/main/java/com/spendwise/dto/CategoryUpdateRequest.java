package com.spendwise.dto;

public record CategoryUpdateRequest(
        String categoryName,
        String description) {
}
