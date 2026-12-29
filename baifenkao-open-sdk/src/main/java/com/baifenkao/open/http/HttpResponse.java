package com.baifenkao.open.http;

import java.util.Objects;

/** HTTP status and response body returned by a transport. */
public final class HttpResponse {
    private final int statusCode;
    private final String body;

    public HttpResponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = Objects.requireNonNull(body, "body");
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }
}
