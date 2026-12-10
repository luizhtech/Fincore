
package com.fincore.controller;

import com.fincore.dto.TransactionRequestDTO;
import com.fincore.dto.TransactionResponseDTO;
import com.fincore.enums.TransactionType;
import com.fincore.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import com.fincore.dto.FinancialSummaryDTO;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponseDTO> findAll() {
        return transactionService.findAll();
    }

    @GetMapping("/page")
public Page<TransactionResponseDTO> getTransactionsPaginated(
        @RequestParam int page,
        @RequestParam int size) {
return transactionService.getTransactionsPaginated(page, size);
}
        
    @GetMapping("/type")
    public List<TransactionResponseDTO> findByType(
            @RequestParam TransactionType type) {

        return transactionService.findByType(type);
    }
    @GetMapping("/minimum")
    public List<TransactionResponseDTO> findByMinimumAmount(
            @RequestParam BigDecimal amount) {

        return transactionService.findByMinimumAmount(amount);
    }
    @GetMapping("/{id}")
    public TransactionResponseDTO findById(@PathVariable Long id) {
        return transactionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDTO create(
            @Valid @RequestBody TransactionRequestDTO dto) {
        return transactionService.save(dto);
    }

    @PutMapping("/{id}")
    public TransactionResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequestDTO dto) {
        return transactionService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        transactionService.delete(id);
    }
    @GetMapping("/summary")
public FinancialSummaryDTO getFinancialSummary() {
    return transactionService.getFinancialSummary();
}
}
