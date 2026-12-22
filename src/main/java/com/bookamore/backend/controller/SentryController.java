package com.bookamore.backend.controller;

import com.bookamore.backend.annotation.No401Swgr;
import com.bookamore.backend.annotation.No404Swgr;
import com.bookamore.backend.dto.error.ErrorResponse;
import com.bookamore.backend.dto.sentry.SentryEventRequest;
import com.bookamore.backend.dto.sentry.SentryEventResponse;
import com.bookamore.backend.exception.UnprocessableRequestException;
import io.sentry.Sentry;
import io.sentry.SentryLevel;
import io.sentry.protocol.SentryId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@No401Swgr
@No404Swgr
@RestController
@RequestMapping("api/v1/sentry")
public class SentryController {

    private static final long FLUSH_TIMEOUT_MS = 2_000L;

    @PostMapping("/events")
    @Operation(
            summary = "Send a test event to Sentry",
            description = "Captures a Sentry event at the given log level. Delivery requires SENTRY_DSN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event was submitted to the Sentry SDK"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid request body"),
            @ApiResponse(responseCode = "422", description = "Unsupported log level")
    })
    public ResponseEntity<SentryEventResponse> sendEvent(@Validated @RequestBody SentryEventRequest request) {
        SentryLevel level = parseLevel(request.getLevel());
        String message = StringUtils.hasText(request.getMessage())
                ? request.getMessage()
                : "Test Sentry event at " + level + " from Bookamore backend";

        SentryId eventId = Sentry.captureMessage(message, level);
        Sentry.flush(FLUSH_TIMEOUT_MS);

        return ResponseEntity.ok(new SentryEventResponse(
                level.name(),
                message,
                eventId.toString(),
                Sentry.isEnabled()
        ));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String message = isMissingBody(ex) ? "Request body is required" : "Invalid request body";
        return reportBadRequest(ex, request, message);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleInvalidBody(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ObjectError> errors = Stream.concat(
                ex.getBindingResult().getFieldErrors().stream()
                        .sorted(Comparator.comparing(FieldError::getField)),
                ex.getBindingResult().getGlobalErrors().stream()
        ).toList();
        String message = errors.isEmpty()
                ? "Invalid request body"
                : errors.stream()
                .map(ObjectError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
        return reportBadRequest(ex, request, message);
    }

    private SentryLevel parseLevel(String rawLevel) {
        String normalized = rawLevel.trim().toUpperCase();
        if ("WARN".equals(normalized)) {
            normalized = SentryLevel.WARNING.name();
        }
        try {
            return SentryLevel.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new UnprocessableRequestException(
                    "Unsupported log level '" + rawLevel + "'. Allowed: DEBUG, INFO, WARNING (WARN), ERROR, FATAL."
            );
        }
    }

    private ErrorResponse reportBadRequest(Exception ex, HttpServletRequest request, String message) {
        Sentry.captureException(ex);
        Sentry.flush(FLUSH_TIMEOUT_MS);

        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build();
    }

    private boolean isMissingBody(HttpMessageNotReadableException ex) {
        String exceptionMessage = ex.getMessage();
        return exceptionMessage != null && exceptionMessage.startsWith("Required request body is missing");
    }
}
