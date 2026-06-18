package com.trainer.rutinas.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;


import java.util.LinkedHashMap;
import java.util.Map;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handleValidateErrors(MethodArgumentNotValidException ex){
        Map<String,String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        log.error("Error de validation,");
        return ResponseEntity.badRequest().body(errors);
    }

    /*@ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleUniqueErrors(DataIntegrityViolationException ex){
        Throwable root = ex.getCause();
        Map<String,String> errors = new LinkedHashMap<>();
        while (root != null) {
            if (root instanceof org.hibernate.exception.ConstraintViolationException constraintEx) {
                String constraintName = constraintEx.getConstraintName();
                if("uk_nombreTipoEjercicio".equalsIgnoreCase(constraintName)){
                    errors.put("restriccion", "nombreTipoEjercicio debe ser unico.");
                }
                break;
            }
            root = root.getCause();
        }
        if(errors.isEmpty()){
            errors.put("error", "Hubo un error al manejar excepciones de restricciones.");
        }
        return ResponseEntity.badRequest().body(errors);
    }*/

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<Map<String,String>> handleWebClientException(WebClientResponseException ex) {
        Map<String,String> error = new LinkedHashMap<>();
        error.put("error", ex.getMessage());
        if (ex.getStatusCode().is4xxClientError()) {
            log.warn("WebClient 4xx error: status={}, body={}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            return ResponseEntity.status(ex.getStatusCode())
                    .body(error);
        } else if (ex.getStatusCode().is5xxServerError()) {
            log.error("WebClient 5xx error: status={}, body={}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            return ResponseEntity.status(ex.getStatusCode())
                    .body(error);
        } else {
            log.error("WebClient unexpected status: {}, body={}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            return ResponseEntity.status(ex.getStatusCode())
                    .body(error);
        }
    }


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String,String>> handleRuntimeException( RuntimeException ex){
        Map<String,String> error = new LinkedHashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
