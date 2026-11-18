package com.sendistudio.base.app.handlers.exceptions;

import java.util.List;
import java.util.Map;

import lombok.Getter;

/**
 * Field-level business validation failure raised by a service (e.g. a duplicate unique value). Answered as 422
 * with the same {@code errors} shape as Bean Validation. Collect every failing field and throw once.
 */
@Getter
public class ValidationFailedException extends RuntimeException {

    private final Map<String, List<String>> errors;

    public ValidationFailedException(Map<String, List<String>> errors) {
        super("Validation failed");
        this.errors = errors;
    }

    public static ValidationFailedException of(String field, String message) {
        return new ValidationFailedException(Map.of(field, List.of(message)));
    }
}
