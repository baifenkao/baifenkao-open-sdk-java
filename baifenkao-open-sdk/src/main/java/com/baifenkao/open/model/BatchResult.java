package com.baifenkao.open.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BatchResult<S, F> {
    private final List<S> succeeded;
    private final List<F> failed;

    @JsonCreator
    public BatchResult(@JsonProperty("succeeded") List<S> succeeded,
                       @JsonProperty("failed") List<F> failed) {
        this.succeeded = Collections.unmodifiableList(new ArrayList<>(succeeded));
        this.failed = Collections.unmodifiableList(new ArrayList<>(failed));
    }

    public List<S> getSucceeded() {
        return succeeded;
    }

    public List<F> getFailed() {
        return failed;
    }
}
