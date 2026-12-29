package com.baifenkao.open.service;

import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.PageResult;
import com.baifenkao.open.model.user.Student;
import com.baifenkao.open.model.user.StudentBatchDeleteRequest;
import com.baifenkao.open.model.user.StudentBatchUpsertRequest;
import com.baifenkao.open.model.user.StudentDeleteRequest;
import com.baifenkao.open.model.user.StudentDeletedResult;
import com.baifenkao.open.model.user.StudentDeletedRow;
import com.baifenkao.open.model.user.StudentDetailResult;
import com.baifenkao.open.model.user.StudentFailure;
import com.baifenkao.open.model.user.StudentGetRequest;
import com.baifenkao.open.model.user.StudentListRequest;
import com.baifenkao.open.model.user.StudentUpsertRequest;
import com.baifenkao.open.model.user.StudentUpsertResult;
import com.baifenkao.open.model.user.StudentUpsertedRow;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Objects;

/** Synchronizes and queries the Open Platform learner directory. */
public final class UserService {
    private static final String PATH = "/api/integration/v1/users/";
    private static final TypeReference<StudentUpsertResult> UPSERT_TYPE =
            new TypeReference<StudentUpsertResult>() { };
    private static final TypeReference<BatchResult<StudentUpsertedRow, StudentFailure>> BATCH_UPSERT_TYPE =
            new TypeReference<BatchResult<StudentUpsertedRow, StudentFailure>>() { };
    private static final TypeReference<StudentDeletedResult> DELETE_TYPE =
            new TypeReference<StudentDeletedResult>() { };
    private static final TypeReference<BatchResult<StudentDeletedRow, StudentFailure>> BATCH_DELETE_TYPE =
            new TypeReference<BatchResult<StudentDeletedRow, StudentFailure>>() { };
    private static final TypeReference<StudentDetailResult> GET_TYPE =
            new TypeReference<StudentDetailResult>() { };
    private static final TypeReference<PageResult<Student>> LIST_TYPE =
            new TypeReference<PageResult<Student>>() { };

    private final OpenApiExecutor executor;
    private final AccessTokenProvider tokens;

    public UserService(OpenApiExecutor executor, AccessTokenProvider tokens) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.tokens = Objects.requireNonNull(tokens, "tokens");
    }

    public StudentUpsertResult upsert(StudentUpsertRequest request) {
        return executor.postAuthenticated(PATH + "upsert",
                Objects.requireNonNull(request, "request"), UPSERT_TYPE, tokens);
    }

    public BatchResult<StudentUpsertedRow, StudentFailure> batchUpsert(StudentBatchUpsertRequest request) {
        return executor.postAuthenticated(PATH + "batch-upsert",
                Objects.requireNonNull(request, "request"), BATCH_UPSERT_TYPE, tokens);
    }

    /**
     * Sends batches of up to 100 entries and returns zero-based indexes into the input list.
     * An empty list returns an empty result without a request.
     */
    public BatchResult<StudentUpsertedRow, StudentFailure> batchUpsertAll(List<StudentUpsertRequest> items) {
        return DirectoryBatches.executeAll(items, batch -> batchUpsert(new StudentBatchUpsertRequest(batch)),
                (row, offset) -> new StudentUpsertedRow(offset + row.getIndex(), row.getAction(),
                        row.getExternalUserId(), row.getUserId()),
                UserService::offsetFailure);
    }

    public StudentDeletedResult delete(String externalUserId) {
        return delete(new StudentDeleteRequest(externalUserId));
    }

    public StudentDeletedResult delete(StudentDeleteRequest request) {
        return executor.postAuthenticated(PATH + "delete",
                Objects.requireNonNull(request, "request"), DELETE_TYPE, tokens);
    }

    public BatchResult<StudentDeletedRow, StudentFailure> batchDelete(StudentBatchDeleteRequest request) {
        return executor.postAuthenticated(PATH + "batch-delete",
                Objects.requireNonNull(request, "request"), BATCH_DELETE_TYPE, tokens);
    }

    /**
     * Sends batches of up to 100 entries and returns zero-based indexes into the input list.
     * An empty list returns an empty result without a request.
     */
    public BatchResult<StudentDeletedRow, StudentFailure> batchDeleteAll(List<String> externalUserIds) {
        return DirectoryBatches.executeAll(externalUserIds, batch -> batchDelete(new StudentBatchDeleteRequest(batch)),
                (row, offset) -> new StudentDeletedRow(offset + row.getIndex(),
                        row.getExternalUserId(), row.getUserId()),
                UserService::offsetFailure);
    }

    public StudentDetailResult get(String externalUserId) {
        return get(new StudentGetRequest(externalUserId));
    }

    public StudentDetailResult get(StudentGetRequest request) {
        return executor.postAuthenticated(PATH + "get",
                Objects.requireNonNull(request, "request"), GET_TYPE, tokens);
    }

    public PageResult<Student> list(StudentListRequest request) {
        return executor.postAuthenticated(PATH + "list",
                Objects.requireNonNull(request, "request"), LIST_TYPE, tokens);
    }

    private static StudentFailure offsetFailure(StudentFailure row, int offset) {
        return new StudentFailure(offset + row.getIndex(), row.getExternalUserId(), row.getCode(), row.getMessage());
    }
}
