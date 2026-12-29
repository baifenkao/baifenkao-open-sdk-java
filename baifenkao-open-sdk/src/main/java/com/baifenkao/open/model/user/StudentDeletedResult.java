package com.baifenkao.open.model.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentDeletedResult {
    private final String userId;
    private final String externalUserId;

    @JsonCreator
    public StudentDeletedResult(@JsonProperty("userId") String userId,
                                @JsonProperty("externalUserId") String externalUserId) {
        this.userId = userId;
        this.externalUserId = externalUserId;
    }

    public String getUserId() {
        return userId;
    }

    public String getExternalUserId() {
        return externalUserId;
    }
}
