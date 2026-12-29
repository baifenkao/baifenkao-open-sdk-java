package com.baifenkao.open.model.department;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class DepartmentDeletedResult {
    private final String departmentId;
    private final String externalDepartmentId;

    @JsonCreator
    public DepartmentDeletedResult(@JsonProperty("departmentId") String departmentId,
                                   @JsonProperty("externalDepartmentId") String externalDepartmentId) {
        this.departmentId = departmentId;
        this.externalDepartmentId = externalDepartmentId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }
}
