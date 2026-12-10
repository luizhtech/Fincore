
package com.fincore.service;

import com.fincore.entity.Transaction;
import com.fincore.enums.TransactionType;
import com.fincore.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.fincore.dto.TransactionRequestDTO;
import com.fincore.dto.TransactionResponseDTO;
import java.util.List;
import java.math.BigDecimal;
import com.fincore.dto.FinancialSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


@Service
public class TransactionService {

        private final TransactionRepository transactionRepository;

        public TransactionService(TransactionRepository transactionRepository) {
                this.transactionRepository = transactionRepository;
        }

        public TransactionResponseDTO save(TransactionRequestDTO dto) {

                Transaction transaction = toEntity(dto);

                Transaction savedTransaction = transactionRepository.save(transaction);

                return toResponseDTO(savedTransaction);
        }

        public List<TransactionResponseDTO> findByMinimumAmount(BigDecimal amount) {
                return transactionRepository.findByAmountGreaterThanEqual(amount)
                                .stream()
                                .map(this::toResponseDTO)
                                .toList();
        }

        public List<TransactionResponseDTO> findAll() {
                return transactionRepository.findAll()
                                .stream()
                                .map(this::toResponseDTO)
                                .toList();
        }

public Page<TransactionResponseDTO> getTransactionsPaginated(
        int page, int size) {

    Sort sort = Sort.by("amount").descending();

    PageRequest pageRequest = PageRequest.of(page, size, sort);

    Page<Transaction> transactions =
            transactionRepository.findAll(pageRequest);

    return transactions.map(this::toResponseDTO);
}

        public List<TransactionResponseDTO> findByType(TransactionType type) {
                return transactionRepository.findByType(type)
                                .stream()
                                .map(this::toResponseDTO)
                                .toList();
        }

        public TransactionResponseDTO update(Long id, TransactionRequestDTO dto) {

                Transaction existingTransaction = transactionRepository.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Transação não encontrada."));

                existingTransaction.setDescription(dto.getDescription());
                existingTransaction.setAmount(dto.getAmount());
                existingTransaction.setType(dto.getType());
                existingTransaction.setDate(dto.getDate());

                Transaction updatedTransaction = transactionRepository.save(existingTransaction);

                return toResponseDTO(updatedTransaction);
        }

        public void delete(Long id) {
                Transaction transaction = transactionRepository.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Transação não encontrada."));

                transactionRepository.delete(transaction);
        }

        public TransactionResponseDTO findById(Long id) {

                Transaction transaction = transactionRepository.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Transação não encontrada."));

                return toResponseDTO(transaction);
        }

        private Transaction toEntity(TransactionRequestDTO dto) {
                Transaction transaction = new Transaction();

                transaction.setDescription(dto.getDescription());
                transaction.setAmount(dto.getAmount());
                transaction.setType(dto.getType());
                transaction.setDate(dto.getDate());

                return transaction;
        }

        private TransactionResponseDTO toResponseDTO(Transaction transaction) {
                return new TransactionResponseDTO(
                                transaction.getId(),
                                transaction.getDescription(),
                                transaction.getAmount(),
                                transaction.getType(),
                                transaction.getDate());

        }

        public FinancialSummaryDTO getFinancialSummary() {
                List<Transaction> transactions = transactionRepository.findAll();

                BigDecimal totalIncome = BigDecimal.ZERO;
                BigDecimal totalExpense = BigDecimal.ZERO;
               for (Transaction transaction : transactions) {
                if (transaction.getType() == TransactionType.INCOME) {
                        totalIncome = totalIncome.add(transaction.getAmount());
                } else if (transaction.getType() == TransactionType.EXPENSE) {
                        totalExpense = totalExpense.add(transaction.getAmount());
                }
                }

                BigDecimal balance = totalIncome.subtract(totalExpense);
                return new FinancialSummaryDTO(
                        totalIncome,
                        totalExpense,
                        balance
                );
                
        }
        
}
