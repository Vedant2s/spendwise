package com.spendwise.dto;

public record SubCategoryUpdateRequest(
        String subCategoryName,
        Long categoryId) {
}
