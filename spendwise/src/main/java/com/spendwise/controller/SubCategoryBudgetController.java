package com.spendwise.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spendwise.dto.SubCategoryBudgetCreationRequest;
import com.spendwise.dto.SubCategoryBudgetUpdateRequest;
import com.spendwise.exception.customException.SubCategoryBudgetNotFoundException;
import com.spendwise.exception.customException.SubCategoryNotFoundException;
import com.spendwise.model.SubCategory;
import com.spendwise.model.SubCategoryBudget;
import com.spendwise.repository.SubCategoryBudgetRepository;
import com.spendwise.repository.SubCategoryRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/sub-category-budgets")
@RequiredArgsConstructor
public class SubCategoryBudgetController {
    private final SubCategoryBudgetRepository subCategoryBudgetRepository;
    private final SubCategoryRepository subCategoryRepository;

    @GetMapping
    public ResponseEntity<List<SubCategoryBudget>> getAllSubCategoryBudgets() {
        return ResponseEntity.ok(subCategoryBudgetRepository.findAll());
    }

    @GetMapping("/{subCategoryBudgetId}")
    public ResponseEntity<SubCategoryBudget> getSubCategoryBudget(
            @PathVariable Long subCategoryBudgetId) {
        SubCategoryBudget budget = subCategoryBudgetRepository.findById(subCategoryBudgetId)
                .orElseThrow(SubCategoryBudgetNotFoundException::new);
        return ResponseEntity.ok(budget);
    }

    @PostMapping
    public ResponseEntity<SubCategoryBudget> createSubCategoryBudget(
            @RequestBody SubCategoryBudgetCreationRequest request) {
        SubCategory subCategory = subCategoryRepository.findById(request.subCategoryId())
                .orElseThrow(SubCategoryNotFoundException::new);

        SubCategoryBudget budget = SubCategoryBudget.builder()
                .maxAllotedBudget(request.maxAllotedBudget())
                .subCategory(subCategory)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subCategoryBudgetRepository.save(budget));
    }

    @PatchMapping("/{subCategoryBudgetId}")
    public ResponseEntity<SubCategoryBudget> updateSubCategoryBudget(
            @PathVariable Long subCategoryBudgetId,
            @RequestBody SubCategoryBudgetUpdateRequest request) {
        SubCategoryBudget budget = subCategoryBudgetRepository.findById(subCategoryBudgetId)
                .orElseThrow(SubCategoryBudgetNotFoundException::new);

        if (request.maxAllotedBudget() != null) {
            budget.setMaxAllotedBudget(request.maxAllotedBudget());
        }

        if (request.subCategoryId() != null) {
            SubCategory subCategory = subCategoryRepository.findById(request.subCategoryId())
                    .orElseThrow(SubCategoryNotFoundException::new);
            budget.setSubCategory(subCategory);
        }

        return ResponseEntity.ok(subCategoryBudgetRepository.save(budget));
    }

    @DeleteMapping("/{subCategoryBudgetId}")
    public ResponseEntity<Void> deleteSubCategoryBudget(
            @PathVariable Long subCategoryBudgetId) {
        SubCategoryBudget budget = subCategoryBudgetRepository.findById(subCategoryBudgetId)
                .orElseThrow(SubCategoryBudgetNotFoundException::new);
        subCategoryBudgetRepository.delete(budget);
        return ResponseEntity.noContent().build();
    }
}
