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

import com.spendwise.dto.SubCategoryCreationRequest;
import com.spendwise.dto.SubCategoryUpdateRequest;
import com.spendwise.exception.customException.CategoryNotFoundException;
import com.spendwise.exception.customException.SubCategoryNotFoundException;
import com.spendwise.model.Category;
import com.spendwise.model.SubCategory;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.SubCategoryRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/subcategories")
@RequiredArgsConstructor
public class SubCategoryController {
    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<List<SubCategory>> getAllSubCategories() {
        return ResponseEntity.ok(subCategoryRepository.findAll());
    }

    @GetMapping("/{subCategoryId}")
    public ResponseEntity<SubCategory> getSubCategory(
            @PathVariable Long subCategoryId) {
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(SubCategoryNotFoundException::new);
        return ResponseEntity.ok(subCategory);
    }

    @PostMapping
    public ResponseEntity<SubCategory> createSubCategory(
            @RequestBody SubCategoryCreationRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(CategoryNotFoundException::new);

        SubCategory subCategory = SubCategory.builder()
                .subCategoryName(request.subCategoryName())
                .category(category)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subCategoryRepository.save(subCategory));
    }

    @PatchMapping("/{subCategoryId}")
    public ResponseEntity<SubCategory> updateSubCategory(
            @PathVariable Long subCategoryId,
            @RequestBody SubCategoryUpdateRequest request) {
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(SubCategoryNotFoundException::new);

        if (request.subCategoryName() != null) {
            subCategory.setSubCategoryName(request.subCategoryName());
        }
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(CategoryNotFoundException::new);
            subCategory.setCategory(category);
        }

        return ResponseEntity.ok(subCategoryRepository.save(subCategory));
    }

    @DeleteMapping("/{subCategoryId}")
    public ResponseEntity<Void> deleteSubCategory(
            @PathVariable Long subCategoryId) {
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(SubCategoryNotFoundException::new);
        subCategoryRepository.delete(subCategory);
        return ResponseEntity.noContent().build();
    }
}
