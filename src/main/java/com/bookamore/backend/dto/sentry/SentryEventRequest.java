package com.bookamore.backend.dto.sentry;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SentryEventRequest {
    @NotBlank(message = "The log level cannot be blank.")
    @Schema(example = "ERROR", description = "Sentry log level: DEBUG, INFO, WARNING (or WARN), ERROR, FATAL")
    private String level;

    @Schema(example = "Manual test event", description = "Optional event message. A default message is used when omitted.")
    private String message;
}
