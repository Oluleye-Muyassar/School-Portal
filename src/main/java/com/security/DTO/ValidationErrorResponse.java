package com.security.DTO;

import java.util.List;

public record ValidationErrorResponse(
        String message,
        List<String> errors,
        int status,
        String timestamp
) {
    public ValidationErrorResponse (List<String> errors) {
        this("validation failed", errors,400,java.time.LocalDateTime.now().toString());
    }
}
