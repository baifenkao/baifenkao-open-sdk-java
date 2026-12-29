package com.baifenkao.open.service;

import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.DirectoryWriteAction;
import com.baifenkao.open.model.PageResult;
import com.baifenkao.open.model.department.Department;
import com.baifenkao.open.model.department.DepartmentBatchUpsertRequest;
import com.baifenkao.open.model.department.DepartmentDeleteRequest;
import com.baifenkao.open.model.department.DepartmentDeletedResult;
import com.baifenkao.open.model.department.DepartmentFailure;
import com.baifenkao.open.model.department.DepartmentGetRequest;
import com.baifenkao.open.model.department.DepartmentListRequest;
import com.baifenkao.open.model.department.DepartmentUpsertRequest;
import com.baifenkao.open.model.department.DepartmentUpsertResult;
import com.baifenkao.open.model.department.DepartmentUpsertedRow;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DepartmentServiceContractTest extends BusinessApiContract {
    private static final String DEPARTMENT = "{\"departmentId\":\"901\",\"externalDepartmentId\":\"sales\","
            + "\"name\":\"Sales\",\"parentDepartmentId\":\"801\",\"parentExternalDepartmentId\":\"head-office\","
            + "\"createdAt\":\"2026-10-01 10:00:00\",\"updatedAt\":\"2026-10-02 11:00:00\"}";
    private static final String DETAIL = "{\"department\":" + DEPARTMENT + "}";
    private static final String PAGE = "{\"items\":[" + DEPARTMENT + "],\"totalCount\":3000000000,"
            + "\"pageNumber\":2,\"pageSize\":50,\"totalPages\":60000000}";

    @Test
    void upsertDistinguishesOmittedClearedAndAssignedParent() throws Exception {
        enqueue("{\"action\":\"CREATED\",\"department\":" + DEPARTMENT + "}");
        enqueue("{\"action\":\"UPDATED\",\"department\":" + DEPARTMENT + "}");
        enqueue("{\"action\":\"UPDATED\",\"department\":"
                + DEPARTMENT.replace("\"801\"", "null").replace("\"head-office\"", "null") + "}");

        DepartmentUpsertResult created = client.departments().upsert(DepartmentUpsertRequest.builder()
                .externalDepartmentId("sales")
                .name("Sales")
                .parentExternalDepartmentId("head-office")
                .build());
        assertEquals(DirectoryWriteAction.CREATED, created.getAction());
        assertDepartment(created.getDepartment());
        assertEquals(DirectoryWriteAction.UPDATED, client.departments()
                .upsert(DepartmentUpsertRequest.builder("sales").build()).getAction());
        Department moved = client.departments().upsert(DepartmentUpsertRequest.builder("sales")
                .moveToRoot()
                .build()).getDepartment();
        assertNull(moved.getParentDepartmentId());
        assertNull(moved.getParentExternalDepartmentId());

        assertTokenRequest();
        assertRequest("/departments/upsert",
                "{\"externalDepartmentId\":\"sales\",\"name\":\"Sales\",\"parentExternalDepartmentId\":\"head-office\"}");
        assertRequest("/departments/upsert", "{\"externalDepartmentId\":\"sales\"}");
        assertRequest("/departments/upsert", "{\"externalDepartmentId\":\"sales\",\"parentExternalDepartmentId\":null}");
    }

    @Test
    void batchUpsertParsesPartialSuccessAndPreservesNestedPatchFields() throws Exception {
        enqueue(batchResponse(0, 1, "sales", null));

        BatchResult<DepartmentUpsertedRow, DepartmentFailure> result = client.departments().batchUpsert(
                new DepartmentBatchUpsertRequest(Arrays.asList(
                        DepartmentUpsertRequest.builder("sales").clearParentExternalDepartmentId().build(),
                        DepartmentUpsertRequest.builder("invalid").build())));

        assertEquals(1, result.getSucceeded().size());
        assertEquals(1, result.getFailed().size());
        DepartmentUpsertedRow succeeded = result.getSucceeded().get(0);
        assertEquals(0, succeeded.getIndex());
        assertEquals(DirectoryWriteAction.UPDATED, succeeded.getAction());
        assertEquals("sales", succeeded.getExternalDepartmentId());
        assertEquals("901", succeeded.getDepartmentId());
        DepartmentFailure failed = result.getFailed().get(0);
        assertEquals(1, failed.getIndex());
        assertNull(failed.getExternalDepartmentId());
        assertEquals("INVALID_ARGUMENT", failed.getCode());
        assertEquals("Invalid department", failed.getMessage());

        assertTokenRequest();
        assertRequest("/departments/batch-upsert",
                "{\"items\":[{\"externalDepartmentId\":\"sales\",\"parentExternalDepartmentId\":null},"
                        + "{\"externalDepartmentId\":\"invalid\"}]}");
    }

    @Test
    void batchUpsertAllSplits105DepartmentsAndOffsetsBothResultLists() throws Exception {
        enqueue(batchResponse(99, 0, "dep-99", "\"dep-0\""));
        enqueue(batchResponse(4, 1, "dep-104", "\"dep-101\""));
        List<DepartmentUpsertRequest> items = new ArrayList<>();
        for (int index = 0; index < 105; index++) {
            items.add(DepartmentUpsertRequest.builder("dep-" + index).build());
        }

        BatchResult<DepartmentUpsertedRow, DepartmentFailure> result = client.departments().batchUpsertAll(items);

        assertEquals(2, result.getSucceeded().size());
        assertEquals(2, result.getFailed().size());
        assertEquals(99, result.getSucceeded().get(0).getIndex());
        assertEquals(104, result.getSucceeded().get(1).getIndex());
        assertEquals("dep-104", result.getSucceeded().get(1).getExternalDepartmentId());
        assertEquals(0, result.getFailed().get(0).getIndex());
        assertEquals(101, result.getFailed().get(1).getIndex());
        assertEquals("dep-101", result.getFailed().get(1).getExternalDepartmentId());

        assertTokenRequest();
        assertBatchRequest(0, 100);
        assertBatchRequest(100, 105);
        assertRequestCount(3);
    }

    @Test
    void deletesDepartmentWithEitherOverload() throws Exception {
        String deleted = "{\"departmentId\":\"901\",\"externalDepartmentId\":\"sales\"}";
        enqueue(deleted);
        enqueue(deleted);

        DepartmentDeletedResult result = client.departments().delete("sales");
        assertEquals("901", result.getDepartmentId());
        assertEquals("sales", result.getExternalDepartmentId());
        assertEquals("901", client.departments().delete(new DepartmentDeleteRequest("sales")).getDepartmentId());

        assertTokenRequest();
        assertRequest("/departments/delete", "{\"externalDepartmentId\":\"sales\"}");
        assertRequest("/departments/delete", "{\"externalDepartmentId\":\"sales\"}");
    }

    @Test
    void getsDepartmentWithEitherOverload() throws Exception {
        enqueue(DETAIL);
        enqueue(DETAIL);

        assertDepartment(client.departments().get("sales").getDepartment());
        assertDepartment(client.departments().get(new DepartmentGetRequest("sales")).getDepartment());

        assertTokenRequest();
        assertRequest("/departments/get", "{\"externalDepartmentId\":\"sales\"}");
        assertRequest("/departments/get", "{\"externalDepartmentId\":\"sales\"}");
    }

    @Test
    void listsAllDepartmentsRootChildrenAndChildrenOfSpecificParent() throws Exception {
        enqueue(PAGE);
        enqueue(PAGE);
        enqueue(PAGE);

        PageResult<Department> result = client.departments().list(DepartmentListRequest.builder()
                .pageNumber(2)
                .pageSize(50)
                .build());
        assertEquals(3000000000L, result.getTotalCount());
        assertEquals(2, result.getPageNumber());
        assertEquals(50, result.getPageSize());
        assertEquals(60000000, result.getTotalPages());
        assertEquals(1, result.getItems().size());
        assertDepartment(result.getItems().get(0));
        client.departments().list(DepartmentListRequest.builder().rootChildrenOnly().build());
        client.departments().list(DepartmentListRequest.builder().parentExternalDepartmentId("head-office").build());

        assertTokenRequest();
        assertRequest("/departments/list", "{\"pageNumber\":2,\"pageSize\":50}");
        assertRequest("/departments/list", "{\"parentExternalDepartmentId\":null}");
        assertRequest("/departments/list", "{\"parentExternalDepartmentId\":\"head-office\"}");
    }

    private void assertBatchRequest(int from, int to) throws Exception {
        ArrayNode expectedItems = JSON.createArrayNode();
        for (int index = from; index < to; index++) {
            expectedItems.addObject().put("externalDepartmentId", "dep-" + index);
        }
        assertEquals(JSON.createObjectNode().set("items", expectedItems), requestBody("/departments/batch-upsert"));
    }

    private static String batchResponse(int successIndex, int failureIndex, String successId, String failureIdJson) {
        return "{\"succeeded\":[{\"index\":" + successIndex + ",\"action\":\"UPDATED\","
                + "\"externalDepartmentId\":\"" + successId + "\",\"departmentId\":\"901\"}],"
                + "\"failed\":[{\"index\":" + failureIndex + ",\"externalDepartmentId\":" + failureIdJson
                + ",\"code\":\"INVALID_ARGUMENT\",\"message\":\"Invalid department\"}]}";
    }

    private static void assertDepartment(Department department) {
        assertEquals("901", department.getDepartmentId());
        assertEquals("sales", department.getExternalDepartmentId());
        assertEquals("Sales", department.getName());
        assertEquals("801", department.getParentDepartmentId());
        assertEquals("head-office", department.getParentExternalDepartmentId());
        assertEquals("2026-10-01 10:00:00", department.getCreatedAt());
        assertEquals("2026-10-02 11:00:00", department.getUpdatedAt());
    }
}
