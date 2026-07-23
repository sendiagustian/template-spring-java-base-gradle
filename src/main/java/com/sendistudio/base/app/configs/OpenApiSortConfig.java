package com.sendistudio.base.app.configs;

import java.util.Arrays;
import java.util.List;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.annotations.SortParams;

import io.swagger.v3.oas.models.media.StringSchema;

@Configuration
public class OpenApiSortConfig {

    @Bean
    OperationCustomizer sortParamsOperationCustomizer() {
        return (operation, handlerMethod) -> {
            SortParams sortParams = Arrays.stream(handlerMethod.getMethodParameters())
                    .map(parameter -> parameter.getParameterAnnotation(SortParams.class))
                    .filter(annotation -> annotation != null)
                    .findFirst()
                    .orElse(null);

            if (sortParams == null || operation.getParameters() == null) {
                return operation;
            }

            operation.getParameters().stream()
                    .filter(parameter -> "query".equals(parameter.getIn()))
                    .forEach(parameter -> {
                        if ("sortBy".equals(parameter.getName())) {
                            StringSchema schema = new StringSchema();
                            if (sortParams.allowedFields().length > 0) {
                                schema.setEnum(Arrays.asList(sortParams.allowedFields()));
                            }
                            if (!sortParams.defaultSortBy().isBlank()) {
                                schema.setDefault(sortParams.defaultSortBy());
                            }
                            parameter.setSchema(schema);
                        } else if ("sortDirection".equals(parameter.getName())) {
                            StringSchema schema = new StringSchema();
                            schema.setEnum(List.of("ASC", "DESC"));
                            schema.setDefault(sortParams.defaultDirection().toUpperCase());
                            parameter.setSchema(schema);
                        }
                    });

            return operation;
        };
    }
}
