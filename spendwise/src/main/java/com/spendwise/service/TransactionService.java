package com.spendwise.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.spendwise.dto.TransactionCreationRequest;
import com.spendwise.dto.TransactionDetailsResponse;
import com.spendwise.dto.TransactionUpdateRequest;
import com.spendwise.exception.customException.AccountNotFoundException;
import com.spendwise.exception.customException.CategoryNotFoundException;
import com.spendwise.exception.customException.SubCategoryNotFoundException;
import com.spendwise.exception.customException.TransactionNotFoundException;
import com.spendwise.exception.customException.UserNotFoundException;
import com.spendwise.model.Account;
import com.spendwise.model.Category;
import com.spendwise.model.SubCategory;
import com.spendwise.model.Transaction;
import com.spendwise.model.User;
import com.spendwise.repository.AccountRepository;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.SubCategoryRepository;
import com.spendwise.repository.TransactionRepository;
import com.spendwise.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;

    public TransactionDetailsResponse create(
            TransactionCreationRequest request,
            String email) {
        User user = getUser(email);
        Account account = getAccount(request.accountId(), user);
        Category category = getCategory(request.categoryId());
        SubCategory subCategory = getSubCategory(request.subCategoryId(), category);

        Transaction transaction = Transaction.builder()
                .transactionType(request.transactionType())
                .timeStamp(request.timestamp())
                .amount(request.amount())
                .user(user)
                .account(account)
                .category(category)
                .subCategory(subCategory)
                .build();

        return toResponse(transactionRepository.save(transaction));
    }

    public List<TransactionDetailsResponse> getAll(String email) {
        User user = getUser(email);
        return transactionRepository.findByUser(user).stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionDetailsResponse getById(String email, Long transactionId) {
        User user = getUser(email);
        Transaction transaction = transactionRepository
                .findByTransactionIDAndUser(transactionId, user)
                .orElseThrow(TransactionNotFoundException::new);
        return toResponse(transaction);
    }

    public TransactionDetailsResponse update(
            String email,
            Long transactionId,
            TransactionUpdateRequest request) {
        User user = getUser(email);
        Transaction transaction = transactionRepository
                .findByTransactionIDAndUser(transactionId, user)
                .orElseThrow(TransactionNotFoundException::new);

        if (request.transactionType() != null) {
            transaction.setTransactionType(request.transactionType());
        }
        if (request.timestamp() != null) {
            transaction.setTimeStamp(request.timestamp());
        }
        if (request.amount() != null) {
            transaction.setAmount(request.amount());
        }
        if (request.accountId() != null) {
            transaction.setAccount(getAccount(request.accountId(), user));
        }
        if (request.categoryId() != null) {
            Category category = getCategory(request.categoryId());
            transaction.setCategory(category);
            if (transaction.getSubCategory() != null &&
                    !transaction.getSubCategory().getCategory().getCategoryId()
                            .equals(category.getCategoryId())) {
                transaction.setSubCategory(null);
            }
        }
        if (request.subCategoryId() != null) {
            transaction.setSubCategory(getSubCategory(
                    request.subCategoryId(),
                    transaction.getCategory()));
        }

        return toResponse(transactionRepository.save(transaction));
    }

    public void delete(String email, Long transactionId) {
        User user = getUser(email);
        Transaction transaction = transactionRepository
                .findByTransactionIDAndUser(transactionId, user)
                .orElseThrow(TransactionNotFoundException::new);
        transactionRepository.delete(transaction);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
    }

    private Account getAccount(Long accountId, User user) {
        if (accountId == null) {
            return null;
        }
        return accountRepository.findByAccountIdAndUser(accountId, user)
                .orElseThrow(AccountNotFoundException::new);
    }

    private Category getCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(CategoryNotFoundException::new);
    }

    private SubCategory getSubCategory(Long subCategoryId, Category category) {
        if (subCategoryId == null) {
            return null;
        }
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(SubCategoryNotFoundException::new);
        if (category != null &&
                !subCategory.getCategory().getCategoryId().equals(category.getCategoryId())) {
            throw new SubCategoryNotFoundException();
        }
        return subCategory;
    }

    private TransactionDetailsResponse toResponse(Transaction transaction) {
        Account account = transaction.getAccount();
        Category category = transaction.getCategory();
        SubCategory subCategory = transaction.getSubCategory();

        return TransactionDetailsResponse.builder()
                .transactionId(transaction.getTransactionID())
                .transactionType(transaction.getTransactionType())
                .timestamp(transaction.getTimeStamp())
                .amount(transaction.getAmount())
                .accountId(account == null ? null : account.getAccountId())
                .currencyCode(account == null ? null
                        : account.getCurrency().getCurrencyCode())
                .categoryId(category == null ? null : category.getCategoryId())
                .category(category == null ? null : category.getCategoryName())
                .subCategoryId(subCategory == null ? null
                        : subCategory.getSubCategoryID())
                .subCategory(subCategory == null ? null
                        : subCategory.getSubCategoryName())
                .build();
    }
}
