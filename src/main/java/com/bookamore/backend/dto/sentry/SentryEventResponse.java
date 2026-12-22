package com.bookamore.backend.dto.sentry;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Result of submitting a Sentry event")
public class SentryEventResponse {
    @Schema(example = "ERROR")
    private String level;
    @Schema(example = "Manual test event")
    private String message;
    @Schema(example = "a1b2c3d4e5f64a7b8c9d0e1f2a3b4c5d", description = "Sentry event id. Empty when the SDK is disabled.")
    private String eventId;
    @Schema(description = "Whether the Sentry SDK is enabled (DSN configured)")
    private boolean enabled;
}
