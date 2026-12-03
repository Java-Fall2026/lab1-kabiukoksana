package ua.carrental.api;

import java.util.List;

public record ApiError(
        int status,
        String message,
        List<FieldViolation> violations
) {
}