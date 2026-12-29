package com.baifenkao.open.http;

import java.io.IOException;

/** Pluggable synchronous JSON transport. */
public interface HttpTransport extends AutoCloseable {
    HttpResponse execute(HttpRequest request) throws IOException;

    @Override
    default void close() {
    }
}
