package com.baifenkao.open.model.user;

import com.baifenkao.open.model.StudentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class StudentListRequest {
    private final Integer pageNumber;
    private final Integer pageSize;
    private final String externalDepartmentId;
    private final StudentStatus status;

    private StudentListRequest(Builder builder) {
        this.pageNumber = builder.pageNumber;
        this.pageSize = builder.pageSize;
        this.externalDepartmentId = builder.externalDepartmentId;
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Integer getPageNumber() {
        return pageNumber;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public static final class Builder {
        private Integer pageNumber;
        private Integer pageSize;
        private String externalDepartmentId;
        private StudentStatus status;

        private Builder() {
        }

        public Builder pageNumber(Integer pageNumber) {
            this.pageNumber = pageNumber;
            return this;
        }

        public Builder pageSize(Integer pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public Builder externalDepartmentId(String externalDepartmentId) {
            this.externalDepartmentId = externalDepartmentId;
            return this;
        }

        public Builder status(StudentStatus status) {
            this.status = status;
            return this;
        }

        public StudentListRequest build() {
            return new StudentListRequest(this);
        }
    }
}
