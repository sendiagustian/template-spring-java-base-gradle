package com.sendistudio.base.app.configs;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.sendistudio.base.app.converters.ValueEnumConverterFactory;
import com.sendistudio.base.app.interceptors.RateLimitInterceptor;
import com.sendistudio.base.app.resolvers.PageParamsResolver;
import com.sendistudio.base.app.resolvers.SortParamsResolver;

import lombok.RequiredArgsConstructor;

/*
 * CORS is configured in SecurityConfig, not here, so preflight requests are answered before authentication.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    private final PageParamsResolver pageParamsResolver;
    private final SortParamsResolver sortParamsResolver;
    private final RateLimitInterceptor rateLimitInterceptor;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new ValueEnumConverterFactory());
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(pageParamsResolver);
        resolvers.add(sortParamsResolver);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor);
    }
}
