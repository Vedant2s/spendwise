package com.spendwise.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.spendwise.model.SubCategory;
import com.spendwise.model.SubCategoryBudget;
import com.spendwise.repository.SubCategoryBudgetRepository;
import com.spendwise.repository.SubCategoryRepository;

@ExtendWith(MockitoExtension.class)
class SubCategoryBudgetControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SubCategoryBudgetRepository subCategoryBudgetRepository;

    @Mock
    private SubCategoryRepository subCategoryRepository;

    @InjectMocks
    private SubCategoryBudgetController subCategoryBudgetController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(subCategoryBudgetController).build();
    }

    @Test
    void getAllSubCategoryBudgets_shouldReturnOkAndAllBudgets() throws Exception {
        SubCategory groceries = SubCategory.builder()
                .subCategoryID(1L)
                .subCategoryName("Groceries")
                .build();
        SubCategoryBudget budget = SubCategoryBudget.builder()
                .subCategoryBudgetID(1L)
                .maxAllotedBudget(new BigDecimal("5000"))
                .subCategory(groceries)
                .build();

        when(subCategoryBudgetRepository.findAll()).thenReturn(List.of(budget));

        mockMvc.perform(get("/sub-category-budgets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].subCategoryBudgetID").value(1))
                .andExpect(jsonPath("$[0].maxAllotedBudget").value(5000))
                .andExpect(jsonPath("$[0].subCategory.subCategoryID").value(1));

        verify(subCategoryBudgetRepository).findAll();
    }

    @Test
    void createSubCategoryBudget_shouldReturnCreatedAndSavedBudget() throws Exception {
        SubCategory groceries = SubCategory.builder()
                .subCategoryID(1L)
                .subCategoryName("Groceries")
                .build();
        SubCategoryBudget savedBudget = SubCategoryBudget.builder()
                .subCategoryBudgetID(1L)
                .maxAllotedBudget(new BigDecimal("5000"))
                .subCategory(groceries)
                .build();

        when(subCategoryRepository.findById(1L)).thenReturn(Optional.of(groceries));
        when(subCategoryBudgetRepository.save(any(SubCategoryBudget.class)))
                .thenReturn(savedBudget);

        mockMvc.perform(post("/sub-category-budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "subCategoryId": 1,
                                    "maxAllotedBudget": 5000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subCategoryBudgetID").value(1))
                .andExpect(jsonPath("$.maxAllotedBudget").value(5000))
                .andExpect(jsonPath("$.subCategory.subCategoryID").value(1));

        ArgumentCaptor<SubCategoryBudget> budgetCaptor =
                ArgumentCaptor.forClass(SubCategoryBudget.class);
        verify(subCategoryBudgetRepository).save(budgetCaptor.capture());

        SubCategoryBudget capturedBudget = budgetCaptor.getValue();
        assertEquals(0, new BigDecimal("5000")
                .compareTo(capturedBudget.getMaxAllotedBudget()));
        assertSame(groceries, capturedBudget.getSubCategory());
    }

    @Test
    void updateSubCategoryBudget_shouldPatchBudgetAmount() throws Exception {
        SubCategory groceries = SubCategory.builder()
                .subCategoryID(1L)
                .subCategoryName("Groceries")
                .build();
        SubCategoryBudget budget = SubCategoryBudget.builder()
                .subCategoryBudgetID(1L)
                .maxAllotedBudget(new BigDecimal("5000"))
                .subCategory(groceries)
                .build();

        when(subCategoryBudgetRepository.findById(1L)).thenReturn(Optional.of(budget));
        when(subCategoryBudgetRepository.save(budget)).thenReturn(budget);

        mockMvc.perform(patch("/sub-category-budgets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "maxAllotedBudget": 7500
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subCategoryBudgetID").value(1))
                .andExpect(jsonPath("$.maxAllotedBudget").value(7500))
                .andExpect(jsonPath("$.subCategory.subCategoryID").value(1));

        assertEquals(0, new BigDecimal("7500")
                .compareTo(budget.getMaxAllotedBudget()));
        verify(subCategoryBudgetRepository).save(budget);
    }
}
