package com.baifenkao.open.service;

import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.baifenkao.open.model.sso.LoginCode;
import com.baifenkao.open.model.sso.LoginCodeRequest;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Issues Open Platform single sign-on login codes and builds redirect URLs. */
public final class SsoService {
    private static final String CODE_PATH = "/api/integration/v1/sso/code";
    private static final TypeReference<LoginCode> CODE_TYPE = new TypeReference<LoginCode>() { };

    private final OpenApiExecutor executor;
    private final AccessTokenProvider tokens;

    public SsoService(OpenApiExecutor executor, AccessTokenProvider tokens) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.tokens = Objects.requireNonNull(tokens, "tokens");
    }

    public LoginCode issueLoginCode(String externalUserId) {
        return issueLoginCode(new LoginCodeRequest(externalUserId));
    }

    public LoginCode issueLoginCode(LoginCodeRequest request) {
        return executor.postAuthenticated(CODE_PATH, Objects.requireNonNull(request, "request"), CODE_TYPE, tokens);
    }

    /** Adds the encoded login code to the query, before any URL fragment. */
    public String buildRedirectUrl(String redirectBaseUrl, String loginCode) {
        Objects.requireNonNull(redirectBaseUrl, "redirectBaseUrl");
        Objects.requireNonNull(loginCode, "loginCode");
        int fragmentStart = redirectBaseUrl.indexOf('#');
        String base = fragmentStart < 0 ? redirectBaseUrl : redirectBaseUrl.substring(0, fragmentStart);
        String fragment = fragmentStart < 0 ? "" : redirectBaseUrl.substring(fragmentStart);
        String separator = "?";
        int queryStart = base.indexOf('?');
        if (queryStart >= 0) {
            separator = queryStart == base.length() - 1 || base.endsWith("&") ? "" : "&";
        }

        try {
            return base + separator + "code=" + URLEncoder.encode(loginCode, StandardCharsets.UTF_8.name()) + fragment;
        } catch (UnsupportedEncodingException failure) {
            throw new IllegalStateException("UTF-8 encoding is unavailable", failure);
        }
    }
}
