package com.spendwise.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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
import com.spendwise.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryController categoryController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController).build();
    }

    @Test
    void getAllCategories_shouldReturnOkAndAllCategories() throws Exception {
        Category food = Category.builder()
                .categoryId(1L)
                .categoryName("Food")
                .description("Food expenses")
                .build();
        Category travel = Category.builder()
                .categoryId(2L)
                .categoryName("Travel")
                .description("Travel expenses")
                .build();

        when(categoryRepository.findAll()).thenReturn(List.of(food, travel));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Food"))
                .andExpect(jsonPath("$[0].description").value("Food expenses"))
                .andExpect(jsonPath("$[1].categoryId").value(2))
                .andExpect(jsonPath("$[1].categoryName").value("Travel"))
                .andExpect(jsonPath("$[1].description").value("Travel expenses"));

        verify(categoryRepository).findAll();
    }

    @Test
    void createCategory_shouldReturnCreatedAndSavedCategory() throws Exception {
        Category savedCategory = Category.builder()
                .categoryId(1L)
                .categoryName("Food")
                .description("Food expenses")
                .build();

        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "categoryName": "Food",
                                    "description": "Food expenses"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName").value("Food"))
                .andExpect(jsonPath("$.description").value("Food expenses"));

        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(categoryCaptor.capture());

        Category capturedCategory = categoryCaptor.getValue();
        assertEquals("Food", capturedCategory.getCategoryName());
        assertEquals("Food expenses", capturedCategory.getDescription());
    }
}
