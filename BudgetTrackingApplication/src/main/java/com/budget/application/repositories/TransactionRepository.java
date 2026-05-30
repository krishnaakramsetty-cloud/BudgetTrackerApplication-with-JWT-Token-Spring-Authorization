package com.budget.application.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.budget.application.models.Transaction;

public interface  TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdAndTimestampBetween(Long accontId, LocalDateTime start, LocalDateTime end);
    List<Transaction> findByAccontId(Long accontId);

}
