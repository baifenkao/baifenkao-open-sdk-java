package com.baifenkao.open.http;

import com.baifenkao.open.BaifenkaoOpenConfig;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Default transport backed by a reusable OkHttp connection pool. */
public final class OkHttpTransport implements HttpTransport {
    private static final Logger LOGGER = LoggerFactory.getLogger(OkHttpTransport.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String USER_AGENT = userAgent();

    private final OkHttpClient client;

    public OkHttpTransport(BaifenkaoOpenConfig config) {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(config.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS)
                .readTimeout(config.getReadTimeoutMillis(), TimeUnit.MILLISECONDS)
                .writeTimeout(config.getReadTimeoutMillis(), TimeUnit.MILLISECONDS)
                .followRedirects(false)
                .retryOnConnectionFailure(false)
                .build();
    }

    @Override
    public HttpResponse execute(HttpRequest request) throws IOException {
        Request.Builder builder = new Request.Builder().url(request.getUrl())
                .post(RequestBody.create(request.getBody(), JSON));
        request.getHeaders().forEach(builder::header);
        Request httpRequest = builder.header("User-Agent", USER_AGENT).build();

        long startedAt = System.nanoTime();
        try (Response response = client.newCall(httpRequest).execute()) {
            ResponseBody body = response.body();
            String json = body == null ? "" : body.string();
            LOGGER.debug("Open Platform HTTP status {} in {} ms", response.code(), elapsedMillis(startedAt));
            return new HttpResponse(response.code(), json);
        } catch (IOException failure) {
            LOGGER.debug("Open Platform HTTP I/O failure after {} ms", elapsedMillis(startedAt));
            throw failure;
        }
    }

    private static String userAgent() {
        String version = OkHttpTransport.class.getPackage().getImplementationVersion();
        return "baifenkao-open-sdk-java/" + (version == null ? "dev" : version)
                + " (Java/" + System.getProperty("java.version") + ')';
    }

    private static long elapsedMillis(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }

    @Override
    public void close() {
        client.dispatcher().cancelAll();
        client.dispatcher().executorService().shutdown();
        client.connectionPool().evictAll();
    }
}
