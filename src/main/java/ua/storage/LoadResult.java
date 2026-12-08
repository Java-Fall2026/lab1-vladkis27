package ua.storage;

import java.util.List;

public record LoadResult(int readCount, int addedCount, List<RejectedRecord> rejected) {
    public LoadResult {
        rejected = rejected != null ? List.copyOf(rejected) : List.of();
    }
}