package com.sendistudio.base.app.configs;

import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.MethodParameter;
import org.springframework.web.method.HandlerMethod;

import com.sendistudio.base.app.annotations.SortParams;
import com.sendistudio.base.data.enums.SortDirectionEnum;

import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

/*
 * Documents the allowed sort_by values and the default direction of an endpoint's @SortParams.
 */
@Configuration
public class OpenApiSortConfig {

    @Bean
    OperationCustomizer sortParamsOperationCustomizer() {
        return (operation, handlerMethod) -> {
            SortParams sortParams = findSortParams(handlerMethod);
            List<Parameter> parameters = operation.getParameters();
            if (sortParams == null || parameters == null) {
                return operation;
            }

            for (Parameter parameter : parameters) {
                if (!"query".equals(parameter.getIn())) {
                    continue;
                }
                if ("sort_by".equals(parameter.getName())) {
                    StringSchema schema = new StringSchema();
                    if (sortParams.allowedFields().length > 0) {
                        schema.setEnum(Arrays.asList(sortParams.allowedFields()));
                    }
                    if (!sortParams.defaultSortBy().isBlank()) {
                        schema.setDefault(sortParams.defaultSortBy());
                    }
                    parameter.setSchema(schema);
                } else if ("sort_direction".equals(parameter.getName())) {
                    StringSchema schema = new StringSchema();
                    schema.setEnum(Arrays.stream(SortDirectionEnum.values()).map(SortDirectionEnum::value).toList());
                    schema.setDefault(sortParams.defaultDirection().value());
                    parameter.setSchema(schema);
                }
            }
            return operation;
        };
    }

    private static @Nullable SortParams findSortParams(HandlerMethod handlerMethod) {
        for (MethodParameter parameter : handlerMethod.getMethodParameters()) {
            SortParams sortParams = parameter.getParameterAnnotation(SortParams.class);
            if (sortParams != null) {
                return sortParams;
            }
        }
        return null;
    }
}
