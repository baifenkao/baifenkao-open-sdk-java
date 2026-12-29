package com.baifenkao.open.model.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentDeletedRow {
    private final int index;
    private final String externalUserId;
    private final String userId;

    @JsonCreator
    public StudentDeletedRow(@JsonProperty("index") int index,
                             @JsonProperty("externalUserId") String externalUserId,
                             @JsonProperty("userId") String userId) {
        this.index = index;
        this.externalUserId = externalUserId;
        this.userId = userId;
    }

    public int getIndex() {
        return index;
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getUserId() {
        return userId;
    }
}
