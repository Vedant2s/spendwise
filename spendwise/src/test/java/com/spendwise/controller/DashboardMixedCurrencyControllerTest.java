package com.spendwise.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.spendwise.model.Account;
import com.spendwise.model.Category;
import com.spendwise.model.Currency;
import com.spendwise.model.Transaction;
import com.spendwise.model.User;
import com.spendwise.repository.AccountRepository;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.CurrencyRepository;
import com.spendwise.repository.SubCategoryRepository;
import com.spendwise.repository.TransactionRepository;
import com.spendwise.repository.UserRepository;
import com.spendwise.service.DashboardService;
import com.spendwise.service.ExchangeRateService;
import com.spendwise.service.TransactionService;

@ExtendWith(MockitoExtension.class)
class DashboardMixedCurrencyControllerTest {

    private static final String EMAIL = "test@gmail.com";

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SubCategoryRepository subCategoryRepository;

    @Mock
    private ExchangeRateService exchangeRateService;

    private MockMvc mockMvc;
    private User user;
    private Currency inr;
    private Currency usd;
    private Account inrAccount;
    private Account usdAccount;
    private Category food;
    private final List<Transaction> recordedTransactions = new ArrayList<>();

    @BeforeEach
    void setUp() {
        inr = Currency.builder()
                .currencyId(1L)
                .currencyCode("INR")
                .symbol('₹')
                .exchangeRate(BigDecimal.ONE)
                .build();
        usd = Currency.builder()
                .currencyId(2L)
                .currencyCode("USD")
                .symbol('$')
                .exchangeRate(new BigDecimal("83"))
                .build();
        user = User.builder()
                .email(EMAIL)
                .username("Test User")
                .currency(inr)
                .build();
        inrAccount = Account.builder()
                .accountId(1L)
                .name("INR Account")
                .currentBalance(new BigDecimal("1000"))
                .currency(inr)
                .user(user)
                .build();
        usdAccount = Account.builder()
                .accountId(2L)
                .name("USD Account")
                .currentBalance(new BigDecimal("100"))
                .currency(usd)
                .user(user)
                .build();
        food = Category.builder()
                .categoryId(10L)
                .categoryName("Food")
                .build();

        TransactionService transactionService = new TransactionService(
                transactionRepository,
                userRepository,
                accountRepository,
                currencyRepository,
                categoryRepository,
                subCategoryRepository);
        DashboardService dashboardService = new DashboardService(
                accountRepository,
                transactionRepository,
                userRepository,
                exchangeRateService);

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new TransactionController(transactionService),
                        new DashboardController(dashboardService))
                .build();

        recordedTransactions.clear();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(accountRepository.findByAccountIdAndUser(eq(1L), eq(user)))
                .thenReturn(Optional.of(inrAccount));
        when(accountRepository.findByAccountIdAndUser(eq(2L), eq(user)))
                .thenReturn(Optional.of(usdAccount));
        when(accountRepository.findByUser(user))
                .thenReturn(List.of(inrAccount, usdAccount));
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(inr));
        when(currencyRepository.findById(2L)).thenReturn(Optional.of(usd));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(food));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setTransactionID((long) recordedTransactions.size() + 1);
            recordedTransactions.add(transaction);
            return transaction;
        });
        when(transactionRepository.findAllByAccountInAndTimeStampBetween(
                anyList(),
                any(LocalDate.class),
                any(LocalDate.class)))
                .thenReturn(recordedTransactions, List.of());
        when(exchangeRateService.getRate("USD", "INR"))
                .thenReturn(new BigDecimal("92.15"));
    }

    @Test
    void getSpendingStructure_shouldConvertInrAndUsdExpensesToPreferredCurrency()
            throws Exception {
        var authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);

        mockMvc.perform(post("/transactions")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transactionType": "EXPENSE",
                                    "timestamp": "%s",
                                    "amount": 20,
                                    "accountId": 1,
                                    "currencyId": 1,
                                    "categoryId": 10
                                }
                                """.formatted(LocalDate.now())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/transactions")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transactionType": "EXPENSE",
                                    "timestamp": "%s",
                                    "amount": 20,
                                    "accountId": 2,
                                    "currencyId": 2,
                                    "categoryId": 10
                                }
                                """.formatted(LocalDate.now())))
                .andExpect(status().isCreated());

        assertEquals(2, recordedTransactions.size());

        mockMvc.perform(get("/dashboard/spending/structure")
                        .principal(authentication)
                        .param("period", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpending").value(1863.0))
                .andExpect(jsonPath("$.categories.length()").value(1))
                .andExpect(jsonPath("$.categories[0].categoryName").value("Food"))
                .andExpect(jsonPath("$.categories[0].amount").value(1863.0))
                .andExpect(jsonPath("$.categories[0].percentage").value(100.0));
    }
}
