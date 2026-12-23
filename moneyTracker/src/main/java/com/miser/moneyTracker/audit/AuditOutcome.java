package com.miser.moneyTracker.audit;

import com.miser.moneyTracker.exception.ConflictException;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.parser.StatementParseException;
import com.miser.moneyTracker.parser.StatementPasswordException;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

/** How an audited call ended. The lower-case name is the metric tag and log value. */
public enum AuditOutcome {
    /** Done. */
    SUCCESS,
    /** Not the caller's resource, or it doesn't exist (a 404 or 403). */
    DENIED,
    /** Invalid input or an unreadable statement (a 4xx). */
    REJECTED,
    /** Clashes with existing data (a 409). */
    CONFLICT,
    /** Failed unexpectedly (a 5xx). */
    ERROR;

    public String tag() {
        return name().toLowerCase(Locale.ENGLISH);
    }

    public static AuditOutcome of(Throwable error) {
        if (error instanceof ResourceNotFoundException || error instanceof AccessDeniedException) return DENIED;
        if (error instanceof ConflictException || error instanceof DataIntegrityViolationException) return CONFLICT;
        if (error instanceof IllegalArgumentException || error instanceof ConstraintViolationException
                || error instanceof StatementParseException || error instanceof StatementPasswordException) {
            return REJECTED;
        }
        if (error instanceof ResponseStatusException status) {
            int code = status.getStatusCode().value();
            if (code == 403 || code == 404) return DENIED;
            if (code == 409) return CONFLICT;
            if (code >= 400 && code < 500) return REJECTED;
        }
        return ERROR;
    }
}
