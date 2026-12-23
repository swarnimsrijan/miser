package com.miser.moneyTracker.audit;

import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.service.CurrentUserService;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * Writes the audit trail for {@link Audited} methods: one event on the
 * {@code miser.audit} logger per call (INFO on success, WARN otherwise), plus
 * the {@code miser.audit.events} counter. Runs outside the transaction, so a
 * failed commit is recorded as an error.
 *
 * <p>Events carry the action, the outcome, the internal user id, the resource
 * id and the duration. They never carry arguments, so passwords, amounts,
 * descriptions and emails can't leak into the trail.
 */
@Aspect
@Component
// Just inside Spring's ExposeInvocationInterceptor (which must stay first), outside @Transactional.
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
@RequiredArgsConstructor
public class AuditAspect {

    static final Logger AUDIT = LoggerFactory.getLogger("miser.audit");

    private final CurrentUserService currentUser;
    private final MiserMetrics metrics;

    @Around("@annotation(com.miser.moneyTracker.audit.Audited)")
    public Object audit(ProceedingJoinPoint call) throws Throwable {
        Audited audited = ((MethodSignature) call.getSignature()).getMethod().getAnnotation(Audited.class);
        Long userId = userId();
        long started = System.nanoTime();
        try {
            Object result = call.proceed();
            record(audited.value(), AuditOutcome.SUCCESS, userId, resourceId(call, audited, result), started, null);
            return result;
        } catch (Throwable error) {
            record(audited.value(), AuditOutcome.of(error), userId, resourceId(call, audited, null), started, error);
            throw error;
        }
    }

    private void record(String action, AuditOutcome outcome, Long userId, Object resourceId, long started,
                        Throwable error) {
        long durationMs = (System.nanoTime() - started) / 1_000_000;
        metrics.auditEvent(action, outcome.tag());
        AUDIT.atLevel(outcome == AuditOutcome.SUCCESS ? Level.INFO : Level.WARN)
                .addKeyValue("audit.action", action)
                .addKeyValue("audit.outcome", outcome.tag())
                .addKeyValue("audit.user_id", userId)
                .addKeyValue("audit.resource_id", resourceId)
                .log("audit action={} outcome={} userId={} resourceId={} durationMs={}{}", action, outcome.tag(),
                        userId, resourceId, durationMs, error == null ? "" : " error=" + error.getClass().getSimpleName());
    }

    /** The caller's internal id, read before the call (a deleted user can't be looked up after). */
    private Long userId() {
        try {
            return currentUser.getCurrentUserId();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Object resourceId(ProceedingJoinPoint call, Audited audited, Object result) {
        MethodSignature signature = (MethodSignature) call.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = call.getArgs();
        if (names != null) {
            for (int i = 0; i < names.length; i++) {
                if (names[i].equals(audited.resourceId())) return safe(args[i]);
            }
        }
        return result == null ? null : idOf(result);
    }

    private static Object idOf(Object result) {
        for (String accessor : new String[]{"id", "getId"}) {
            try {
                Method method = result.getClass().getMethod(accessor);
                return safe(method.invoke(result));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // no id on this result
            }
        }
        return null;
    }

    /** Ids are numbers or short slugs; anything else is dropped rather than logged. */
    private static Object safe(Object id) {
        if (id instanceof Number) return id;
        if (id instanceof String text && text.matches("[A-Za-z0-9:_.-]{1,80}")) return text;
        return null;
    }
}
