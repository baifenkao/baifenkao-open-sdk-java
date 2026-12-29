package com.baifenkao.open.model.department;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class Department {
    private final String departmentId;
    private final String externalDepartmentId;
    private final String name;
    private final String parentDepartmentId;
    private final String parentExternalDepartmentId;
    private final String createdAt;
    private final String updatedAt;

    @JsonCreator
    public Department(@JsonProperty("departmentId") String departmentId,
                      @JsonProperty("externalDepartmentId") String externalDepartmentId,
                      @JsonProperty("name") String name,
                      @JsonProperty("parentDepartmentId") String parentDepartmentId,
                      @JsonProperty("parentExternalDepartmentId") String parentExternalDepartmentId,
                      @JsonProperty("createdAt") String createdAt,
                      @JsonProperty("updatedAt") String updatedAt) {
        this.departmentId = departmentId;
        this.externalDepartmentId = externalDepartmentId;
        this.name = name;
        this.parentDepartmentId = parentDepartmentId;
        this.parentExternalDepartmentId = parentExternalDepartmentId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public String getName() {
        return name;
    }

    public String getParentDepartmentId() {
        return parentDepartmentId;
    }

    public String getParentExternalDepartmentId() {
        return parentExternalDepartmentId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
