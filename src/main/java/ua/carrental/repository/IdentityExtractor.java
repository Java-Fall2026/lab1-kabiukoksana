package ua.carrental.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}
