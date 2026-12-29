package com.baifenkao.open.model.department;

import java.util.Objects;

public final class DepartmentDeleteRequest {
    private final String externalDepartmentId;

    public DepartmentDeleteRequest(String externalDepartmentId) {
        this.externalDepartmentId = Objects.requireNonNull(externalDepartmentId, "externalDepartmentId");
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }
}
