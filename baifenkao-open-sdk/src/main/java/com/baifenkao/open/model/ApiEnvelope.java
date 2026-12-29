package com.baifenkao.open.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Common response envelope for Open Platform endpoints. */
public final class ApiEnvelope<T> {
    private final String code;
    private final String message;
    private final String traceId;
    private final T data;

    @JsonCreator
    public ApiEnvelope(@JsonProperty("code") String code, @JsonProperty("message") String message,
                       @JsonProperty("traceId") String traceId, @JsonProperty("data") T data) {
        this.code = code;
        this.message = message;
        this.traceId = traceId;
        this.data = data;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getTraceId() {
        return traceId;
    }

    public T getData() {
        return data;
    }
}
