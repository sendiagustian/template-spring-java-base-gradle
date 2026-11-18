package com.sendistudio.base.app.handlers;

import org.jspecify.annotations.Nullable;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.sendistudio.base.app.handlers.exceptions.BadRequestException;
import com.sendistudio.base.app.handlers.exceptions.ConflictException;
import com.sendistudio.base.app.handlers.exceptions.EmailServiceException;
import com.sendistudio.base.app.handlers.exceptions.ForbiddenException;
import com.sendistudio.base.app.handlers.exceptions.InternalServerException;
import com.sendistudio.base.app.handlers.exceptions.ResourceNotFoundException;
import com.sendistudio.base.app.handlers.exceptions.TooManyRequestsException;
import com.sendistudio.base.app.handlers.exceptions.UnprocessableEntityException;
import com.sendistudio.base.app.handlers.exceptions.ValidationFailedException;
import com.sendistudio.base.app.utils.TextUtil;
import com.sendistudio.base.data.enums.ErrorCodeEnum;
import com.sendistudio.base.data.responses.WebResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Turns exceptions into the standard envelope. Database and framework error text is logged, never returned:
 * the client receives a stable {@link ErrorCodeEnum} plus either the code's default message or the message a
 * service put in a custom exception.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<WebResponse> handleBadCredentials(BadCredentialsException ex) {
        return error(HttpStatus.UNAUTHORIZED, ErrorCodeEnum.AUTHENTICATION_FAILED);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<WebResponse> handleAuthException(AuthenticationException ex) {
        return error(HttpStatus.UNAUTHORIZED, ErrorCodeEnum.AUTHENTICATION_FAILED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<WebResponse> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return error(HttpStatus.FORBIDDEN, ErrorCodeEnum.FORBIDDEN);
    }

    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public ResponseEntity<WebResponse> handleInternalAuth(InternalAuthenticationServiceException ex) {
        if (ex.getCause() instanceof BadCredentialsException) {
            return error(HttpStatus.UNAUTHORIZED, ErrorCodeEnum.AUTHENTICATION_FAILED);
        }
        // anything else is a server problem, for example the database being down during login
        log.error("Authentication internal error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodeEnum.SERVER_ERROR);
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<WebResponse> handleTooManyRequests(TooManyRequestsException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, Long.toString(ex.getRetryAfterSeconds()))
                .body(WebResponse.error(ErrorCodeEnum.TOO_MANY_REQUESTS));
    }


    // duplicate key or foreign key violation
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<WebResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity error: {}", ex.getMostSpecificCause().getMessage());
        return error(HttpStatus.CONFLICT, ErrorCodeEnum.CONFLICT);
    }

    @ExceptionHandler(CannotGetJdbcConnectionException.class)
    public ResponseEntity<WebResponse> handleDbConnection(CannotGetJdbcConnectionException ex) {
        log.error("Database down: ", ex);
        return error(HttpStatus.SERVICE_UNAVAILABLE, ErrorCodeEnum.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<WebResponse> handleEmptyResult(EmptyResultDataAccessException ex) {
        log.warn("Data not found in database: {}", ex.getMessage());
        return error(HttpStatus.NOT_FOUND, ErrorCodeEnum.NOT_FOUND);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<WebResponse> handleGeneralDb(DataAccessException ex) {
        log.error("Database general error: ", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodeEnum.DATABASE);
    }


    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<WebResponse> handleConflict(ConflictException ex) {
        log.warn("Conflict: {}", ex.getMessage());
        return error(HttpStatus.CONFLICT, ErrorCodeEnum.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<WebResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ErrorCodeEnum.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<WebResponse> handleForbidden(ForbiddenException ex) {
        return error(HttpStatus.FORBIDDEN, ErrorCodeEnum.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<WebResponse> handleBadRequest(BadRequestException ex) {
        return error(HttpStatus.BAD_REQUEST, ErrorCodeEnum.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(UnprocessableEntityException.class)
    public ResponseEntity<WebResponse> handleUnprocessableEntity(UnprocessableEntityException ex) {
        return error(HttpStatus.UNPROCESSABLE_CONTENT, ErrorCodeEnum.UNPROCESSABLE, ex.getMessage());
    }

    @ExceptionHandler(InternalServerException.class)
    public ResponseEntity<WebResponse> handleInternalServer(InternalServerException ex) {
        log.error("Internal server error: {}", ex.getMessage());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodeEnum.SERVER_ERROR);
    }

    @ExceptionHandler(EmailServiceException.class)
    public ResponseEntity<WebResponse> handleEmailError(EmailServiceException ex) {
        log.error("Email service error: ", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodeEnum.EMAIL_SERVICE);
    }


    // Bean Validation on a @RequestBody or @ModelAttribute
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<WebResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            // a binding failure (e.g. an unknown enum value in a query parameter) carries a framework message
            String message = err.isBindingFailure() ? "has an invalid value" : messageOf(err.getDefaultMessage());
            errors.computeIfAbsent(toFieldName(err.getField()), key -> new ArrayList<>()).add(message);
        }
        return validationResponse(errors);
    }

    // Bean Validation on a @PathVariable or @RequestParam
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<WebResponse> handleMethodValidation(HandlerMethodValidationException ex) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(result -> {
            String parameterName = result.getMethodParameter().getParameterName();
            String name = parameterName == null ? "parameter" : toFieldName(parameterName);
            result.getResolvableErrors().forEach(err -> errors.computeIfAbsent(name, key -> new ArrayList<>())
                    .add(messageOf(err.getDefaultMessage())));
        });
        return validationResponse(errors);
    }

    @ExceptionHandler(ValidationFailedException.class)
    public ResponseEntity<WebResponse> handleValidationFailed(ValidationFailedException ex) {
        return validationResponse(ex.getErrors());
    }

    // invalid JSON, or a field the request type does not declare (mass assignment attempt)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<WebResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.debug("Unreadable request body: {}", ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, ErrorCodeEnum.MALFORMED_BODY);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<WebResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, ErrorCodeEnum.INVALID_PARAMETER,
                "Invalid value for parameter '" + ex.getName() + "'.");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<WebResponse> handleMissingParams(MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, ErrorCodeEnum.MISSING_PARAMETER,
                "Parameter '" + ex.getParameterName() + "' is required.");
    }


    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<WebResponse> handleNotFound(NoHandlerFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ErrorCodeEnum.ENDPOINT_NOT_FOUND);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<WebResponse> handleNoResourceFound(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ErrorCodeEnum.ENDPOINT_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<WebResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, ErrorCodeEnum.METHOD_NOT_ALLOWED,
                "Method " + ex.getMethod() + " not allowed.");
    }

    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<WebResponse> handleTimeout(SocketTimeoutException ex) {
        return error(HttpStatus.REQUEST_TIMEOUT, ErrorCodeEnum.REQUEST_TIMEOUT);
    }


    // Client disconnected before the response was fully written (e.g. a closed browser tab while Scalar was
    // streaming). There is nothing to write back, so return null.
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public @Nullable ResponseEntity<WebResponse> handleAsyncNotUsable(AsyncRequestNotUsableException ex) {
        log.debug("Client disconnected mid-response: {}", ex.getMessage());
        return null;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<WebResponse> handleGlobal(Exception ex) {
        log.error("Unhandled exception: ", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodeEnum.SERVER_ERROR);
    }


    private ResponseEntity<WebResponse> error(HttpStatus status, ErrorCodeEnum code) {
        return ResponseEntity.status(status).body(WebResponse.error(code));
    }

    private ResponseEntity<WebResponse> error(HttpStatus status, ErrorCodeEnum code, @Nullable String message) {
        String text = message == null || message.isBlank() ? code.getDefaultMessage() : message;
        return ResponseEntity.status(status).body(WebResponse.error(code, text));
    }

    private ResponseEntity<WebResponse> validationResponse(Map<String, List<String>> errors) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(WebResponse.validationFailed(errors));
    }

    private String messageOf(@Nullable String constraintMessage) {
        return constraintMessage == null ? "is invalid" : constraintMessage;
    }

    // items[0].unitPrice -> items.0.unit_price, matching the snake_case JSON names
    private String toFieldName(String field) {
        return TextUtil.toSnakeCase(field.replaceAll("\\[([^\\]]+)\\]", ".$1"));
    }
}
