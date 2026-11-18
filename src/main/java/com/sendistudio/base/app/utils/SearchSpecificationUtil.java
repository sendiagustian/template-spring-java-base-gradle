package com.sendistudio.base.app.utils;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.criteria.Predicate;

/** Case-insensitive "contains" search over several text properties; LIKE wildcards in the text are plain text. */
public final class SearchSpecificationUtil {

    private static final char ESCAPE = '\\';

    private SearchSpecificationUtil() {
    }

    public static <T> Specification<T> containsAny(@Nullable String search, String... properties) {
        if (search == null || search.isBlank()) {
            return Specification.unrestricted();
        }
        String pattern = "%" + search.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return (root, query, cb) -> {
            Predicate[] any = new Predicate[properties.length];
            for (int i = 0; i < properties.length; i++) {
                any[i] = cb.like(cb.lower(root.get(properties[i])), pattern, ESCAPE);
            }
            return cb.or(any);
        };
    }
}
