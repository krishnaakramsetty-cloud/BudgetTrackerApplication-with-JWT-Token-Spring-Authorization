package com.budget.application.services;

import com.budget.application.Exceptions.ResourceNotFoundException;
import com.budget.application.models.*;
import com.budget.application.repositories.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
public class BudgetService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public BudgetService(UserRepository userRepository, AccountRepository accountRepository, 
                         TransactionRepository transactionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(User user) {
        // Encrypt plain passwords safely using BCrypt before writing to database
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) user.setRole("USER");
        
        User savedUser = userRepository.save(user);

        Account account = new Account();
        account.setAccountNumber("ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        account.setCurrentBalance(BigDecimal.ZERO);
        account.setUser(savedUser);
        accountRepository.save(account);

        return savedUser;
    }

    @Transactional
    public Transaction recordTransaction(Long accountId, BigDecimal amount, String typeStr) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        TransactionType type = TransactionType.fromString(typeStr);

        if (type == TransactionType.EARNING) {
            account.setCurrentBalance(account.getCurrentBalance().add(amount));
        } else if (type == TransactionType.SPENDING) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(amount));
        }

        Transaction transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setAccount(account);

        accountRepository.save(account);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getStatement(Long accountId, String period) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = switch (period.toLowerCase()) {
            case "daily" -> end.minusDays(1);
            case "monthly" -> end.minusMonths(1);
            case "yearly" -> end.minusYears(1);
            default -> throw new IllegalArgumentException("Invalid period window metric requested.");
        };

        return transactionRepository.findByAccountIdAndTimestampBetween(accountId, start, end);
    }
}