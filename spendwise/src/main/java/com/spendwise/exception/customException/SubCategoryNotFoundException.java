package com.spendwise.exception.customException;

public class SubCategoryNotFoundException extends RuntimeException {
    public SubCategoryNotFoundException() {
        super("SubCategory Does not exist");
    }
}
