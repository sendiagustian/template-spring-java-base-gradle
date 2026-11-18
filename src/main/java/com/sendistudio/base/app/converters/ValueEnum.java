package com.sendistudio.base.app.converters;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Contract for enums whose value leaves the application: in JSON, in query parameters, and in the database. The value
 * is lower snake_case and is the same everywhere; the Java constant name never reaches a client or a column.
 * <p>
 * Implementations declare a static {@code @JsonCreator fromValue(String)} that delegates to {@link #fromValue}, and a
 * nested {@code Converter} extending {@link ValueEnumConverter} for JPA.
 */
public interface ValueEnum {

    /** Value used in JSON, query parameters, and the database column, e.g. {@code published}. */
    @JsonValue
    String value();

    /** Text to show in a dropdown; defaults to the value. */
    default String label() {
        return value();
    }

    /** The constant whose {@link #value()} equals {@code value}; anything else is rejected. */
    static <E extends ValueEnum> E fromValue(Class<E> type, String value) {
        E[] constants = type.getEnumConstants();
        if (constants == null) {
            throw new IllegalArgumentException(type.getName() + " is not an enum");
        }
        for (E constant : constants) {
            if (constant.value().equals(value)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown " + type.getSimpleName() + " value: " + value);
    }
}
