package com.spendwise.exception.customException;

public class SubCategoryBudgetNotFoundException extends RuntimeException {
    public SubCategoryBudgetNotFoundException() {
        super("SubCategory Budget Does not exist");
    }
}
