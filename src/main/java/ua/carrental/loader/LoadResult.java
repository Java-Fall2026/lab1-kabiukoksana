package ua.carrental.loader;

import java.util.List;

public record LoadResult(
        int readCount,
        int addedCount,
        List<RejectedRecord> rejected
) {
    public LoadResult {
        rejected = List.copyOf(rejected);
    }

    public long rejectedCount() {
        return rejected.stream()
                .map(RejectedRecord::recordNumber)
                .distinct()
                .count();
    }
}