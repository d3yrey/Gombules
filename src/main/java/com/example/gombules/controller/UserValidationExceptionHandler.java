package com.example.gombules.controller;

import com.example.gombules.service.UserValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class UserValidationExceptionHandler {
//validationda xeta bad request qaytarmaq ucun exceptiion atiriq
    @ExceptionHandler(UserValidationException.class)
    public ResponseEntity<Map<String, Object>> handle(UserValidationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("errors", ex.getErrors()));
    }
}