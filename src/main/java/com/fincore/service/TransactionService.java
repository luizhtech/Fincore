package com.fincore.service;

import com.fincore.dto.TransactionRequestDTO;
import com.fincore.dto.TransactionResponseDTO;
import com.fincore.dto.TransactionSummaryDTO;
import com.fincore.entity.Transaction;
import com.fincore.enums.TransactionType;
import com.fincore.exception.BusinessException;
import com.fincore.exception.TransactionNotFoundException;
import com.fincore.repository.TransactionRepository;
import com.fincore.repository.TransactionSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "date", "id");

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> findAll(TransactionType type, BigDecimal minAmount,
                                                LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final.");
        }

        Specification<Transaction> filters = (root, query, cb) -> cb.conjunction();

        if (type != null) {
            filters = filters.and(TransactionSpecifications.hasType(type));
        }
        if (minAmount != null) {
            filters = filters.and(TransactionSpecifications.amountGreaterThanOrEqual(minAmount));
        }
        if (startDate != null) {
            filters = filters.and(TransactionSpecifications.dateFrom(startDate));
        }
        if (endDate != null) {
            filters = filters.and(TransactionSpecifications.dateUntil(endDate));
        }

        return transactionRepository.findAll(filters, NEWEST_FIRST)
                .stream()
                .map(TransactionResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponseDTO findById(Long id) {
        return TransactionResponseDTO.from(findEntityById(id));
    }

    @Transactional
    public TransactionResponseDTO create(TransactionRequestDTO dto) {
        Transaction transaction = new Transaction(dto.description(), dto.amount(), dto.type(), dto.date());
        return TransactionResponseDTO.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponseDTO update(Long id, TransactionRequestDTO dto) {
        Transaction transaction = findEntityById(id);
        // Dentro de uma transação o JPA detecta a alteração e faz o UPDATE sozinho (dirty checking)
        transaction.update(dto.description(), dto.amount(), dto.type(), dto.date());
        return TransactionResponseDTO.from(transaction);
    }

    @Transactional
    public void delete(Long id) {
        transactionRepository.delete(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public TransactionSummaryDTO getSummary() {
        BigDecimal totalIncome = transactionRepository.sumAmountByType(TransactionType.INCOME);
        BigDecimal totalExpense = transactionRepository.sumAmountByType(TransactionType.EXPENSE);
        return new TransactionSummaryDTO(totalIncome, totalExpense, totalIncome.subtract(totalExpense));
    }

    private Transaction findEntityById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }
}
