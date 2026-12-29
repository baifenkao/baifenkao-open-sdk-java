package com.baifenkao.open.internal;

import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.auth.AccessToken;
import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.exception.BaifenkaoApiException;
import com.baifenkao.open.exception.BaifenkaoTransportException;
import com.baifenkao.open.http.HttpRequest;
import com.baifenkao.open.http.HttpResponse;
import com.baifenkao.open.http.HttpTransport;
import com.baifenkao.open.model.ApiEnvelope;
import com.baifenkao.open.model.ErrorCode;
import com.baifenkao.open.model.PatchField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/** Shared JSON protocol and retry handling for endpoint services. */
public final class OpenApiExecutor {
    private static final TypeReference<ApiEnvelope<JsonNode>> ENVELOPE =
            new TypeReference<ApiEnvelope<JsonNode>>() { };
    private static final ObjectMapper MAPPER = createMapper();

    private final BaifenkaoOpenConfig config;
    private final HttpTransport transport;

    public OpenApiExecutor(BaifenkaoOpenConfig config, HttpTransport transport) {
        this.config = Objects.requireNonNull(config, "config");
        this.transport = Objects.requireNonNull(transport, "transport");
    }

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        mapper.configOverride(PatchField.class).setIncludeAsProperty(
                JsonInclude.Value.construct(JsonInclude.Include.NON_EMPTY, JsonInclude.Include.USE_DEFAULTS));
        return mapper;
    }

    public <T> T postUnauthenticated(String path, Object requestBody, TypeReference<T> responseType) {
        return post(path, requestBody, responseType, null);
    }

    public <T> T postAuthenticated(String path, Object requestBody, TypeReference<T> responseType,
                                   AccessTokenProvider tokenProvider) {
        return post(path, requestBody, responseType, Objects.requireNonNull(tokenProvider, "tokenProvider"));
    }

    private <T> T post(String path, Object requestBody, TypeReference<T> responseType,
                       AccessTokenProvider tokenProvider) {
        String url = config.getBaseUrl() + path;
        String json = encode(requestBody);
        AccessToken token = tokenProvider == null ? null : tokenProvider.getAccessToken();
        boolean refreshed = false;
        int rateLimitRetries = 0;
        while (true) {
            HttpResponse response = send(url, json, token);
            ApiEnvelope<JsonNode> envelope = decodeEnvelope(response);
            int status = response.getStatusCode();
            String code = envelope.getCode();
            if (status == 200 && ErrorCode.OK.equals(code)) {
                return decodeData(envelope.getData(), responseType);
            }
            if (tokenProvider != null && !refreshed && isError(response, envelope, 401, ErrorCode.UNAUTHENTICATED)) {
                tokenProvider.invalidate(token);
                token = tokenProvider.getAccessToken();
                refreshed = true;
                continue;
            }
            if (isError(response, envelope, 429, ErrorCode.RATE_LIMIT_EXCEEDED)
                    && rateLimitRetries < config.getMaxRateLimitRetries()) {
                waitBeforeRetry(rateLimitRetries++);
                if (tokenProvider != null) {
                    token = tokenProvider.getAccessToken();
                }
                continue;
            }
            throw new BaifenkaoApiException(status, code, envelope.getMessage(), envelope.getTraceId());
        }
    }

    private static boolean isError(HttpResponse response, ApiEnvelope<?> envelope, int status, String code) {
        return response.getStatusCode() == status && code.equals(envelope.getCode());
    }

    private HttpResponse send(String url, String json, AccessToken token) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json");
        if (token != null) {
            headers.put("Authorization", "Bearer " + token.getAccessToken());
        }
        try {
            return transport.execute(new HttpRequest(url, headers, json));
        } catch (IOException failure) {
            throw new BaifenkaoTransportException("Open Platform HTTP I/O failure", failure);
        }
    }

    private static String encode(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException failure) {
            throw new BaifenkaoTransportException("Could not serialize Open Platform request");
        }
    }

    private static ApiEnvelope<JsonNode> decodeEnvelope(HttpResponse response) {
        try {
            ApiEnvelope<JsonNode> envelope = MAPPER.readValue(response.getBody(), ENVELOPE);
            if (envelope != null && envelope.getCode() != null) {
                return envelope;
            }
        } catch (JsonProcessingException failure) {
            // Parser messages can contain the original response.
        }
        throw new BaifenkaoTransportException("Invalid Open Platform response envelope");
    }

    private static <T> T decodeData(JsonNode data, TypeReference<T> responseType) {
        if (data == null || data.isNull()) {
            return null;
        }
        try {
            return MAPPER.readerFor(responseType).readValue(data);
        } catch (IOException failure) {
            throw new BaifenkaoTransportException("Invalid Open Platform response data");
        }
    }

    private static void waitBeforeRetry(int previousRetries) {
        long upperBoundMillis = Math.min(2000, 100L << Math.min(previousRetries, 5));
        long delayMillis = ThreadLocalRandom.current().nextLong(upperBoundMillis / 2, upperBoundMillis + 1);
        try {
            TimeUnit.MILLISECONDS.sleep(delayMillis);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new BaifenkaoTransportException("Interrupted while waiting to retry an Open Platform request");
        }
    }
}
