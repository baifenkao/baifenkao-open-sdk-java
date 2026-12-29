package com.baifenkao.open.springboot2.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration for the Baifenkao Open Platform client. */
@ConfigurationProperties("baifenkao.open")
public class BaifenkaoOpenProperties {
    /** Enable automatic creation of the Baifenkao Open Platform client. */
    private boolean enabled = true;

    /** Application ID issued by the Baifenkao Open Platform. */
    private String appId;

    /** Application secret issued by the Baifenkao Open Platform. */
    private String appSecret;

    /** Base URL of the Baifenkao Open Platform API. */
    private String baseUrl = "https://api.baifenkao.com";

    /** Connection timeout in milliseconds. */
    private int connectTimeoutMillis = 5000;

    /** Read timeout in milliseconds. */
    private int readTimeoutMillis = 15000;

    /** Refresh the cached access token this many seconds before it expires. */
    private long tokenRefreshAheadSeconds = 120;

    /** Maximum number of retries after a rate limit response. */
    private int maxRateLimitRetries = 0;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public int getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public void setConnectTimeoutMillis(int connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
    }

    public int getReadTimeoutMillis() {
        return readTimeoutMillis;
    }

    public void setReadTimeoutMillis(int readTimeoutMillis) {
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public long getTokenRefreshAheadSeconds() {
        return tokenRefreshAheadSeconds;
    }

    public void setTokenRefreshAheadSeconds(long tokenRefreshAheadSeconds) {
        this.tokenRefreshAheadSeconds = tokenRefreshAheadSeconds;
    }

    public int getMaxRateLimitRetries() {
        return maxRateLimitRetries;
    }

    public void setMaxRateLimitRetries(int maxRateLimitRetries) {
        this.maxRateLimitRetries = maxRateLimitRetries;
    }
}
