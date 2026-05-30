package com.budget.application.controllers;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.budget.application.models.Transaction;
import com.budget.application.models.User;
import com.budget.application.services.BudgetService;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(budgetService.registerUser(user));
    }

    @PostMapping("/accounts/{accountId}/transactions")
    public ResponseEntity<Transaction> addTransaction(
            @PathVariable Long accountId,
            @RequestParam BigDecimal amount,
            @RequestParam String type) {
        return ResponseEntity.ok(budgetService.recordTransaction(accountId, amount, type));
    }

    @GetMapping("/accounts/{accountId}/statement")
    public ResponseEntity<List<Transaction>> getAccountStatement(
            @PathVariable Long accountId,
            @RequestParam String period) {
        return ResponseEntity.ok(budgetService.getStatement(accountId, period));
    }
}