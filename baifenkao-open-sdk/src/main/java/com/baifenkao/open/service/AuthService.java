package com.baifenkao.open.service;

import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.auth.AccessToken;
import com.baifenkao.open.exception.BaifenkaoTransportException;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Issues application access tokens using the configured credentials. */
public final class AuthService {
    private static final String TOKEN_PATH = "/api/integration/v1/auth/token";
    private static final TypeReference<AccessToken> TOKEN_TYPE = new TypeReference<AccessToken>() { };

    private final BaifenkaoOpenConfig config;
    private final OpenApiExecutor executor;

    public AuthService(BaifenkaoOpenConfig config, OpenApiExecutor executor) {
        this.config = Objects.requireNonNull(config, "config");
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    /** Requests a new token directly from the Open Platform. */
    public AccessToken issueAccessToken() {
        Map<String, String> credentials = new LinkedHashMap<>();
        credentials.put("appId", config.getAppId());
        credentials.put("appSecret", config.getAppSecret());
        AccessToken token = executor.postUnauthenticated(TOKEN_PATH, credentials, TOKEN_TYPE);
        if (token == null) {
            throw new BaifenkaoTransportException("Missing access token response data");
        }
        return token;
    }
}
