package com.fincore.controller;

import com.fincore.dto.TransactionRequestDTO;
import com.fincore.dto.TransactionResponseDTO;
import com.fincore.dto.TransactionSummaryDTO;
import com.fincore.enums.TransactionType;
import com.fincore.exception.TransactionNotFoundException;
import com.fincore.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void createShouldReturn201WhenRequestIsValid() throws Exception {
        TransactionResponseDTO response = new TransactionResponseDTO(
                1L, "Salário", new BigDecimal("5000.00"), TransactionType.INCOME, LocalDate.of(2026, 12, 5));
        when(transactionService.create(any(TransactionRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Salário", "amount": 5000.00, "type": "INCOME", "date": "2026-12-05"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Salário"));
    }

    @Test
    void createShouldReturn400WhenFieldsAreInvalid() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "", "amount": -10, "type": "EXPENSE", "date": "2026-12-05"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Erro de validação"))
                .andExpect(jsonPath("$.messages.length()").value(2));
    }

    @Test
    void createShouldReturn400WhenTypeIsUnknown() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Teste", "amount": 10, "type": "XYZ", "date": "2026-12-05"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void findByIdShouldReturn404WhenTransactionDoesNotExist() throws Exception {
        when(transactionService.findById(99L)).thenThrow(new TransactionNotFoundException(99L));

        mockMvc.perform(get("/api/transactions/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.messages[0]").value("Transação com id 99 não encontrada."));
    }

    @Test
    void findAllShouldReturn400WhenTypeFilterIsInvalid() throws Exception {
        mockMvc.perform(get("/api/transactions").param("type", "XYZ"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void summaryShouldReturnTotalsAndBalance() throws Exception {
        when(transactionService.getSummary()).thenReturn(new TransactionSummaryDTO(
                new BigDecimal("5000.00"), new BigDecimal("1250.50"), new BigDecimal("3749.50")));

        mockMvc.perform(get("/api/transactions/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(3749.50));
    }
}
