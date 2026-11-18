package com.sendistudio.base.app.converters;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.AttributeConverter;

/**
 * Stores a {@link ValueEnum} as its {@link ValueEnum#value()}, so the database holds the same string as the JSON and
 * never an ordinal. An unknown value read from the database fails loudly instead of becoming null. Each enum declares
 * a nested subclass and the entity field uses it with {@code @Convert(converter = XEnum.Converter.class)}.
 */
public abstract class ValueEnumConverter<E extends ValueEnum>
        implements AttributeConverter<@Nullable E, @Nullable String> {

    private final Class<E> type;

    protected ValueEnumConverter(Class<E> type) {
        this.type = type;
    }

    @Override
    public @Nullable String convertToDatabaseColumn(@Nullable E attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public @Nullable E convertToEntityAttribute(@Nullable String column) {
        return column == null ? null : ValueEnum.fromValue(type, column);
    }
}
