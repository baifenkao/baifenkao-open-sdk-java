package com.baifenkao.open.service;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

abstract class BusinessApiContract {
    static final ObjectMapper JSON = new ObjectMapper();
    private MockWebServer server;
    BaifenkaoOpenClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new BaifenkaoOpenClient(BaifenkaoOpenConfig.builder()
                .baseUrl(server.url("/").toString())
                .appId("123")
                .appSecret("contract-secret")
                .readTimeoutMillis(2000)
                .build());
        enqueue("{\"accessToken\":\"contract-token\",\"expiresIn\":3600}");
    }

    @AfterEach
    void shutDownServer() throws IOException {
        try {
            client.close();
        } finally {
            server.shutdown();
        }
    }

    void enqueue(String data) {
        server.enqueue(new MockResponse().setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"code\":\"OK\",\"message\":\"ok\",\"traceId\":\"contract-trace\",\"data\":" + data + "}"));
    }

    void assertTokenRequest() throws Exception {
        RecordedRequest request = takeRequest("/auth/token");
        assertNull(request.getHeader("Authorization"));
        assertEquals(JSON.readTree("{\"appId\":\"123\",\"appSecret\":\"contract-secret\"}"),
                JSON.readTree(request.getBody().readUtf8()));
    }

    void assertRequest(String endpoint, String expectedJson) throws Exception {
        assertEquals(JSON.readTree(expectedJson), requestBody(endpoint));
    }

    JsonNode requestBody(String endpoint) throws Exception {
        RecordedRequest request = takeRequest(endpoint);
        assertEquals("Bearer contract-token", request.getHeader("Authorization"));
        return JSON.readTree(request.getBody().readUtf8());
    }

    void assertRequestCount(int count) {
        assertEquals(count, server.getRequestCount());
    }

    private RecordedRequest takeRequest(String endpoint) throws InterruptedException {
        RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("/api/integration/v1" + endpoint, request.getPath());
        assertEquals("POST", request.getMethod());
        assertEquals("application/json; charset=utf-8", request.getHeader("Content-Type"));
        return request;
    }
}
