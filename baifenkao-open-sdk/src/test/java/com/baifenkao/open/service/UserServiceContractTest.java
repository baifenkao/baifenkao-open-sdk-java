package com.baifenkao.open.service;

import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.DirectoryWriteAction;
import com.baifenkao.open.model.PageResult;
import com.baifenkao.open.model.StudentStatus;
import com.baifenkao.open.model.user.Student;
import com.baifenkao.open.model.user.StudentBatchDeleteRequest;
import com.baifenkao.open.model.user.StudentBatchUpsertRequest;
import com.baifenkao.open.model.user.StudentDeleteRequest;
import com.baifenkao.open.model.user.StudentDeletedResult;
import com.baifenkao.open.model.user.StudentDeletedRow;
import com.baifenkao.open.model.user.StudentFailure;
import com.baifenkao.open.model.user.StudentGetRequest;
import com.baifenkao.open.model.user.StudentListRequest;
import com.baifenkao.open.model.user.StudentUpsertRequest;
import com.baifenkao.open.model.user.StudentUpsertResult;
import com.baifenkao.open.model.user.StudentUpsertedRow;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserServiceContractTest extends BusinessApiContract {
    private static final String STUDENT = "{\"userId\":\"701\",\"externalUserId\":\"learner-1\",\"name\":\"Lee\","
            + "\"departmentId\":\"901\",\"externalDepartmentId\":\"sales\",\"status\":\"ACTIVE\","
            + "\"mobileNumber\":\"13800138000\",\"email\":\"lee@example.com\",\"employeeNumber\":\"E001\","
            + "\"createdAt\":\"2026-10-01 10:00:00\",\"updatedAt\":\"2026-10-02 11:00:00\"}";
    private static final String DETAIL = "{\"user\":" + STUDENT + "}";

    @Test
    void upsertDistinguishesOmittedClearedAndAssignedContactFields() throws Exception {
        enqueue("{\"action\":\"CREATED\",\"user\":" + STUDENT + "}");
        String cleared = STUDENT.replace("\"13800138000\"", "null")
                .replace("\"lee@example.com\"", "null")
                .replace("\"E001\"", "null");
        enqueue("{\"action\":\"UPDATED\",\"user\":" + cleared + "}");
        enqueue("{\"action\":\"UPDATED\",\"user\":" + cleared + "}");

        StudentUpsertResult created = client.users().upsert(StudentUpsertRequest.builder()
                .externalUserId("learner-1")
                .name("Lee")
                .externalDepartmentId("sales")
                .status(StudentStatus.ACTIVE)
                .mobileNumber("13800138000")
                .email("lee@example.com")
                .employeeNumber("E001")
                .build());
        assertEquals(DirectoryWriteAction.CREATED, created.getAction());
        assertStudent(created.getUser());
        StudentUpsertResult updated = client.users().upsert(StudentUpsertRequest.builder("learner-1")
                .clearMobileNumber()
                .clearEmail()
                .clearEmployeeNumber()
                .build());
        assertEquals(DirectoryWriteAction.UPDATED, updated.getAction());
        assertNull(updated.getUser().getMobileNumber());
        assertNull(updated.getUser().getEmail());
        assertNull(updated.getUser().getEmployeeNumber());
        client.users().upsert(StudentUpsertRequest.builder("learner-1").build());

        assertTokenRequest();
        assertRequest("/users/upsert", "{\"externalUserId\":\"learner-1\",\"name\":\"Lee\","
                + "\"externalDepartmentId\":\"sales\",\"status\":\"ACTIVE\","
                + "\"mobileNumber\":\"13800138000\",\"email\":\"lee@example.com\",\"employeeNumber\":\"E001\"}");
        assertRequest("/users/upsert",
                "{\"externalUserId\":\"learner-1\",\"mobileNumber\":null,\"email\":null,\"employeeNumber\":null}");
        assertRequest("/users/upsert", "{\"externalUserId\":\"learner-1\"}");
    }

    @Test
    void batchUpsertParsesPartialSuccessAndPreservesNestedPatchFields() throws Exception {
        enqueue("{\"succeeded\":[{\"index\":0,\"action\":\"CREATED\",\"externalUserId\":\"learner-1\",\"userId\":\"701\"}],"
                + "\"failed\":[{\"index\":1,\"externalUserId\":null,\"code\":\"INVALID_ARGUMENT\",\"message\":\"Invalid user\"}]}");

        BatchResult<StudentUpsertedRow, StudentFailure> result = client.users().batchUpsert(
                new StudentBatchUpsertRequest(Arrays.asList(
                        StudentUpsertRequest.builder("learner-1").clearEmail().build(),
                        StudentUpsertRequest.builder("invalid").build())));

        assertEquals(1, result.getSucceeded().size());
        assertEquals(1, result.getFailed().size());
        StudentUpsertedRow succeeded = result.getSucceeded().get(0);
        assertEquals(0, succeeded.getIndex());
        assertEquals(DirectoryWriteAction.CREATED, succeeded.getAction());
        assertEquals("learner-1", succeeded.getExternalUserId());
        assertEquals("701", succeeded.getUserId());
        StudentFailure failed = result.getFailed().get(0);
        assertEquals(1, failed.getIndex());
        assertNull(failed.getExternalUserId());
        assertEquals("INVALID_ARGUMENT", failed.getCode());
        assertEquals("Invalid user", failed.getMessage());

        assertTokenRequest();
        assertRequest("/users/batch-upsert", "{\"items\":[{\"externalUserId\":\"learner-1\",\"email\":null},"
                + "{\"externalUserId\":\"invalid\"}]}");
    }

    @Test
    void deletesStudentWithEitherOverload() throws Exception {
        String deleted = "{\"userId\":\"701\",\"externalUserId\":\"learner-1\"}";
        enqueue(deleted);
        enqueue(deleted);

        StudentDeletedResult result = client.users().delete("learner-1");
        assertEquals("701", result.getUserId());
        assertEquals("learner-1", result.getExternalUserId());
        assertEquals("701", client.users().delete(new StudentDeleteRequest("learner-1")).getUserId());

        assertTokenRequest();
        assertRequest("/users/delete", "{\"externalUserId\":\"learner-1\"}");
        assertRequest("/users/delete", "{\"externalUserId\":\"learner-1\"}");
    }

    @Test
    void batchDeleteParsesPartialSuccess() throws Exception {
        enqueue("{\"succeeded\":[{\"index\":0,\"externalUserId\":\"learner-1\",\"userId\":\"701\"}],"
                + "\"failed\":[{\"index\":1,\"externalUserId\":\"missing\",\"code\":\"USER_NOT_FOUND\","
                + "\"message\":\"User not found\"}]}");

        BatchResult<StudentDeletedRow, StudentFailure> result = client.users().batchDelete(
                new StudentBatchDeleteRequest(Arrays.asList("learner-1", "missing")));

        assertEquals(1, result.getSucceeded().size());
        assertEquals(1, result.getFailed().size());
        StudentDeletedRow succeeded = result.getSucceeded().get(0);
        assertEquals(0, succeeded.getIndex());
        assertEquals("learner-1", succeeded.getExternalUserId());
        assertEquals("701", succeeded.getUserId());
        StudentFailure failed = result.getFailed().get(0);
        assertEquals(1, failed.getIndex());
        assertEquals("missing", failed.getExternalUserId());
        assertEquals("USER_NOT_FOUND", failed.getCode());
        assertEquals("User not found", failed.getMessage());

        assertTokenRequest();
        assertRequest("/users/batch-delete", "{\"externalUserIds\":[\"learner-1\",\"missing\"]}");
    }

    @Test
    void getsStudentWithEitherOverload() throws Exception {
        enqueue(DETAIL);
        enqueue(DETAIL);

        assertStudent(client.users().get("learner-1").getUser());
        assertStudent(client.users().get(new StudentGetRequest("learner-1")).getUser());

        assertTokenRequest();
        assertRequest("/users/get", "{\"externalUserId\":\"learner-1\"}");
        assertRequest("/users/get", "{\"externalUserId\":\"learner-1\"}");
    }

    @Test
    void listsStudentsWithPagingAndFiltersIncludingPendingApproval() throws Exception {
        enqueue("{\"items\":[" + STUDENT.replace("\"ACTIVE\"", "\"PENDING_APPROVAL\"")
                + "],\"totalCount\":21,\"pageNumber\":3,\"pageSize\":10,\"totalPages\":3}");

        PageResult<Student> result = client.users().list(StudentListRequest.builder()
                .pageNumber(3)
                .pageSize(10)
                .externalDepartmentId("sales")
                .status(StudentStatus.PENDING_APPROVAL)
                .build());

        assertEquals(21, result.getTotalCount());
        assertEquals(3, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getItems().size());
        assertEquals("701", result.getItems().get(0).getUserId());
        assertEquals(StudentStatus.PENDING_APPROVAL, result.getItems().get(0).getStatus());

        assertTokenRequest();
        assertRequest("/users/list", "{\"pageNumber\":3,\"pageSize\":10,"
                + "\"externalDepartmentId\":\"sales\",\"status\":\"PENDING_APPROVAL\"}");
    }

    private static void assertStudent(Student student) {
        assertEquals("701", student.getUserId());
        assertEquals("learner-1", student.getExternalUserId());
        assertEquals("Lee", student.getName());
        assertEquals("901", student.getDepartmentId());
        assertEquals("sales", student.getExternalDepartmentId());
        assertEquals(StudentStatus.ACTIVE, student.getStatus());
        assertEquals("13800138000", student.getMobileNumber());
        assertFalse(student.toString().contains(student.getMobileNumber()));
        assertEquals("lee@example.com", student.getEmail());
        assertEquals("E001", student.getEmployeeNumber());
        assertEquals("2026-10-01 10:00:00", student.getCreatedAt());
        assertEquals("2026-10-02 11:00:00", student.getUpdatedAt());
    }
}
