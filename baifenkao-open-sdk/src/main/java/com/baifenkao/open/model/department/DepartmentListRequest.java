package com.baifenkao.open.model.department;

import com.baifenkao.open.model.PatchField;
import com.fasterxml.jackson.annotation.JsonInclude;

/** Requests a page of departments. By default, all departments are included regardless of their parent. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DepartmentListRequest {
    private final Integer pageNumber;
    private final Integer pageSize;
    private final PatchField<String> parentExternalDepartmentId;

    private DepartmentListRequest(Builder builder) {
        this.pageNumber = builder.pageNumber;
        this.pageSize = builder.pageSize;
        this.parentExternalDepartmentId = builder.parentExternalDepartmentId;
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

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public PatchField<String> getParentExternalDepartmentId() {
        return parentExternalDepartmentId;
    }

    public static final class Builder {
        private Integer pageNumber;
        private Integer pageSize;
        private PatchField<String> parentExternalDepartmentId = PatchField.omitted();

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

        public Builder parentExternalDepartmentId(String parentExternalDepartmentId) {
            this.parentExternalDepartmentId = PatchField.of(parentExternalDepartmentId);
            return this;
        }

        /** Lists only departments directly under the root. */
        public Builder rootChildrenOnly() {
            this.parentExternalDepartmentId = PatchField.cleared();
            return this;
        }

        public DepartmentListRequest build() {
            return new DepartmentListRequest(this);
        }
    }
}
