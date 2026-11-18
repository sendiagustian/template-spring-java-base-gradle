package com.sendistudio.base.app.utils;

import java.util.Map;

import org.springframework.data.core.TypedPropertyPath;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.sendistudio.base.data.enums.SortDirectionEnum;
import com.sendistudio.base.data.models.PagingModel;
import com.sendistudio.base.data.models.SortingModel;

public final class PageUtil {

    private PageUtil() {
    }

    /**
     * Builds a Pageable from the resolved paging and sorting params. {@code sortableFields} maps an allow-listed API
     * name (snake_case) to a type-safe entity property ({@code NoteEntity::getTitle}); anything else falls back to
     * {@code fallback}. A mapped {@code id} is appended as a tie-break so paging is stable. A client value never
     * reaches a query directly.
     */
    public static <T> Pageable toPageable(PagingModel paging, SortingModel sorting,
            Map<String, TypedPropertyPath<T, ?>> sortableFields, Sort fallback) {
        Sort sort = fallback;
        TypedPropertyPath<T, ?> property = sorting.isActive() ? sortableFields.get(sorting.sortBy()) : null;
        if (property != null) {
            Sort.Direction direction = sorting.direction() == SortDirectionEnum.DESC
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            sort = Sort.by(direction, property);
            TypedPropertyPath<T, ?> idProperty = sortableFields.get("id");
            if (idProperty != null && !idProperty.toDotPath().equals(property.toDotPath())) {
                sort = sort.and(Sort.by(direction, idProperty));
            }
        }
        return PageRequest.of(paging.currentPage() - 1, paging.size(), sort);
    }

    /** Copies the totals of a fetched page into the paging metadata returned to the client. */
    public static PagingModel toMeta(PagingModel paging, Page<?> page) {
        return new PagingModel(paging.size(), page.getTotalElements(), paging.currentPage(),
                page.getTotalPages());
    }
}
