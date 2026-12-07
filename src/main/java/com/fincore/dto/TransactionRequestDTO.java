package com.fincore.dto;

import com.fincore.enums.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequestDTO(

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String description,

        @NotNull(message = "O valor é obrigatório.")
        @Positive(message = "O valor deve ser maior que zero.")
        @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais.")
        BigDecimal amount,

        @NotNull(message = "O tipo da transação é obrigatório.")
        TransactionType type,

        @NotNull(message = "A data é obrigatória.")
        LocalDate date
) {
}
