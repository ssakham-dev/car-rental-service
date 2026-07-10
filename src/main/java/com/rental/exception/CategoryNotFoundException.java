package com.rental.exception;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(String code) {
        super("Vehicle category not found: " + code);
    }
}
