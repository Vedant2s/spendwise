package com.spendwise.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spendwise.dto.TransactionCreationRequest;
import com.spendwise.dto.TransactionDetailsResponse;
import com.spendwise.dto.TransactionUpdateRequest;
import com.spendwise.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionDetailsResponse> createTransaction(
            @RequestBody TransactionCreationRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(
                        request,
                        authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<TransactionDetailsResponse>> getAllTransactions(
            Authentication authentication) {
        return ResponseEntity.ok(
                transactionService.getAll(authentication.getName()));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionDetailsResponse> getTransaction(
            @PathVariable Long transactionId,
            Authentication authentication) {
        return ResponseEntity.ok(transactionService.getById(
                authentication.getName(),
                transactionId));
    }

    @PatchMapping("/{transactionId}")
    public ResponseEntity<TransactionDetailsResponse> updateTransaction(
            @PathVariable Long transactionId,
            @RequestBody TransactionUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(transactionService.update(
                authentication.getName(),
                transactionId,
                request));
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable Long transactionId,
            Authentication authentication) {
        transactionService.delete(authentication.getName(), transactionId);
        return ResponseEntity.noContent().build();
    }
}
