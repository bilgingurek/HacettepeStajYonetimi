package com.pluribus.iwms.common.audit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    /**
     * The type of action being performed (e.g., CREATE_FAQ, LOGIN, DELETE_ANNOUNCEMENT)
     */
    String actionType();

    /**
     * The entity being acted upon (e.g., FAQ, USER, ANNOUNCEMENT)
     */
    String targetEntity() default "";
}
