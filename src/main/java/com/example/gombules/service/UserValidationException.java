package com.example.gombules.service;

import java.util.List;

public class UserValidationException extends Exception {

    private final List<String> errors;

    public UserValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}