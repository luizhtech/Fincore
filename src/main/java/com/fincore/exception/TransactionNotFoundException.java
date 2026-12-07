package com.fincore.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(Long id) {
        super("Transação com id " + id + " não encontrada.");
    }
}
