package com.spendwise.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spendwise.dto.GoalCreationRequest;
import com.spendwise.dto.GoalCreationResponse;
import com.spendwise.dto.GoalUpdateRequest;
import com.spendwise.service.GoalService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping ("/goals")
@RequiredArgsConstructor
public class GoalController {
    private final GoalService goalService;
    @PostMapping
    public ResponseEntity<GoalCreationResponse> createGoal(@RequestBody GoalCreationRequest request,Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.create(request,authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<GoalCreationResponse>> getAllGoals(Authentication authentication) {
        return ResponseEntity.ok(goalService.getAll(authentication.getName()));
    }

    @GetMapping("/{goalId}")
    public ResponseEntity<GoalCreationResponse> getGoal(
            @PathVariable Long goalId,
            Authentication authentication) {
        return ResponseEntity.ok(goalService.getById(authentication.getName(), goalId));
    }

    @PatchMapping("/{goalId}")
    public ResponseEntity<GoalCreationResponse> updateGoal(
            @PathVariable Long goalId,
            @RequestBody GoalUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                goalService.update(authentication.getName(), goalId, request));
    }

    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteGoal(
            @PathVariable Long goalId,
            Authentication authentication) {
        goalService.delete(authentication.getName(), goalId);
        return ResponseEntity.noContent().build();
    }

}
