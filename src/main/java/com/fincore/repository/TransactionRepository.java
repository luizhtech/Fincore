package com.fincore.repository;

import com.fincore.entity.Transaction;
import com.fincore.enums.TransactionType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.math.BigDecimal;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByAmountGreaterThanEqual(BigDecimal amount);
}