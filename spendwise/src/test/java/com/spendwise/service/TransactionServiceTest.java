package com.spendwise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.spendwise.dto.TransactionCreationRequest;
import com.spendwise.dto.TransactionDetailsResponse;
import com.spendwise.model.Account;
import com.spendwise.model.Category;
import com.spendwise.model.Currency;
import com.spendwise.model.SubCategory;
import com.spendwise.model.Transaction;
import com.spendwise.model.TransactionType;
import com.spendwise.model.User;
import com.spendwise.repository.AccountRepository;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.CurrencyRepository;
import com.spendwise.repository.SubCategoryRepository;
import com.spendwise.repository.TransactionRepository;
import com.spendwise.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SubCategoryRepository subCategoryRepository;
    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void create_shouldCreateTransactionForAuthenticatedUser() {
        String email = "vedant@gmail.com";
        User user = User.builder().userID(1L).email(email).build();
        Currency currency = Currency.builder()
                .currencyId(1L)
                .currencyCode("USD")
                .build();
        Account account = Account.builder()
                .accountId(2L)
                .currency(currency)
                .currentBalance(new BigDecimal("100.00"))
                .build();
        Category category = Category.builder()
                .categoryId(3L)
                .categoryName("Food")
                .build();
        SubCategory subCategory = SubCategory.builder()
                .subCategoryID(4L)
                .subCategoryName("Restaurant")
                .category(category)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(java.util.Optional.of(user));
        when(accountRepository.findByAccountIdAndUser(2L, user))
                .thenReturn(java.util.Optional.of(account));
        when(categoryRepository.findById(3L))
                .thenReturn(java.util.Optional.of(category));
        when(subCategoryRepository.findById(4L))
                .thenReturn(java.util.Optional.of(subCategory));
        when(currencyRepository.findById(1L))
                .thenReturn(java.util.Optional.of(currency));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction transaction = invocation.getArgument(0);
                    transaction.setTransactionID(5L);
                    return transaction;
                });

        TransactionCreationRequest request = new TransactionCreationRequest(
                TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 14),
                new BigDecimal("42.50"),
                2L,
                1L,
                3L,
                4L);

        TransactionDetailsResponse response = transactionService.create(request, email);

        assertEquals(5L, response.transactionId());
        assertEquals(TransactionType.EXPENSE, response.transactionType());
        assertEquals(new BigDecimal("42.50"), response.amount());
        assertEquals(1L, response.currencyId());
        assertEquals("USD", response.currencyCode());
        assertEquals("Food", response.category());
        assertEquals("Restaurant", response.subCategory());
        assertEquals(
                0,
                new BigDecimal("57.50").compareTo(account.getCurrentBalance()));
        verify(accountRepository).save(account);
    }

    @Test
    void getAll_shouldUseAccountCurrencyForLegacyTransactions() {
        String email = "vedant@gmail.com";
        User user = User.builder().userID(1L).email(email).build();
        Currency currency = Currency.builder()
                .currencyId(1L)
                .currencyCode("USD")
                .build();
        Account account = Account.builder()
                .accountId(2L)
                .currency(currency)
                .build();
        Transaction transaction = Transaction.builder()
                .transactionID(5L)
                .account(account)
                .currency(null)
                .build();

        when(userRepository.findByEmail(email))
                .thenReturn(java.util.Optional.of(user));
        when(transactionRepository.findByUser(user))
                .thenReturn(java.util.List.of(transaction));

        TransactionDetailsResponse response = transactionService.getAll(email).get(0);

        assertEquals(1L, response.currencyId());
        assertEquals("USD", response.currencyCode());
        assertNull(transaction.getCurrency());
    }
}
