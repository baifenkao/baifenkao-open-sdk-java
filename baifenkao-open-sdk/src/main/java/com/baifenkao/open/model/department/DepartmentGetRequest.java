package com.baifenkao.open.model.department;

import java.util.Objects;

public final class DepartmentGetRequest {
    private final String externalDepartmentId;

    public DepartmentGetRequest(String externalDepartmentId) {
        this.externalDepartmentId = Objects.requireNonNull(externalDepartmentId, "externalDepartmentId");
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }
}
