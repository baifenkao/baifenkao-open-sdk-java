package com.baifenkao.open.auth;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.exception.BaifenkaoApiException;
import com.baifenkao.open.exception.BaifenkaoTransportException;
import com.baifenkao.open.http.OkHttpTransport;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.baifenkao.open.model.ErrorCode;
import com.baifenkao.open.model.PatchField;
import com.baifenkao.open.service.AuthService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiExecutionTest {
    private static final String APP_SECRET = "test-secret-never-log";
    private static final String TOKEN_PATH = "/api/integration/v1/auth/token";
    private static final String DEPARTMENT_LIST_PATH = "/api/integration/v1/departments/list";
    private static final TypeReference<String> STRING_TYPE = new TypeReference<String>() { };
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private MockWebServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void shutdownServer() throws IOException {
        server.shutdown();
    }

    @Test
    void issuesTokenUsingConfiguredCredentialsWithoutBearerHeader() throws Exception {
        enqueueToken("token-one", 3600);
        BaifenkaoOpenConfig config = config(0);
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            assertSame(config, client.config());
            assertEquals(server.url("/").toString().replaceFirst("/$", ""), config.getBaseUrl());
            assertFalse(config.toString().contains(APP_SECRET));
            AccessToken token = client.auth().issueAccessToken();
            assertEquals("token-one", token.getAccessToken());
            assertEquals(3600, token.getExpiresIn());
            assertFalse(token.toString().contains("token-one"));
        }

        RecordedRequest request = takeRequest();
        assertEquals(TOKEN_PATH, request.getPath());
        assertEquals("POST", request.getMethod());
        assertEquals("application/json; charset=utf-8", request.getHeader("Content-Type"));
        assertEquals("baifenkao-open-sdk-java/dev (Java/" + System.getProperty("java.version") + ')',
                request.getHeader("User-Agent"));
        assertNull(request.getHeader("Authorization"));
        JsonNode body = MAPPER.readTree(request.getBody().readUtf8());
        assertEquals(MAPPER.readTree("{\"appId\":\"123\",\"appSecret\":\"" + APP_SECRET + "\"}"), body);
    }

    @Test
    void reusesCachedTokenUntilRefreshWindowAndSupportsExplicitInvalidation() {
        enqueueToken("token-one", 300);
        enqueueToken("token-two", 300);
        enqueueToken("token-three", 300);
        BaifenkaoOpenConfig config = config(0);
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            AtomicLong nanoTime = new AtomicLong();
            DefaultAccessTokenProvider provider = new DefaultAccessTokenProvider(
                    client.auth(), config.getTokenRefreshAheadSeconds(), nanoTime::get);

            AccessToken original = provider.getAccessToken();
            nanoTime.set(TimeUnit.SECONDS.toNanos(179));
            assertSame(original, provider.getAccessToken());
            assertEquals(1, server.getRequestCount());

            nanoTime.set(TimeUnit.SECONDS.toNanos(180));
            AccessToken refreshed = provider.getAccessToken();
            assertEquals("token-two", refreshed.getAccessToken());
            provider.invalidate(original);
            assertSame(refreshed, provider.getAccessToken());

            provider.invalidate();
            assertEquals("token-three", provider.getAccessToken().getAccessToken());
            assertEquals(3, server.getRequestCount());
        }
    }

    @Test
    void concurrentCallersShareOneTokenRequest() throws Exception {
        server.enqueue(tokenResponse("single-flight", 60).setBodyDelay(150, TimeUnit.MILLISECONDS));
        BaifenkaoOpenConfig config = config(0);
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            DefaultAccessTokenProvider provider = new DefaultAccessTokenProvider(client.auth(), config);
            int workers = 8;
            ExecutorService pool = Executors.newFixedThreadPool(workers);
            CountDownLatch ready = new CountDownLatch(workers);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<AccessToken>> responses = new ArrayList<>();
            try {
                for (int i = 0; i < workers; i++) {
                    responses.add(pool.submit(() -> {
                        ready.countDown();
                        if (!start.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("Concurrent test did not start");
                        }
                        return provider.getAccessToken();
                    }));
                }
                assertTrue(ready.await(5, TimeUnit.SECONDS));
                start.countDown();
                AccessToken shared = responses.get(0).get(5, TimeUnit.SECONDS);
                assertEquals("single-flight", shared.getAccessToken());
                for (Future<AccessToken> response : responses) {
                    assertSame(shared, response.get(5, TimeUnit.SECONDS));
                }
                assertEquals(1, server.getRequestCount());
            } finally {
                pool.shutdownNow();
            }
        }
    }

    @Test
    void refreshesRejectedBearerTokenAndReplaysSameRequest() throws Exception {
        enqueueToken("expired-token", 3600);
        server.enqueue(response(401, ErrorCode.UNAUTHENTICATED, "expired", "null"));
        enqueueToken("fresh-token", 3600);
        server.enqueue(response(200, ErrorCode.OK, "ok", "\"done\""));

        try (AuthenticatedExecution execution = new AuthenticatedExecution(config(0))) {
            assertEquals("done", execution.post(new PatchRequest(PatchField.of("parent-1"))));
        }

        assertEquals(4, server.getRequestCount());
        assertEquals(TOKEN_PATH, takeRequest().getPath());
        RecordedRequest original = takeRequest();
        assertEquals("Bearer expired-token", original.getHeader("Authorization"));
        RecordedRequest refresh = takeRequest();
        assertEquals(TOKEN_PATH, refresh.getPath());
        assertNull(refresh.getHeader("Authorization"));
        RecordedRequest retry = takeRequest();
        assertEquals(DEPARTMENT_LIST_PATH, retry.getPath());
        assertEquals("Bearer fresh-token", retry.getHeader("Authorization"));
        assertEquals(original.getBody().readUtf8(), retry.getBody().readUtf8());
    }

    @Test
    void stopsAfterOneAuthenticationRetry() {
        enqueueToken("expired-token", 3600);
        server.enqueue(response(401, ErrorCode.UNAUTHENTICATED, "expired", "null"));
        enqueueToken("fresh-token", 3600);
        server.enqueue(response(401, ErrorCode.UNAUTHENTICATED, "still rejected", "null"));

        try (AuthenticatedExecution execution = new AuthenticatedExecution(config(0))) {
            BaifenkaoApiException failure = assertThrows(BaifenkaoApiException.class,
                    () -> execution.post(Collections.emptyMap()));
            assertEquals(401, failure.getHttpStatus());
            assertEquals(ErrorCode.UNAUTHENTICATED, failure.getCode());
            assertEquals("still rejected", failure.getMessage());
        }
        assertEquals(4, server.getRequestCount());
    }

    @Test
    void refreshesRejectedTokenThroughSuppliedProvider() throws Exception {
        AccessToken rejectedToken = new AccessToken("shared-token", 3600);
        AccessToken refreshedToken = new AccessToken("refreshed-token", 3600);
        AccessTokenProvider provider = new AccessTokenProvider() {
            private AccessToken current = rejectedToken;

            @Override
            public AccessToken getAccessToken() {
                return current;
            }

            @Override
            public void invalidate() {
                throw new AssertionError("Expected token-specific invalidation");
            }

            @Override
            public void invalidate(AccessToken token) {
                assertSame(rejectedToken, token);
                current = refreshedToken;
            }
        };
        server.enqueue(response(401, ErrorCode.UNAUTHENTICATED, "expired", "null"));
        server.enqueue(response(200, ErrorCode.OK, "ok", "{}"));

        BaifenkaoOpenConfig config = config(0);
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config, new OkHttpTransport(config), provider)) {
            assertNotNull(client.departments().get("department-1"));
        }

        assertEquals(2, server.getRequestCount());
        RecordedRequest original = takeRequest();
        RecordedRequest retry = takeRequest();
        assertEquals("/api/integration/v1/departments/get", original.getPath());
        assertEquals(original.getPath(), retry.getPath());
        assertEquals("Bearer shared-token", original.getHeader("Authorization"));
        assertEquals("Bearer refreshed-token", retry.getHeader("Authorization"));
    }

    @Test
    void retriesRateLimitResponsesWithBackoffAndKeepsToken() throws Exception {
        enqueueToken("cached-token", 3600);
        server.enqueue(response(429, ErrorCode.RATE_LIMIT_EXCEEDED, "limited", "null"));
        server.enqueue(response(429, ErrorCode.RATE_LIMIT_EXCEEDED, "still limited", "null"));
        server.enqueue(response(200, ErrorCode.OK, "ok", "\"done\""));

        try (AuthenticatedExecution execution = new AuthenticatedExecution(config(2))) {
            long startedAt = System.nanoTime();
            assertEquals("done", execution.post(Collections.emptyMap()));
            assertTrue(System.nanoTime() - startedAt >= TimeUnit.MILLISECONDS.toNanos(150));
        }
        assertEquals(4, server.getRequestCount());
        assertEquals(TOKEN_PATH, takeRequest().getPath());
        for (int i = 0; i < 3; i++) {
            RecordedRequest request = takeRequest();
            assertEquals(DEPARTMENT_LIST_PATH, request.getPath());
            assertEquals("Bearer cached-token", request.getHeader("Authorization"));
        }
    }

    @Test
    void doesNotRetryRateLimitByDefault() {
        server.enqueue(response(429, ErrorCode.RATE_LIMIT_EXCEEDED, "limited", "null"));
        BaifenkaoOpenConfig config = configBuilder().build();

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config)) {
            BaifenkaoApiException failure = assertThrows(BaifenkaoApiException.class,
                    client.auth()::issueAccessToken);
            assertEquals(429, failure.getHttpStatus());
            assertEquals(ErrorCode.RATE_LIMIT_EXCEEDED, failure.getCode());
        }
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void reportsBusinessErrorAtHttp200WithoutExposingResponseInToString() {
        String message = APP_SECRET + " sensitive-token login-code 13800138000";
        server.enqueue(response(200, ErrorCode.INVALID_CREDENTIALS, message, "\"unexpected data\""));

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config(0))) {
            BaifenkaoApiException failure = assertThrows(BaifenkaoApiException.class,
                    client.auth()::issueAccessToken);
            assertEquals(200, failure.getHttpStatus());
            assertEquals(ErrorCode.INVALID_CREDENTIALS, failure.getCode());
            assertEquals(message, failure.getMessage());
            assertEquals("trace-123", failure.getTraceId());
            assertEquals(BaifenkaoApiException.class.getName()
                    + "{httpStatus=200, code=INVALID_CREDENTIALS, traceId=trace-123}", failure.toString());
            for (String sensitive : message.split(" ")) {
                assertFalse(failure.toString().contains(sensitive));
            }
        }
    }

    @Test
    void preservesTransportIOExceptionAsCause() {
        IOException timeout = new SocketTimeoutException("read timed out");
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config(0), request -> {
            throw timeout;
        })) {
            BaifenkaoTransportException failure = assertThrows(BaifenkaoTransportException.class,
                    client.auth()::issueAccessToken);
            assertEquals("Open Platform HTTP I/O failure", failure.getMessage());
            assertSame(timeout, failure.getCause());
        }
    }

    @Test
    void rejectsMalformedResponsesWithoutExposingParserInput() {
        server.enqueue(new MockResponse().setBody("invalid JSON " + APP_SECRET));

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config(0))) {
            BaifenkaoTransportException failure = assertThrows(BaifenkaoTransportException.class,
                    client.auth()::issueAccessToken);
            assertFalse(failure.getMessage().contains(APP_SECRET));
            assertNull(failure.getCause());
        }
    }

    @Test
    void rejectsInvalidResponseDataWithoutExposingParserInput() {
        server.enqueue(response(200, ErrorCode.OK, "ok",
                "{\"accessToken\":\"token-one\",\"expiresIn\":\"" + APP_SECRET + "\"}"));

        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(config(0))) {
            BaifenkaoTransportException failure = assertThrows(BaifenkaoTransportException.class,
                    client.auth()::issueAccessToken);
            assertEquals("Invalid Open Platform response data", failure.getMessage());
            assertNull(failure.getCause());
        }
    }

    @Test
    void serializesOmittedClearedAndPresentPatchFields() throws Exception {
        enqueueToken("token-one", 3600);
        for (int i = 0; i < 3; i++) {
            server.enqueue(response(200, ErrorCode.OK, "ok", "\"done\""));
        }
        try (AuthenticatedExecution execution = new AuthenticatedExecution(config(0))) {
            execution.post(new PatchRequest(PatchField.omitted()));
            execution.post(new PatchRequest(PatchField.cleared()));
            execution.post(new PatchRequest(PatchField.of("")));
        }

        assertEquals(TOKEN_PATH, takeRequest().getPath());
        assertEquals("{}", takeRequest().getBody().readUtf8());
        assertEquals("{\"parentExternalDepartmentId\":null}", takeRequest().getBody().readUtf8());
        assertEquals("{\"parentExternalDepartmentId\":\"\"}", takeRequest().getBody().readUtf8());
    }

    private RecordedRequest takeRequest() throws InterruptedException {
        RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
        assertNotNull(request);
        return request;
    }

    private BaifenkaoOpenConfig config(int maxRetries) {
        return configBuilder().maxRateLimitRetries(maxRetries).build();
    }

    private BaifenkaoOpenConfig.Builder configBuilder() {
        return BaifenkaoOpenConfig.builder().baseUrl(server.url("/") + "//")
                .appId("123").appSecret(APP_SECRET).readTimeoutMillis(2000);
    }

    private void enqueueToken(String token, int expiresIn) {
        server.enqueue(tokenResponse(token, expiresIn));
    }

    private static MockResponse tokenResponse(String token, int expiresIn) {
        return response(200, ErrorCode.OK, "ok",
                "{\"accessToken\":\"" + token + "\",\"expiresIn\":" + expiresIn + "}");
    }

    private static MockResponse response(int status, String code, String message, String data) {
        return new MockResponse().setResponseCode(status).addHeader("Content-Type", "application/json")
                .setBody("{\"code\":\"" + code + "\",\"message\":\"" + message
                        + "\",\"traceId\":\"trace-123\",\"data\":" + data + "}");
    }

    private static final class AuthenticatedExecution implements AutoCloseable {
        private final OkHttpTransport transport;
        private final OpenApiExecutor executor;
        private final AccessTokenProvider tokens;

        private AuthenticatedExecution(BaifenkaoOpenConfig config) {
            transport = new OkHttpTransport(config);
            executor = new OpenApiExecutor(config, transport);
            tokens = new DefaultAccessTokenProvider(new AuthService(config, executor), config);
        }

        private String post(Object request) {
            return executor.postAuthenticated(DEPARTMENT_LIST_PATH, request, STRING_TYPE, tokens);
        }

        @Override
        public void close() {
            transport.close();
        }
    }

    private static final class PatchRequest {
        private final PatchField<String> parentExternalDepartmentId;

        private PatchRequest(PatchField<String> parentExternalDepartmentId) {
            this.parentExternalDepartmentId = parentExternalDepartmentId;
        }

        public PatchField<String> getParentExternalDepartmentId() {
            return parentExternalDepartmentId;
        }
    }
}
