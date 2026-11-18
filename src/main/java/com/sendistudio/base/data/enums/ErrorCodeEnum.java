package com.sendistudio.base.data.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.sendistudio.base.app.converters.ValueEnum;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Stable machine-readable error codes sent in the {@code code} field of the response envelope.
 * Clients branch on the code; {@code message} is for display only.
 */
@RequiredArgsConstructor
public enum ErrorCodeEnum implements ValueEnum {
    /** One or more request fields failed validation; details are in {@code errors}. */
    VALIDATION_FAILED("validation_failed", "The given data was invalid."),
    /** The request is not acceptable for a business reason. */
    BAD_REQUEST("bad_request", "Bad request."),
    /** The body is not valid JSON or contains a field the endpoint does not accept. */
    MALFORMED_BODY("malformed_body", "Malformed request body or unknown field."),
    /** A path variable or query parameter has the wrong type. */
    INVALID_PARAMETER("invalid_parameter", "Invalid parameter."),
    /** A required query parameter is missing. */
    MISSING_PARAMETER("missing_parameter", "Missing required parameter."),
    /** No valid credentials were sent. */
    UNAUTHENTICATED("unauthenticated", "Authentication required: invalid or missing token."),
    /** Credentials were sent but rejected. */
    AUTHENTICATION_FAILED("authentication_failed", "Authentication failed."),
    /** The caller is authenticated but not allowed to perform the action. */
    FORBIDDEN("forbidden", "Access denied."),
    /** A state-changing request without a valid CSRF token. */
    CSRF_INVALID("csrf_invalid", "Missing or invalid CSRF token."),
    /** The resource does not exist or does not belong to the caller. */
    NOT_FOUND("not_found", "The requested data was not found."),
    /** No endpoint matches the path. */
    ENDPOINT_NOT_FOUND("endpoint_not_found", "Endpoint not found."),
    /** The HTTP method is not supported by the endpoint. */
    METHOD_NOT_ALLOWED("method_not_allowed", "Method not allowed."),
    /** The change conflicts with existing data, e.g. a duplicate unique value. */
    CONFLICT("conflict", "The data conflicts with existing data."),
    /** The request is well formed but cannot be processed. */
    UNPROCESSABLE("unprocessable", "The request cannot be processed."),
    /** Too many requests in the current window; retry after the Retry-After header. */
    TOO_MANY_REQUESTS("too_many_requests", "Too many requests. Please retry later."),
    /** A database error the client cannot fix. */
    DATABASE("database", "Database processing error."),
    /** A dependency such as the database is unreachable. */
    SERVICE_UNAVAILABLE("service_unavailable", "Service temporarily unavailable. Please try again later."),
    /** The request took too long. */
    REQUEST_TIMEOUT("request_timeout", "Request timed out."),
    /** The email service failed. */
    EMAIL_SERVICE("email_service", "Email service error."),
    /** An unexpected server error. */
    SERVER_ERROR("server_error", "Internal server error. Please contact the administrator.");

    private final String value;

    @Getter
    private final String defaultMessage;

    @Override
    public String value() {
        return value;
    }

    @JsonCreator
    public static ErrorCodeEnum fromValue(String value) {
        return ValueEnum.fromValue(ErrorCodeEnum.class, value);
    }
}
