package com.baifenkao.open.model.user;

import com.baifenkao.open.model.PatchField;
import com.baifenkao.open.model.StudentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class StudentUpsertRequest {
    private final String externalUserId;
    private final String name;
    private final String externalDepartmentId;
    private final StudentStatus status;
    private final PatchField<String> mobileNumber;
    private final PatchField<String> email;
    private final PatchField<String> employeeNumber;

    private StudentUpsertRequest(Builder builder) {
        this.externalUserId = Objects.requireNonNull(builder.externalUserId, "externalUserId");
        this.name = builder.name;
        this.externalDepartmentId = builder.externalDepartmentId;
        this.status = builder.status;
        this.mobileNumber = builder.mobileNumber;
        this.email = builder.email;
        this.employeeNumber = builder.employeeNumber;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(String externalUserId) {
        return builder().externalUserId(externalUserId);
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getName() {
        return name;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public StudentStatus getStatus() {
        return status;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public PatchField<String> getMobileNumber() {
        return mobileNumber;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public PatchField<String> getEmail() {
        return email;
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public PatchField<String> getEmployeeNumber() {
        return employeeNumber;
    }

    public static final class Builder {
        private String externalUserId;
        private String name;
        private String externalDepartmentId;
        private StudentStatus status;
        private PatchField<String> mobileNumber = PatchField.omitted();
        private PatchField<String> email = PatchField.omitted();
        private PatchField<String> employeeNumber = PatchField.omitted();

        private Builder() {
        }

        public Builder externalUserId(String externalUserId) {
            this.externalUserId = externalUserId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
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

        public Builder mobileNumber(String mobileNumber) {
            this.mobileNumber = PatchField.of(mobileNumber);
            return this;
        }

        /** Clears the learner's mobile number. */
        public Builder clearMobileNumber() {
            this.mobileNumber = PatchField.cleared();
            return this;
        }

        public Builder email(String email) {
            this.email = PatchField.of(email);
            return this;
        }

        /** Clears the learner's email address. */
        public Builder clearEmail() {
            this.email = PatchField.cleared();
            return this;
        }

        public Builder employeeNumber(String employeeNumber) {
            this.employeeNumber = PatchField.of(employeeNumber);
            return this;
        }

        /** Clears the learner's employee number. */
        public Builder clearEmployeeNumber() {
            this.employeeNumber = PatchField.cleared();
            return this;
        }

        public StudentUpsertRequest build() {
            return new StudentUpsertRequest(this);
        }
    }
}
