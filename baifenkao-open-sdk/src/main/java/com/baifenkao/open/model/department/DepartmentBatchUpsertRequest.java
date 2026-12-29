package com.baifenkao.open.model.department;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class DepartmentBatchUpsertRequest {
    private final List<DepartmentUpsertRequest> items;

    public DepartmentBatchUpsertRequest(List<DepartmentUpsertRequest> items) {
        this.items = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(items, "items")));
    }

    public List<DepartmentUpsertRequest> getItems() {
        return items;
    }
}
