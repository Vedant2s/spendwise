package com.spendwise.dto;

public record CategoryCreationRequest(
        String categoryName,
        String description) {
}
