package com.sendistudio.base.app.converters;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

/**
 * Binds query parameters and path variables to a {@link ValueEnum} by its value ({@code ?status=published}) instead
 * of Spring's default lookup by constant name. Registered in WebConfig; it takes precedence over the default enum
 * converter because {@link ValueEnum} is closer to the target type than {@link Enum}.
 */
public final class ValueEnumConverterFactory implements ConverterFactory<String, ValueEnum> {

    @Override
    public <T extends ValueEnum> Converter<String, T> getConverter(Class<T> targetType) {
        return source -> ValueEnum.fromValue(targetType, source.trim());
    }
}
