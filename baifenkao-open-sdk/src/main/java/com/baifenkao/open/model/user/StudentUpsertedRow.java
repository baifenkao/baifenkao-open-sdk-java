package com.baifenkao.open.model.user;

import com.baifenkao.open.model.DirectoryWriteAction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentUpsertedRow {
    private final int index;
    private final DirectoryWriteAction action;
    private final String externalUserId;
    private final String userId;

    @JsonCreator
    public StudentUpsertedRow(@JsonProperty("index") int index,
                              @JsonProperty("action") DirectoryWriteAction action,
                              @JsonProperty("externalUserId") String externalUserId,
                              @JsonProperty("userId") String userId) {
        this.index = index;
        this.action = action;
        this.externalUserId = externalUserId;
        this.userId = userId;
    }

    public int getIndex() {
        return index;
    }

    public DirectoryWriteAction getAction() {
        return action;
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getUserId() {
        return userId;
    }
}
