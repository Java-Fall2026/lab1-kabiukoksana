package ua.carrental.model;

public enum CarStatus {
    AVAILABLE(true),
    RENTED(false),
    MAINTENANCE(false),
    RESERVED(false);

    private final boolean available;

    CarStatus(boolean available) {
        this.available = available;
    }

    public boolean isAvailable() {
        return available;
    }
}
