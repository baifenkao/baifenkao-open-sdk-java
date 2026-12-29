package com.baifenkao.open.service;

import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.PageResult;
import com.baifenkao.open.model.department.Department;
import com.baifenkao.open.model.department.DepartmentBatchUpsertRequest;
import com.baifenkao.open.model.department.DepartmentDeleteRequest;
import com.baifenkao.open.model.department.DepartmentDeletedResult;
import com.baifenkao.open.model.department.DepartmentDetailResult;
import com.baifenkao.open.model.department.DepartmentFailure;
import com.baifenkao.open.model.department.DepartmentGetRequest;
import com.baifenkao.open.model.department.DepartmentListRequest;
import com.baifenkao.open.model.department.DepartmentUpsertRequest;
import com.baifenkao.open.model.department.DepartmentUpsertResult;
import com.baifenkao.open.model.department.DepartmentUpsertedRow;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Objects;

/** Synchronizes and queries the Open Platform department directory. */
public final class DepartmentService {
    private static final String PATH = "/api/integration/v1/departments/";
    private static final TypeReference<DepartmentUpsertResult> UPSERT_TYPE =
            new TypeReference<DepartmentUpsertResult>() { };
    private static final TypeReference<BatchResult<DepartmentUpsertedRow, DepartmentFailure>> BATCH_UPSERT_TYPE =
            new TypeReference<BatchResult<DepartmentUpsertedRow, DepartmentFailure>>() { };
    private static final TypeReference<DepartmentDeletedResult> DELETE_TYPE =
            new TypeReference<DepartmentDeletedResult>() { };
    private static final TypeReference<DepartmentDetailResult> GET_TYPE =
            new TypeReference<DepartmentDetailResult>() { };
    private static final TypeReference<PageResult<Department>> LIST_TYPE =
            new TypeReference<PageResult<Department>>() { };

    private final OpenApiExecutor executor;
    private final AccessTokenProvider tokens;

    public DepartmentService(OpenApiExecutor executor, AccessTokenProvider tokens) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.tokens = Objects.requireNonNull(tokens, "tokens");
    }

    public DepartmentUpsertResult upsert(DepartmentUpsertRequest request) {
        return executor.postAuthenticated(PATH + "upsert",
                Objects.requireNonNull(request, "request"), UPSERT_TYPE, tokens);
    }

    public BatchResult<DepartmentUpsertedRow, DepartmentFailure> batchUpsert(DepartmentBatchUpsertRequest request) {
        return executor.postAuthenticated(PATH + "batch-upsert",
                Objects.requireNonNull(request, "request"), BATCH_UPSERT_TYPE, tokens);
    }

    /**
     * Sends batches of up to 100 entries and returns zero-based indexes into the input list.
     * An empty list returns an empty result without a request.
     */
    public BatchResult<DepartmentUpsertedRow, DepartmentFailure> batchUpsertAll(List<DepartmentUpsertRequest> items) {
        return DirectoryBatches.executeAll(items, batch -> batchUpsert(new DepartmentBatchUpsertRequest(batch)),
                (row, offset) -> new DepartmentUpsertedRow(offset + row.getIndex(), row.getAction(),
                        row.getExternalDepartmentId(), row.getDepartmentId()),
                DepartmentService::offsetFailure);
    }

    public DepartmentDeletedResult delete(String externalDepartmentId) {
        return delete(new DepartmentDeleteRequest(externalDepartmentId));
    }

    public DepartmentDeletedResult delete(DepartmentDeleteRequest request) {
        return executor.postAuthenticated(PATH + "delete",
                Objects.requireNonNull(request, "request"), DELETE_TYPE, tokens);
    }

    public DepartmentDetailResult get(String externalDepartmentId) {
        return get(new DepartmentGetRequest(externalDepartmentId));
    }

    public DepartmentDetailResult get(DepartmentGetRequest request) {
        return executor.postAuthenticated(PATH + "get",
                Objects.requireNonNull(request, "request"), GET_TYPE, tokens);
    }

    public PageResult<Department> list(DepartmentListRequest request) {
        return executor.postAuthenticated(PATH + "list",
                Objects.requireNonNull(request, "request"), LIST_TYPE, tokens);
    }

    private static DepartmentFailure offsetFailure(DepartmentFailure row, int offset) {
        return new DepartmentFailure(offset + row.getIndex(), row.getExternalDepartmentId(),
                row.getCode(), row.getMessage());
    }
}
