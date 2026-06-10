package com.herocycle.pricing.exception;

public class PartNotFoundException extends RuntimeException {

    public PartNotFoundException(Long id) {
        super("Part with id " + id + " was not found.");
    }
}
