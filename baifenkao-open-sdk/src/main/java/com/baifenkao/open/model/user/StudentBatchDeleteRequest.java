package com.baifenkao.open.model.user;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class StudentBatchDeleteRequest {
    private final List<String> externalUserIds;

    public StudentBatchDeleteRequest(List<String> externalUserIds) {
        this.externalUserIds = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(externalUserIds, "externalUserIds")));
    }

    public List<String> getExternalUserIds() {
        return externalUserIds;
    }
}
