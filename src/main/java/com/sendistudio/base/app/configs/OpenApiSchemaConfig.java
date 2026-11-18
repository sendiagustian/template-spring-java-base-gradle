package com.sendistudio.base.app.configs;

import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;

import io.swagger.v3.core.jackson.ModelResolver;

/*
 * springdoc builds schemas with its own Jackson 2 mapper, which ignores spring.jackson.*, so the docs would show
 * camelCase while the API answers snake_case. Resolve schemas with a snake_case copy of that mapper. It must be a
 * copy: the original also writes the OpenAPI document itself. The resolver honours @JsonValue, so every ValueEnum is
 * documented with its JSON values (draft, published, ...) and never with the Java constant names.
 */
@Configuration
public class OpenApiSchemaConfig {

    static {
        // resolved by the argument resolvers; the query params are documented by @ApiPageParams / @ApiSortParams
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(PagingModel.class, SortingModel.class);
    }

    @Bean
    ModelResolver snakeCaseModelResolver(ObjectMapperProvider objectMapperProvider) {
        ObjectMapper mapper = objectMapperProvider.jsonMapper().copy();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return new ModelResolver(mapper);
    }
}
