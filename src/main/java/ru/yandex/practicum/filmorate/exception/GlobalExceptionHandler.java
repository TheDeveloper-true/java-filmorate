package ru.yandex.practicum.filmorate.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        String firstError = ex.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .distinct()
                .filter(Objects::nonNull)
                .reduce((a, b) -> a + "; " + b)
                .orElse("Ошибка валидации");
        log.error("Ошибка валидации: {}", firstError);
        return ResponseEntity.badRequest().body(Map.of("message", firstError));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, String>> handleCustomValidation(ValidationException ex) {
        if (ex.getMessage() != null) {
            log.error("Ошибка в классе Film Controller : {}", ex.getMessage());
        }
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

}
