package com.budget.application.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.budget.application.models.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
	Account findByAccountNumber(String accountNumber);
	Account save(Account account);
	 Optional<Account> findById(Long accountId);
}
