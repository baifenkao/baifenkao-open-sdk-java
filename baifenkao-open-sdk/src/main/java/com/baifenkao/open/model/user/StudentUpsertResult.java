package com.baifenkao.open.model.user;

import com.baifenkao.open.model.DirectoryWriteAction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentUpsertResult {
    private final DirectoryWriteAction action;
    private final Student user;

    @JsonCreator
    public StudentUpsertResult(@JsonProperty("action") DirectoryWriteAction action,
                               @JsonProperty("user") Student user) {
        this.action = action;
        this.user = user;
    }

    public DirectoryWriteAction getAction() {
        return action;
    }

    public Student getUser() {
        return user;
    }
}
