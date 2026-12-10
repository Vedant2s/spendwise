package com.spendwise.exception.customException;

public class GoalNotFoundException extends RuntimeException {
    public GoalNotFoundException() {
        super("Goal Does not exist");
    }
}
