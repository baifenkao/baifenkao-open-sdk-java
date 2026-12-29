package com.baifenkao.open.service;

import com.baifenkao.open.model.BatchResult;
import com.baifenkao.open.model.user.StudentDeletedRow;
import com.baifenkao.open.model.user.StudentFailure;
import com.baifenkao.open.model.user.StudentUpsertRequest;
import com.baifenkao.open.model.user.StudentUpsertedRow;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserBatchContractTest extends BusinessApiContract {
    @Test
    void batchUpsertAllSplits205StudentsAndOffsetsBothResultLists() throws Exception {
        enqueue(upsertResponse(99, 1, "user-99", "user-1"));
        enqueue(upsertResponse(0, 98, "user-100", "user-198"));
        enqueue(upsertResponse(3, 4, "user-203", "user-204"));
        List<StudentUpsertRequest> items = new ArrayList<>();
        for (int index = 0; index < 205; index++) {
            items.add(StudentUpsertRequest.builder("user-" + index).build());
        }

        BatchResult<StudentUpsertedRow, StudentFailure> result = client.users().batchUpsertAll(items);

        assertEquals(3, result.getSucceeded().size());
        assertEquals(99, result.getSucceeded().get(0).getIndex());
        assertEquals(100, result.getSucceeded().get(1).getIndex());
        assertEquals(203, result.getSucceeded().get(2).getIndex());
        assertEquals("user-203", result.getSucceeded().get(2).getExternalUserId());
        assertEquals(3, result.getFailed().size());
        assertEquals(1, result.getFailed().get(0).getIndex());
        assertEquals(198, result.getFailed().get(1).getIndex());
        assertEquals(204, result.getFailed().get(2).getIndex());
        assertEquals("user-204", result.getFailed().get(2).getExternalUserId());

        assertTokenRequest();
        assertUpsertChunk(0, 100);
        assertUpsertChunk(100, 200);
        assertUpsertChunk(200, 205);
        assertRequestCount(4);
    }

    @Test
    void batchDeleteAllSplits105IdsAndOffsetsBothResultLists() throws Exception {
        enqueue(deleteResponse(99, 1, "user-99", "user-1"));
        enqueue(deleteResponse(2, 4, "user-102", "user-104"));
        List<String> ids = new ArrayList<>();
        for (int index = 0; index < 105; index++) {
            ids.add("user-" + index);
        }

        BatchResult<StudentDeletedRow, StudentFailure> result = client.users().batchDeleteAll(ids);

        assertEquals(2, result.getSucceeded().size());
        assertEquals(99, result.getSucceeded().get(0).getIndex());
        assertEquals(102, result.getSucceeded().get(1).getIndex());
        assertEquals("user-102", result.getSucceeded().get(1).getExternalUserId());
        assertEquals(2, result.getFailed().size());
        assertEquals(1, result.getFailed().get(0).getIndex());
        assertEquals(104, result.getFailed().get(1).getIndex());
        assertEquals("user-104", result.getFailed().get(1).getExternalUserId());

        assertTokenRequest();
        assertDeleteChunk(0, 100);
        assertDeleteChunk(100, 105);
        assertRequestCount(3);
    }

    @Test
    void emptyBatchListReturnsEmptyResultsWithoutRequestingToken() {
        BatchResult<StudentDeletedRow, StudentFailure> result = client.users().batchDeleteAll(Collections.emptyList());
        assertTrue(result.getSucceeded().isEmpty());
        assertTrue(result.getFailed().isEmpty());
        assertRequestCount(0);
    }

    private void assertUpsertChunk(int from, int to) throws Exception {
        ArrayNode items = JSON.createArrayNode();
        for (int index = from; index < to; index++) {
            items.addObject().put("externalUserId", "user-" + index);
        }
        assertEquals(JSON.createObjectNode().set("items", items), requestBody("/users/batch-upsert"));
    }

    private void assertDeleteChunk(int from, int to) throws Exception {
        ArrayNode ids = JSON.createArrayNode();
        for (int index = from; index < to; index++) {
            ids.add("user-" + index);
        }
        assertEquals(JSON.createObjectNode().set("externalUserIds", ids), requestBody("/users/batch-delete"));
    }

    private static String upsertResponse(int successIndex, int failureIndex, String successId, String failureId) {
        return "{\"succeeded\":[{\"index\":" + successIndex + ",\"action\":\"CREATED\","
                + "\"externalUserId\":\"" + successId + "\",\"userId\":\"701\"}],"
                + "\"failed\":[{\"index\":" + failureIndex + ",\"externalUserId\":\"" + failureId
                + "\",\"code\":\"INVALID_ARGUMENT\",\"message\":\"Invalid user\"}]}";
    }

    private static String deleteResponse(int successIndex, int failureIndex, String successId, String failureId) {
        return "{\"succeeded\":[{\"index\":" + successIndex
                + ",\"externalUserId\":\"" + successId + "\",\"userId\":\"701\"}],"
                + "\"failed\":[{\"index\":" + failureIndex + ",\"externalUserId\":\"" + failureId
                + "\",\"code\":\"USER_NOT_FOUND\",\"message\":\"User not found\"}]}";
    }
}
