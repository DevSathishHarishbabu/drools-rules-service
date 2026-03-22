package com.example.rulesservice.exception;

public class RuleNotFoundException extends RuntimeException {

    public RuleNotFoundException(Long id) {
        super("Rule not found with id: " + id);
    }

    public RuleNotFoundException(String message) {
        super(message);
    }
}
