package com.sendistudio.base.app.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.sendistudio.base.data.enums.SortDirectionEnum;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface SortParams {
    /** Default field to sort by when the query has none or an unknown one. */
    String defaultSortBy() default "";

    /** Direction used when the query has no sort_direction. */
    SortDirectionEnum defaultDirection() default SortDirectionEnum.ASC;

    /** API names a client may sort by; also listed as the enum of sort_by in OpenAPI. */
    String[] allowedFields() default {};
}
