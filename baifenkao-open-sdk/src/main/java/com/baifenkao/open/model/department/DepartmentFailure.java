package com.baifenkao.open.model.department;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class DepartmentFailure {
    private final int index;
    private final String externalDepartmentId;
    private final String code;
    private final String message;

    @JsonCreator
    public DepartmentFailure(@JsonProperty("index") int index,
                             @JsonProperty("externalDepartmentId") String externalDepartmentId,
                             @JsonProperty("code") String code,
                             @JsonProperty("message") String message) {
        this.index = index;
        this.externalDepartmentId = externalDepartmentId;
        this.code = code;
        this.message = message;
    }

    public int getIndex() {
        return index;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
