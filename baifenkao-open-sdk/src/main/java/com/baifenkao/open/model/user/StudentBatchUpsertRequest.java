package com.baifenkao.open.model.user;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class StudentBatchUpsertRequest {
    private final List<StudentUpsertRequest> items;

    public StudentBatchUpsertRequest(List<StudentUpsertRequest> items) {
        this.items = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(items, "items")));
    }

    public List<StudentUpsertRequest> getItems() {
        return items;
    }
}
