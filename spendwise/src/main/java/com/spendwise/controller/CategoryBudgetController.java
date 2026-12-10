package com.spendwise.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spendwise.dto.CategoryBudgetCreationRequest;
import com.spendwise.dto.CategoryBudgetCreationResponse;
import com.spendwise.dto.CategoryBudgetUpdateRequest;
import com.spendwise.service.CategoryBudgetService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;


@RestController
@RequestMapping ("/budget")
@RequiredArgsConstructor
public class CategoryBudgetController {
    private final CategoryBudgetService categoryBudgetService;
    @PostMapping
    public ResponseEntity<CategoryBudgetCreationResponse> createBudget(@RequestBody CategoryBudgetCreationRequest request,Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryBudgetService.create(request,authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<CategoryBudgetCreationResponse>> getAllBudgets(
            Authentication authentication) {
        return ResponseEntity.ok(
                categoryBudgetService.getAll(authentication.getName()));
    }

    @GetMapping("/{categoryBudgetId}")
    public ResponseEntity<CategoryBudgetCreationResponse> getBudget(
            @PathVariable Long categoryBudgetId,
            Authentication authentication) {
        return ResponseEntity.ok(
                categoryBudgetService.getById(authentication.getName(), categoryBudgetId));
    }

    @PatchMapping("/{categoryBudgetId}")
    public ResponseEntity<CategoryBudgetCreationResponse> updateBudget(
            @PathVariable Long categoryBudgetId,
            @RequestBody CategoryBudgetUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                categoryBudgetService.update(
                        authentication.getName(), categoryBudgetId, request));
    }

    @DeleteMapping("/{categoryBudgetId}")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Long categoryBudgetId,
            Authentication authentication) {
        categoryBudgetService.delete(authentication.getName(), categoryBudgetId);
        return ResponseEntity.noContent().build();
    }

}
