package ua.carrental.repository;

import ua.carrental.exception.DuplicateIdentityException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Stream;

public class GenericRepository<T> {

    private static final Logger logger =
            LoggerFactory.getLogger(GenericRepository.class);

    private final Map<String, T> items = new LinkedHashMap<>();
    private final Class<T> type;
    private final IdentityExtractor<T> extractor;

    public GenericRepository(Class<T> type,
                             IdentityExtractor<T> extractor) {
        this.type = type;
        this.extractor = extractor;
    }

    public String identityOf(T item) {
        if (item == null) {
            logger.error("Item must not be null");
            throw new IllegalArgumentException("Item must not be null");
        }

        String identity = extractor.identityOf(item);

        if (identity == null || identity.isBlank()) {
            logger.error("Identity must not be blank");
            throw new IllegalArgumentException("Identity must not be blank");
        }

        return identity;
    }

    public synchronized void add(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            logger.warn("Duplicate {} rejected: {}",
                    type.getSimpleName(), identity);

            throw new DuplicateIdentityException(identity, type);
        }

        items.put(identity, item);

        logger.info("Added {}: {}", type.getSimpleName(), identity);
    }

    public synchronized boolean addIfAbsent(T item) {
        String identity = identityOf(item);

        if (items.containsKey(identity)) {
            logger.warn("Duplicate {} rejected: {}",
                    type.getSimpleName(), identity);
            return false;
        }

        items.put(identity, item);

        logger.info("Added {}: {}", type.getSimpleName(), identity);
        return true;
    }

    public synchronized void addAll(Collection<? extends T> items) {
        items.forEach(this::add);
    }

    public synchronized boolean replace(T item) {
        String identity = identityOf(item);

        if (!items.containsKey(identity)) {
            logger.warn("{} not found: {}",
                    type.getSimpleName(), identity);
            return false;
        }

        items.put(identity, item);

        logger.info("Replaced {}: {}",
                type.getSimpleName(), identity);

        return true;
    }

    public synchronized boolean removeByIdentity(String identity) {
        T removed = items.remove(identity);

        if (removed == null) {
            logger.warn("{} not found: {}",
                    type.getSimpleName(), identity);
            return false;
        }

        logger.info("Removed {}: {}",
                type.getSimpleName(), identity);

        return true;
    }

    public synchronized Optional<T> findByIdentity(String identity) {
        Optional<T> result = Optional.ofNullable(items.get(identity));

        if (result.isEmpty()) {
            logger.warn("{} not found: {}",
                    type.getSimpleName(), identity);
        } else {
            logger.info("Found {}: {}",
                    type.getSimpleName(), identity);
        }

        return result;
    }

    public synchronized List<T> findAll() {
        return List.copyOf(items.values());
    }

    public synchronized int size() {
        return items.size();
    }

    public Stream<T> stream() {
        return findAll().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        return findAllSorted(comparator, "custom comparator");
    }

    public List<T> findAllSorted(Comparator<T> comparator,
                                 String criterion) {

        List<T> result = stream()
                .sorted(comparator)
                .toList();

        logger.info("Sorted {} by {}: {} elements",
                type.getSimpleName(), criterion, result.size());

        return result;
    }

    public synchronized List<T> findAllSortedByIdentity(SortOrder order) {
        if (order == null) {
            logger.error("Sort order must not be null");

            throw new IllegalArgumentException(
                    "Sort order must not be null");
        }

        Comparator<String> comparator = Comparator.naturalOrder();

        if (order == SortOrder.DESC) {
            comparator = comparator.reversed();
        }

        List<T> result = items.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(comparator))
                .map(Map.Entry::getValue)
                .toList();

        logger.info("Sorted {} by identity {}: {} elements",
                type.getSimpleName(), order, result.size());

        return result;
    }
}