package ua.carrental.api;

import java.util.List;

public class ApiException extends RuntimeException {

    private final int status;
    private final List<FieldViolation> violations;

    public ApiException(int status, String message) {
        this(status, message, List.of());
    }

    public ApiException(int status, String message,
                        List<FieldViolation> violations) {

        super(message);
        this.status = status;
        this.violations = List.copyOf(violations);
    }

    public int getStatus() {
        return status;
    }

    public List<FieldViolation> getViolations() {
        return violations;
    }
}