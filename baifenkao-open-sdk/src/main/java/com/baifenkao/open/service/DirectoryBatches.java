package com.baifenkao.open.service;

import com.baifenkao.open.model.BatchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Executes directory batches in input order and converts chunk indexes to input indexes. */
final class DirectoryBatches {
    private static final int MAX_BATCH_SIZE = 100;

    private DirectoryBatches() {
    }

    static <T, S, F> BatchResult<S, F> executeAll(List<T> items, Function<List<T>, BatchResult<S, F>> execute,
                                                BiFunction<S, Integer, S> offsetSuccess,
                                                BiFunction<F, Integer, F> offsetFailure) {
        List<T> input = new ArrayList<>(Objects.requireNonNull(items, "items"));
        List<S> succeeded = new ArrayList<>();
        List<F> failed = new ArrayList<>();
        int offset = 0;
        while (offset < input.size()) {
            int end = offset + Math.min(MAX_BATCH_SIZE, input.size() - offset);
            BatchResult<S, F> batch = execute.apply(input.subList(offset, end));
            for (S row : batch.getSucceeded()) {
                succeeded.add(offsetSuccess.apply(row, offset));
            }
            for (F row : batch.getFailed()) {
                failed.add(offsetFailure.apply(row, offset));
            }
            offset = end;
        }
        return new BatchResult<>(succeeded, failed);
    }
}
