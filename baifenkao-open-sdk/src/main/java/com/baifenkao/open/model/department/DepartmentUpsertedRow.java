package com.baifenkao.open.model.department;

import com.baifenkao.open.model.DirectoryWriteAction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class DepartmentUpsertedRow {
    private final int index;
    private final DirectoryWriteAction action;
    private final String externalDepartmentId;
    private final String departmentId;

    @JsonCreator
    public DepartmentUpsertedRow(@JsonProperty("index") int index,
                                 @JsonProperty("action") DirectoryWriteAction action,
                                 @JsonProperty("externalDepartmentId") String externalDepartmentId,
                                 @JsonProperty("departmentId") String departmentId) {
        this.index = index;
        this.action = action;
        this.externalDepartmentId = externalDepartmentId;
        this.departmentId = departmentId;
    }

    public int getIndex() {
        return index;
    }

    public DirectoryWriteAction getAction() {
        return action;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public String getDepartmentId() {
        return departmentId;
    }
}
