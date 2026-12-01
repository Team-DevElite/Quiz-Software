package com.DevElite.Quiz.web.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Documentation-only model for Spring Boot's default JSON error attributes.
 * The framework continues to produce error responses; this record is never
 * returned by a controller or used to change exception handling.
 */
@Schema(description = "Spring Boot error response. Message, trace and validation errors depend on error inclusion settings.")
public record SpringErrorResponse(
        @Schema(description = "Time of the error", requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime timestamp,
        @Schema(description = "HTTP status code", example = "404", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer status,
        @Schema(description = "HTTP reason phrase", example = "Not Found", requiredMode = Schema.RequiredMode.REQUIRED)
        String error,
        @Schema(description = "Error detail, when included by server configuration")
        String message,
        @Schema(description = "Requested path", example = "/api/quizzes/999999", requiredMode = Schema.RequiredMode.REQUIRED)
        String path,
        @Schema(description = "Stack trace, when enabled by server configuration")
        String trace,
        @Schema(description = "Binding or validation errors, when enabled by server configuration")
        List<Map<String, Object>> errors
) {
}
