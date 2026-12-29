package com.baifenkao.open.model.user;

import java.util.Objects;

public final class StudentGetRequest {
    private final String externalUserId;

    public StudentGetRequest(String externalUserId) {
        this.externalUserId = Objects.requireNonNull(externalUserId, "externalUserId");
    }

    public String getExternalUserId() {
        return externalUserId;
    }
}
