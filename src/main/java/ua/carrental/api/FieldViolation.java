package ua.carrental.api;

public record FieldViolation(
        String field,
        String message
) {
}