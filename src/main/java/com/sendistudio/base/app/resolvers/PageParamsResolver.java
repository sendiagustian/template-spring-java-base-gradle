package com.sendistudio.base.app.resolvers;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.sendistudio.base.app.annotations.PageParams;
import com.sendistudio.base.data.models.PagingModel;

/*
 * Resolves a @PageParams PagingModel from ?page=&per_page=. Invalid values fall back to the defaults and
 * per_page is capped at maxSize, so a client can never request an unbounded page.
 */
@Component
public class PageParamsResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(PagingModel.class)
                && parameter.hasParameterAnnotation(PageParams.class);
    }

    @Override
    public @NonNull Object resolveArgument(MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) {

        PageParams pageParams = parameter.getParameterAnnotation(PageParams.class);
        int page = 1;
        int size = 10;
        int maxSize = 100;
        if (pageParams != null) {
            page = pageParams.defaultPage();
            size = pageParams.defaultSize();
            maxSize = pageParams.maxSize();
        }

        Integer requestedPage = parse(webRequest.getParameter("page"));
        if (requestedPage != null) {
            page = Math.max(1, requestedPage);
        }

        Integer requestedSize = parse(webRequest.getParameter("per_page"));
        if (requestedSize != null) {
            size = Math.clamp(requestedSize, 1, maxSize);
        }

        // totals are filled after the query
        return PagingModel.request(size, page);
    }

    private @Nullable Integer parse(@Nullable String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
