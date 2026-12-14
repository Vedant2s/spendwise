package com.spendwise.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.spendwise.dto.TransactionCreationRequest;
import com.spendwise.dto.TransactionDetailsResponse;
import com.spendwise.model.TransactionType;
import com.spendwise.service.TransactionService;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {
    private MockMvc mockMvc;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(transactionController).build();
    }

    @Test
    void createTransaction_shouldReturnCreatedTransaction() throws Exception {
        String email = "vedant@gmail.com";
        TransactionDetailsResponse response = TransactionDetailsResponse.builder()
                .transactionId(1L)
                .transactionType(TransactionType.EXPENSE)
                .timestamp(LocalDate.of(2026, 12, 14))
                .amount(new BigDecimal("42.50"))
                .accountId(2L)
                .categoryId(3L)
                .subCategoryId(4L)
                .build();
        when(transactionService.create(any(TransactionCreationRequest.class), eq(email)))
                .thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .principal(new UsernamePasswordAuthenticationToken(email, null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transactionType": "EXPENSE",
                                    "timestamp": "2026-12-14",
                                    "amount": 42.50,
                                    "accountId": 2,
                                    "categoryId": 3,
                                    "subCategoryId": 4
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1))
                .andExpect(jsonPath("$.transactionType").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value(42.50));

        verify(transactionService).create(any(TransactionCreationRequest.class), eq(email));
    }
}
