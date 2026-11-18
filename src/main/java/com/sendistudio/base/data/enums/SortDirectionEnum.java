package com.sendistudio.base.data.enums;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.sendistudio.base.app.converters.ValueEnum;

/** Direction of the {@code sort_direction} query parameter. */
public enum SortDirectionEnum implements ValueEnum {
    /** Ascending: smallest, oldest, or A first. */
    ASC("asc"),
    /** Descending: largest, newest, or Z first. */
    DESC("desc");

    private final String value;

    SortDirectionEnum(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    @JsonCreator
    public static SortDirectionEnum fromValue(String value) {
        return ValueEnum.fromValue(SortDirectionEnum.class, value);
    }

    /** Query-string parsing that also accepts upper case ({@code ASC}); null when the text is no direction at all. */
    public static @Nullable SortDirectionEnum parseLenient(String text) {
        for (SortDirectionEnum direction : values()) {
            if (direction.value.equalsIgnoreCase(text.trim())) {
                return direction;
            }
        }
        return null;
    }
}
