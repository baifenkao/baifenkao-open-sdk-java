package com.baifenkao.open.model.user;

import java.util.Objects;

public final class StudentDeleteRequest {
    private final String externalUserId;

    public StudentDeleteRequest(String externalUserId) {
        this.externalUserId = Objects.requireNonNull(externalUserId, "externalUserId");
    }

    public String getExternalUserId() {
        return externalUserId;
    }
}
