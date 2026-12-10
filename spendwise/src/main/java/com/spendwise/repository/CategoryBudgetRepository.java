package com.spendwise.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spendwise.model.Account;
import com.spendwise.model.CategoryBudget;

public interface CategoryBudgetRepository extends JpaRepository<CategoryBudget,Long> {
    List<CategoryBudget> findByAccountIn(List<Account> accounts);
}
