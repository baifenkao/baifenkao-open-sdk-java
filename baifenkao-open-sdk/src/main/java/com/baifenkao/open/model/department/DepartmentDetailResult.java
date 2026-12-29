package com.baifenkao.open.model.department;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class DepartmentDetailResult {
    private final Department department;

    @JsonCreator
    public DepartmentDetailResult(@JsonProperty("department") Department department) {
        this.department = department;
    }

    public Department getDepartment() {
        return department;
    }
}
