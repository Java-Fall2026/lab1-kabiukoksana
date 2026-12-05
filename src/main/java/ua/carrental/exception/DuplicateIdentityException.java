
package ua.carrental.exception;

public class DuplicateIdentityException extends IllegalStateException {

    public DuplicateIdentityException(String identity, Class<?> type) {
        super("Duplicate identity: " + identity +
                " for type " + type.getSimpleName());
    }
}