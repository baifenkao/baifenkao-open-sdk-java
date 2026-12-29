package com.baifenkao.open.model.user;

import com.baifenkao.open.model.StudentStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A learner in the Open Platform directory. */
public final class Student {
    private final String userId;
    private final String externalUserId;
    private final String name;
    private final String departmentId;
    private final String externalDepartmentId;
    private final StudentStatus status;
    private final String mobileNumber;
    private final String email;
    private final String employeeNumber;
    private final String createdAt;
    private final String updatedAt;

    @JsonCreator
    public Student(@JsonProperty("userId") String userId,
                   @JsonProperty("externalUserId") String externalUserId,
                   @JsonProperty("name") String name,
                   @JsonProperty("departmentId") String departmentId,
                   @JsonProperty("externalDepartmentId") String externalDepartmentId,
                   @JsonProperty("status") StudentStatus status,
                   @JsonProperty("mobileNumber") String mobileNumber,
                   @JsonProperty("email") String email,
                   @JsonProperty("employeeNumber") String employeeNumber,
                   @JsonProperty("createdAt") String createdAt,
                   @JsonProperty("updatedAt") String updatedAt) {
        this.userId = userId;
        this.externalUserId = externalUserId;
        this.name = name;
        this.departmentId = departmentId;
        this.externalDepartmentId = externalDepartmentId;
        this.status = status;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.employeeNumber = employeeNumber;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getName() {
        return name;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getExternalDepartmentId() {
        return externalDepartmentId;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Student{mobileNumber=[REDACTED], status=" + status + '}';
    }
}
