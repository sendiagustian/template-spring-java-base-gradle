package com.sendistudio.base.app.resolvers;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.sendistudio.base.app.annotations.SortParams;
import com.sendistudio.base.app.handlers.exceptions.BadRequestException;
import com.sendistudio.base.data.enums.SortDirectionEnum;
import com.sendistudio.base.data.models.SortingModel;

/*
 * Resolves a @SortParams SortingModel from ?sort_by=&sort_direction=. A sort_by outside allowedFields falls back
 * to the default; the service still maps the API name to an entity property through PageUtil.
 */
@Component
public class SortParamsResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(SortingModel.class)
                && parameter.hasParameterAnnotation(SortParams.class);
    }

    @Override
    public @NonNull Object resolveArgument(MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) {

        SortParams sortParams = parameter.getParameterAnnotation(SortParams.class);
        String defaultSortBy = "";
        SortDirectionEnum defaultDirection = SortDirectionEnum.ASC;
        String[] allowedFields = new String[0];

        if (sortParams != null) {
            defaultSortBy = sortParams.defaultSortBy();
            defaultDirection = sortParams.defaultDirection();
            allowedFields = sortParams.allowedFields();
        }

        String sortBy = webRequest.getParameter("sort_by");
        String sortDirection = webRequest.getParameter("sort_direction");

        if (sortBy == null || sortBy.isBlank()
                || (allowedFields.length > 0 && !Arrays.asList(allowedFields).contains(sortBy))) {
            sortBy = defaultSortBy;
        }

        SortDirectionEnum direction = defaultDirection;
        if (sortDirection != null && !sortDirection.isBlank()) {
            SortDirectionEnum requested = SortDirectionEnum.parseLenient(sortDirection);
            if (requested == null) {
                throw new BadRequestException("sort_direction must be one of: asc, desc.");
            }
            direction = requested;
        }

        return new SortingModel(sortBy, direction);
    }
}
