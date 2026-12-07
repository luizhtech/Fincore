package com.fincore.service;

import com.fincore.dto.TransactionRequestDTO;
import com.fincore.dto.TransactionResponseDTO;
import com.fincore.dto.TransactionSummaryDTO;
import com.fincore.entity.Transaction;
import com.fincore.enums.TransactionType;
import com.fincore.exception.BusinessException;
import com.fincore.exception.TransactionNotFoundException;
import com.fincore.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private final TransactionRequestDTO request = new TransactionRequestDTO(
            "Salário", new BigDecimal("5000.00"), TransactionType.INCOME, LocalDate.of(2026, 12, 5));

    @Test
    void createShouldSaveAndReturnTransaction() {
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = transactionService.create(request);

        assertEquals("Salário", response.description());
        assertEquals(new BigDecimal("5000.00"), response.amount());
        assertEquals(TransactionType.INCOME, response.type());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void findByIdShouldThrowWhenTransactionDoesNotExist() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> transactionService.findById(99L));
    }

    @Test
    void updateShouldChangeExistingTransaction() {
        Transaction existing = new Transaction(
                "Mercado", new BigDecimal("200.00"), TransactionType.EXPENSE, LocalDate.of(2026, 12, 1));
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(existing));

        TransactionResponseDTO response = transactionService.update(1L, request);

        assertEquals("Salário", response.description());
        assertEquals(TransactionType.INCOME, response.type());
    }

    @Test
    void deleteShouldNotCallRepositoryWhenTransactionDoesNotExist() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> transactionService.delete(99L));
        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    @Test
    void summaryShouldCalculateBalance() {
        when(transactionRepository.sumAmountByType(TransactionType.INCOME)).thenReturn(new BigDecimal("5000.00"));
        when(transactionRepository.sumAmountByType(TransactionType.EXPENSE)).thenReturn(new BigDecimal("1250.50"));

        TransactionSummaryDTO summary = transactionService.getSummary();

        assertEquals(new BigDecimal("5000.00"), summary.totalIncome());
        assertEquals(new BigDecimal("1250.50"), summary.totalExpense());
        assertEquals(new BigDecimal("3749.50"), summary.balance());
    }

    @Test
    void findAllShouldRejectStartDateAfterEndDate() {
        assertThrows(BusinessException.class, () -> transactionService.findAll(
                null, null, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
    }
}
