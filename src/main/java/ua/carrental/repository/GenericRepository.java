package ua.carrental.repository;

import ua.carrental.exception.DuplicateIdentityException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GenericRepository<T> {

    private static final Logger log =
            LoggerFactory.getLogger(GenericRepository.class);

    private final Class<T> type;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        this.type = type;
        this.extractor = extractor;
    }

    private String getIdentity(T item) {
        if (item == null) {
            log.error("Item must not be null");
            throw new IllegalArgumentException("Item must not be null");
        }

        String identity = extractor.identityOf(item);

        if (identity == null || identity.isBlank()) {
            log.error("Identity must not be blank");
            throw new IllegalArgumentException("Identity must not be blank");
        }

        return identity;
    }

    public void add(T item) {
        String identity = getIdentity(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate {} rejected: {}", type.getSimpleName(), identity);
            throw new DuplicateIdentityException(identity, type);
        }

        items.put(identity, item);
        log.info("Added {}: {}", type.getSimpleName(), identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = getIdentity(item);

        if (items.containsKey(identity)) {
            log.warn("Duplicate {} rejected: {}", type.getSimpleName(), identity);
            return false;
        }

        items.put(identity, item);
        log.info("Added {}: {}", type.getSimpleName(), identity);
        return true;
    }

    public void addAll(Collection<? extends T> items) {
        for (T item : items) {
            add(item);
        }
    }

    public boolean removeByIdentity(String identity) {
        if (items.remove(identity) != null) {
            log.info("Removed {}: {}", type.getSimpleName(), identity);
            return true;
        }

        log.warn("{} not found: {}", type.getSimpleName(), identity);
        return false;
    }

    public Optional<T> findByIdentity(String identity) {
        T item = items.get(identity);

        if (item == null) {
            log.warn("{} not found: {}", type.getSimpleName(), identity);
        } else {
            log.info("Found {}: {}", type.getSimpleName(), identity);
        }

        return Optional.ofNullable(item);
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public int size() {
        return items.size();
    }
}