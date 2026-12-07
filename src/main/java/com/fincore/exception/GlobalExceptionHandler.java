package com.fincore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException exception) {
        List<String> messages = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .distinct()
                .toList();

        return build(HttpStatus.BAD_REQUEST, "Erro de validação", messages);
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TransactionNotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, "Recurso não encontrado", List.of(exception.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException exception) {
        return build(HttpStatus.BAD_REQUEST, "Requisição inválida", List.of(exception.getMessage()));
    }

    // JSON malformado ou valor inválido no corpo (ex.: "type": "XYZ" ou data em formato errado)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException exception) {
        return build(HttpStatus.BAD_REQUEST, "Requisição inválida",
                List.of("O corpo da requisição está malformado ou contém valores inválidos. "
                        + "Verifique os campos (type deve ser INCOME ou EXPENSE; date no formato yyyy-MM-dd)."));
    }

    // Parâmetro de URL com tipo errado (ex.: /api/transactions/abc ou ?type=XYZ)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String message = "Valor inválido para o parâmetro '" + exception.getName() + "': " + exception.getValue();
        return build(HttpStatus.BAD_REQUEST, "Requisição inválida", List.of(message));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, List<String> messages) {
        return ResponseEntity
                .status(status)
                .body(ErrorResponse.of(status.value(), error, messages));
    }
}
