package com.spendwise.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.spendwise.dto.CategoryBudgetCreationRequest;
import com.spendwise.dto.CategoryBudgetCreationResponse;
import com.spendwise.dto.CategoryBudgetUpdateRequest;
import com.spendwise.exception.customException.CategoryBudgetNotFoundException;
import com.spendwise.exception.customException.AccountNotFoundException;
import com.spendwise.exception.customException.CategoryNotFoundException;
import com.spendwise.exception.customException.UserNotFoundException;
import com.spendwise.model.CategoryBudget;
import com.spendwise.model.User;
import com.spendwise.repository.AccountRepository;
import com.spendwise.repository.CategoryBudgetRepository;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryBudgetService {
    private final CategoryBudgetRepository categoryBudgetRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    public CategoryBudgetCreationResponse create(CategoryBudgetCreationRequest request, String email) {
        var user=userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException());
        var account = accountRepository
        .findByAccountIdAndUser(request.accountId(),user)
        .orElseThrow(()->new AccountNotFoundException());
        var category= categoryRepository.findById(request.categoryId()).orElseThrow(()->new CategoryNotFoundException());
        var newCategoryBudget = CategoryBudget.builder()
                .account(account)
                .category(category)
                .maxAllotedBudget(request.maxAllotedBudget())
                .name(request.name())
                .build();
        var savedCategoryBudget=categoryBudgetRepository.save(newCategoryBudget);
        return toResponse(savedCategoryBudget);
    }

    public List<CategoryBudgetCreationResponse> getAll(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var accounts = accountRepository.findByUser(user);
        return categoryBudgetRepository.findByAccountIn(accounts).stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryBudgetCreationResponse getById(String email, Long categoryBudgetId) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var budget = categoryBudgetRepository.findById(categoryBudgetId)
                .orElseThrow(CategoryBudgetNotFoundException::new);
        ensureOwnedByUser(budget, user);
        return toResponse(budget);
    }

    public CategoryBudgetCreationResponse update(
            String email,
            Long categoryBudgetId,
            CategoryBudgetUpdateRequest request) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var budget = categoryBudgetRepository.findById(categoryBudgetId)
                .orElseThrow(CategoryBudgetNotFoundException::new);
        ensureOwnedByUser(budget, user);

        if (request.accountId() != null) {
            var account = accountRepository
                    .findByAccountIdAndUser(request.accountId(), user)
                    .orElseThrow(AccountNotFoundException::new);
            budget.setAccount(account);
        }
        if (request.categoryId() != null) {
            var category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(CategoryNotFoundException::new);
            budget.setCategory(category);
        }
        if (request.name() != null) {
            budget.setName(request.name());
        }
        if (request.maxAllotedBudget() != null) {
            budget.setMaxAllotedBudget(request.maxAllotedBudget());
        }

        return toResponse(categoryBudgetRepository.save(budget));
    }

    public void delete(String email, Long categoryBudgetId) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var budget = categoryBudgetRepository.findById(categoryBudgetId)
                .orElseThrow(CategoryBudgetNotFoundException::new);
        ensureOwnedByUser(budget, user);
        categoryBudgetRepository.delete(budget);
    }

    private void ensureOwnedByUser(CategoryBudget budget, User user) {
        accountRepository.findByAccountIdAndUser(
                budget.getAccount().getAccountId(), user)
                .orElseThrow(AccountNotFoundException::new);
    }

    private CategoryBudgetCreationResponse toResponse(CategoryBudget budget) {
        return CategoryBudgetCreationResponse.builder()
                .categoryBudgetId(budget.getCategoryBudgetId())
                .maxAllotedBudget(budget.getMaxAllotedBudget())
                .name(budget.getName())
                .build();
    }

}
