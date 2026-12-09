package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ApiError(int status, String error, String message,
                       List<FieldErrorDetail> details, String timestamp, String path) {

    public static ApiError of(HttpStatus status, String error, String message,
                              List<FieldErrorDetail> details, String path) {
        return new ApiError(status.value(), error, message,
                details == null ? List.of() : details,
                Instant.now().toString(), path);
    }
}
