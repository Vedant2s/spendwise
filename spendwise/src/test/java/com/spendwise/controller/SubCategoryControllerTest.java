package com.spendwise.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.spendwise.model.Category;
import com.spendwise.model.SubCategory;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.SubCategoryRepository;

@ExtendWith(MockitoExtension.class)
class SubCategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SubCategoryRepository subCategoryRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private SubCategoryController subCategoryController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(subCategoryController).build();
    }

    @Test
    void getAllSubCategories_shouldReturnOkAndAllSubCategories() throws Exception {
        Category food = Category.builder()
                .categoryId(1L)
                .categoryName("Food")
                .build();
        SubCategory groceries = SubCategory.builder()
                .subCategoryID(1L)
                .subCategoryName("Groceries")
                .category(food)
                .build();
        SubCategory dining = SubCategory.builder()
                .subCategoryID(2L)
                .subCategoryName("Dining")
                .category(food)
                .build();

        when(subCategoryRepository.findAll()).thenReturn(List.of(groceries, dining));

        mockMvc.perform(get("/subcategories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].subCategoryID").value(1))
                .andExpect(jsonPath("$[0].subCategoryName").value("Groceries"))
                .andExpect(jsonPath("$[0].category.categoryId").value(1))
                .andExpect(jsonPath("$[1].subCategoryID").value(2))
                .andExpect(jsonPath("$[1].subCategoryName").value("Dining"))
                .andExpect(jsonPath("$[1].category.categoryId").value(1));

        verify(subCategoryRepository).findAll();
    }

    @Test
    void createSubCategory_shouldReturnCreatedAndSavedSubCategory() throws Exception {
        Category food = Category.builder()
                .categoryId(1L)
                .categoryName("Food")
                .build();
        SubCategory savedSubCategory = SubCategory.builder()
                .subCategoryID(1L)
                .subCategoryName("Groceries")
                .category(food)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(food));
        when(subCategoryRepository.save(any(SubCategory.class)))
                .thenReturn(savedSubCategory);

        mockMvc.perform(post("/subcategories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "subCategoryName": "Groceries",
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subCategoryID").value(1))
                .andExpect(jsonPath("$.subCategoryName").value("Groceries"))
                .andExpect(jsonPath("$.category.categoryId").value(1));

        ArgumentCaptor<SubCategory> subCategoryCaptor =
                ArgumentCaptor.forClass(SubCategory.class);
        verify(subCategoryRepository).save(subCategoryCaptor.capture());

        SubCategory capturedSubCategory = subCategoryCaptor.getValue();
        assertEquals("Groceries", capturedSubCategory.getSubCategoryName());
        assertSame(food, capturedSubCategory.getCategory());
    }
}
