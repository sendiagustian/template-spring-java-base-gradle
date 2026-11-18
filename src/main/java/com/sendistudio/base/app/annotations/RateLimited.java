package com.sendistudio.base.app.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Limits how often one caller may hit an endpoint: at most {@link #requests()} calls per
 * {@link #windowSeconds()}. The caller is the authenticated user id, or the client address for anonymous calls.
 * Each endpoint has its own counter. On a method it overrides one on the controller class.
 */
@Documented
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {

    int requests();

    long windowSeconds() default 60;
}
