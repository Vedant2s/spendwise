package com.spendwise.exception.customException;

public class CategoryBudgetNotFoundException extends RuntimeException {
    public CategoryBudgetNotFoundException() {
        super("Category Budget Does not exist");
    }
}
