package com.sendistudio.base.app.configs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.helpers.ProfileHelper;
import com.sendistudio.base.app.properties.AppProperties;
import com.sendistudio.base.app.properties.ServerProperties;
import com.sendistudio.base.constants.ScalarTagConst;
import com.sendistudio.base.constants.types.ScalarTagType;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;

@Configuration
public class ScalarConfig {

    static final String HEADER_KEY = "Authorization";

    static final String CSRF_KEY = "CSRF";

    private static final Set<PathItem.HttpMethod> WRITE_METHODS = Set.of(PathItem.HttpMethod.POST,
            PathItem.HttpMethod.PUT, PathItem.HttpMethod.PATCH, PathItem.HttpMethod.DELETE);

    @Bean
    OpenAPI customOpenAPI(ProfileHelper profile, ServerProperties serverProperties, AppProperties appProperties,
            ScalarTagConst scalarTagConst) {

        // local includes the port; staging and prod sit behind a reverse proxy that maps it
        ServerProperties.Env local = serverProperties.getLocal();
        String allowedHost = profile.pick(local.getHost() + ":" + local.getPort(),
                serverProperties.getStaging().getHost(), serverProperties.getProd().getHost());

        Contact contact = new Contact()
                .email(appProperties.getContact().getEmail())
                .name(appProperties.getContact().getName());

        License mitLicense = new License().name("MIT License").url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title(appProperties.getName())
                .version(appProperties.getVersion())
                .contact(contact)
                .description(appProperties.getDesc())
                .license(mitLicense);

        List<ScalarTagType> sortedTags = new ArrayList<>(scalarTagConst.getAllTags());
        sortedTags.sort(Comparator.comparingInt(ScalarTagType::order));
        List<Tag> tags = sortedTags.stream()
                .map(tag -> new Tag().name(tag.name()).description(tag.description()))
                .toList();

        SecurityScheme apiTokenScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(HEADER_KEY)
                .description("JWT access token (\"Bearer <token>\" or the bare token)");

        SecurityScheme csrfScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(SecurityConfig.CSRF_HEADER)
                .description("CSRF token for POST/PUT/PATCH/DELETE; get it from GET /api/csrf-token");

        Components components = new Components()
                .addSecuritySchemes(HEADER_KEY, apiTokenScheme)
                .addSecuritySchemes(CSRF_KEY, csrfScheme);

        return new OpenAPI()
                .info(info)
                .tags(new ArrayList<>(tags))
                .servers(List.of(new Server().url(allowedHost)))
                .components(components)
                .addSecurityItem(new SecurityRequirement().addList(HEADER_KEY));
    }

    // every write operation also requires the CSRF header, so Scalar sends it with "Try it"
    @Bean
    GlobalOpenApiCustomizer csrfRequirementCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(path -> path.readOperationsMap().forEach((method, operation) -> {
                if (!WRITE_METHODS.contains(method)) {
                    return;
                }
                List<SecurityRequirement> base = operation.getSecurity() != null
                        ? operation.getSecurity()
                        : openApi.getSecurity();
                if (base == null || base.isEmpty()) {
                    operation.setSecurity(List.of(new SecurityRequirement().addList(CSRF_KEY)));
                    return;
                }
                operation.setSecurity(base.stream().map(requirement -> {
                    SecurityRequirement withCsrf = new SecurityRequirement();
                    withCsrf.putAll(requirement);
                    return withCsrf.addList(CSRF_KEY);
                }).toList());
            }));
        };
    }
}
