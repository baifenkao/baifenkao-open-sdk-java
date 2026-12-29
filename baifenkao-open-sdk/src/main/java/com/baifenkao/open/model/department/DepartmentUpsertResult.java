package com.baifenkao.open.model.department;

import com.baifenkao.open.model.DirectoryWriteAction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class DepartmentUpsertResult {
    private final DirectoryWriteAction action;
    private final Department department;

    @JsonCreator
    public DepartmentUpsertResult(@JsonProperty("action") DirectoryWriteAction action,
                                  @JsonProperty("department") Department department) {
        this.action = action;
        this.department = department;
    }

    public DirectoryWriteAction getAction() {
        return action;
    }

    public Department getDepartment() {
        return department;
    }
}
