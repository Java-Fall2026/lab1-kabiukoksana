package ua.carrental.loader;

public record RejectedRecord(
        int recordNumber,
        String field,
        String message
) {
}