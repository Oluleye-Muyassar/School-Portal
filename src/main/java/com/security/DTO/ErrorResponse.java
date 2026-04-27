package com.security.DTO;

public record ErrorResponse(
        String message,
        int status,
        String timeStamp
) {
    public ErrorResponse(String message,int status) {
        this(message,status,java.time.LocalDateTime.now().toString());
    }
}
