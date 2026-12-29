package com.baifenkao.open.model.department;

import com.baifenkao.open.model.PatchField;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DepartmentUpsertRequest {
    private final String externalDepartmentId;
    private final String name;
    private final PatchField<String> parentExternalDepartmentId;

    private DepartmentUpsertRequest(Builder builder) {
        this.externalDepartmentId = Objects.requireNonNull(builder.externalDepartmentId, "externalDepartmentId");
        this.name = builder.name;
        this.parentExternalDepartmentId = builder.parentExternalDepartmentId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(String externalDepartmentId) {
        return builder().externalDepartmentId(externalDepartmentId);
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public String getName() {
        return name;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public PatchField<String> getParentExternalDepartmentId() {
        return parentExternalDepartmentId;
    }

    public static final class Builder {
        private String externalDepartmentId;
        private String name;
        private PatchField<String> parentExternalDepartmentId = PatchField.omitted();

        private Builder() {
        }

        public Builder externalDepartmentId(String externalDepartmentId) {
            this.externalDepartmentId = externalDepartmentId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder parentExternalDepartmentId(String parentExternalDepartmentId) {
            this.parentExternalDepartmentId = PatchField.of(parentExternalDepartmentId);
            return this;
        }

        /** Moves the department to the root by sending an explicit null parent. */
        public Builder moveToRoot() {
            this.parentExternalDepartmentId = PatchField.cleared();
            return this;
        }

        /** Moves the department to the root. */
        public Builder clearParentExternalDepartmentId() {
            return moveToRoot();
        }

        public DepartmentUpsertRequest build() {
            return new DepartmentUpsertRequest(this);
        }
    }
}
