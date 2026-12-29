package com.baifenkao.open;

import okhttp3.HttpUrl;

/** Immutable configuration for the Baifenkao Open Platform. */
public final class BaifenkaoOpenConfig {
    public static final String DEFAULT_BASE_URL = "https://api.baifenkao.com";

    private final String appId;
    private final String appSecret;
    private final String baseUrl;
    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;
    private final long tokenRefreshAheadSeconds;
    private final int maxRateLimitRetries;

    private BaifenkaoOpenConfig(Builder builder) {
        if (builder.appId == null || !builder.appId.matches("[0-9]{1,19}")) {
            throw new IllegalArgumentException("appId must contain 1 to 19 digits");
        }
        if (builder.appSecret == null || builder.appSecret.isEmpty()
                || builder.appSecret.codePointCount(0, builder.appSecret.length()) > 64) {
            throw new IllegalArgumentException("appSecret must contain 1 to 64 characters");
        }
        this.appId = builder.appId;
        this.appSecret = builder.appSecret;
        this.baseUrl = normalizeBaseUrl(builder.baseUrl);
        this.connectTimeoutMillis = builder.connectTimeoutMillis;
        this.readTimeoutMillis = builder.readTimeoutMillis;
        this.tokenRefreshAheadSeconds = builder.tokenRefreshAheadSeconds;
        this.maxRateLimitRetries = builder.maxRateLimitRetries;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        HttpUrl url = baseUrl == null ? null : HttpUrl.parse(baseUrl);
        if (url == null || !url.username().isEmpty() || !url.password().isEmpty()
                || url.query() != null || url.fragment() != null) {
            throw new IllegalArgumentException("baseUrl must be an HTTP(S) URL without credentials, query or fragment");
        }
        return url.toString().replaceFirst("/+$", "");
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getAppId() {
        return appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public int getReadTimeoutMillis() {
        return readTimeoutMillis;
    }

    public long getTokenRefreshAheadSeconds() {
        return tokenRefreshAheadSeconds;
    }

    public int getMaxRateLimitRetries() {
        return maxRateLimitRetries;
    }

    @Override
    public String toString() {
        return "BaifenkaoOpenConfig{"
                + "appSecret=[REDACTED], connectTimeoutMillis=" + connectTimeoutMillis
                + ", readTimeoutMillis=" + readTimeoutMillis
                + ", tokenRefreshAheadSeconds=" + tokenRefreshAheadSeconds
                + ", maxRateLimitRetries=" + maxRateLimitRetries + '}';
    }

    public static final class Builder {
        private String appId;
        private String appSecret;
        private String baseUrl = DEFAULT_BASE_URL;
        private int connectTimeoutMillis = 5000;
        private int readTimeoutMillis = 15000;
        private long tokenRefreshAheadSeconds = 120;
        private int maxRateLimitRetries;

        private Builder() {
        }

        public Builder appId(String appId) {
            this.appId = appId;
            return this;
        }

        public Builder appSecret(String appSecret) {
            this.appSecret = appSecret;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder connectTimeoutMillis(int connectTimeoutMillis) {
            this.connectTimeoutMillis = nonNegative(connectTimeoutMillis, "connectTimeoutMillis");
            return this;
        }

        public Builder readTimeoutMillis(int readTimeoutMillis) {
            this.readTimeoutMillis = nonNegative(readTimeoutMillis, "readTimeoutMillis");
            return this;
        }

        public Builder tokenRefreshAheadSeconds(long tokenRefreshAheadSeconds) {
            this.tokenRefreshAheadSeconds = nonNegative(tokenRefreshAheadSeconds, "tokenRefreshAheadSeconds");
            return this;
        }

        public Builder maxRateLimitRetries(int maxRateLimitRetries) {
            this.maxRateLimitRetries = nonNegative(maxRateLimitRetries, "maxRateLimitRetries");
            return this;
        }

        private static int nonNegative(int value, String name) {
            nonNegative((long) value, name);
            return value;
        }

        private static long nonNegative(long value, String name) {
            if (value < 0) {
                throw new IllegalArgumentException(name + " must be non-negative");
            }
            return value;
        }

        public BaifenkaoOpenConfig build() {
            return new BaifenkaoOpenConfig(this);
        }
    }
}
