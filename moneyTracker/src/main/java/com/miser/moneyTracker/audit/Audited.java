package com.miser.moneyTracker.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a service method that changes or exports a user's data. {@link AuditAspect}
 * writes one audit log event per call and counts it in {@code miser.audit.events}.
 *
 * <p>An event records what was done, by which internal user id, to which
 * resource id, and the outcome. It never records request bodies, amounts,
 * descriptions or emails.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {

    /** Stable action name, {@code <resource>.<verb>}, e.g. {@code account.update}. Used as a metric tag. */
    String value();

    /**
     * Name of the method parameter that holds the resource id. When there is no
     * such parameter, the id of the returned object (its {@code id()} or
     * {@code getId()}) is used, so creates are audited with the new id.
     */
    String resourceId() default "id";
}
