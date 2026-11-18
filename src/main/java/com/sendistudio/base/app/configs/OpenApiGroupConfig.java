package com.sendistudio.base.app.configs;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.constants.ExcludeEndpointConst;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.tags.Tag;

/*
 * One Scalar document per API surface; Scalar lists every group in its source picker and /v3/api-docs still serves
 * all paths together. A new surface (e.g. /api/v2 or an admin prefix) gets its own group here.
 */
@Configuration
public class OpenApiGroupConfig {

    @Bean
    GroupedOpenApi apiV1Group() {
        return GroupedOpenApi.builder()
                .group("v1")
                .displayName("API v1")
                .pathsToMatch("/api/v1/**")
                .addOpenApiCustomizer(documentFor("API v1", true))
                .build();
    }

    @Bean
    GroupedOpenApi systemGroup() {
        return GroupedOpenApi.builder()
                .group("system")
                .displayName("System")
                .pathsToMatch(ExcludeEndpointConst.SYSTEM_ENDPOINTS.toArray(new String[0]))
                .addOpenApiCustomizer(documentFor("System", false))
                .build();
    }

    private OpenApiCustomizer documentFor(String title, boolean requiresAuthorization) {
        return openApi -> {
            openApi.getInfo().setTitle(openApi.getInfo().getTitle() + " - " + title);
            if (!requiresAuthorization) {
                // the global Authorization requirement would put a lock on open endpoints
                openApi.setSecurity(null);
            }
            keepOnlyUsedTags(openApi);
        };
    }

    private void keepOnlyUsedTags(OpenAPI openApi) {
        Set<String> used = new HashSet<>();
        if (openApi.getPaths() != null) {
            openApi.getPaths().values().forEach(item -> item.readOperations().stream()
                    .map(Operation::getTags)
                    .filter(Objects::nonNull)
                    .forEach(used::addAll));
        }
        List<Tag> declared = openApi.getTags();
        if (declared != null) {
            openApi.setTags(declared.stream().filter(tag -> used.contains(tag.getName())).toList());
        }
    }
}
