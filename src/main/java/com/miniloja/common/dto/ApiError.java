package com.miniloja.common.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Formato único de erro (qualquer 4xx/5xx). */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fields
) {

    public record FieldError(String field, String message) {
    }

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, List.of());
    }

    public static ApiError of(int status, String error, String message, String path, List<FieldError> fields) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, fields);
    }
}
