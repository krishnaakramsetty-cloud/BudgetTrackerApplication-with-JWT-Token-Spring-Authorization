package com.budget.application.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accontId;
    
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    private TransactionType type; // EARNING or SPENDING
    
    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false) // Explicitly names the DB column
    @JsonIgnore
    private Account account;

	public Long getId() {
		return accontId;
	}

	public void setId(Long accontId) {
		this.accontId = accontId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public TransactionType getType() {
		return type;
	}

	public void setType(TransactionType type) {
		this.type = type;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public Transaction(Long accontId, BigDecimal amount, TransactionType type, LocalDateTime timestamp, Account account) {
		super();
		this.accontId = accontId;
		this.amount = amount;
		this.type = type;
		this.timestamp = timestamp;
		this.account = account;
	}

	public Transaction() {
		// TODO Auto-generated constructor stub
	}

    
    
}

