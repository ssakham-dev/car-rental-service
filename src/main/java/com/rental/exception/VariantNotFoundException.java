package com.rental.exception;

public class VariantNotFoundException extends RuntimeException {

    public VariantNotFoundException(String categoryCode, String variantCode) {
        super("Vehicle variant not found: " + categoryCode + "/" + variantCode);
    }
}
