package com.spendwise.dto;

public record SubCategoryCreationRequest(
        String subCategoryName,
        Long categoryId) {
}
