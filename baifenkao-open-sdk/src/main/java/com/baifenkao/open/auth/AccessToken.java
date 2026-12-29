package com.baifenkao.open.auth;

import com.baifenkao.open.exception.BaifenkaoTransportException;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** An access token and its lifetime in seconds. */
public final class AccessToken {
    private final String accessToken;
    private final int expiresIn;

    @JsonCreator
    public AccessToken(@JsonProperty("accessToken") String accessToken,
                       @JsonProperty("expiresIn") int expiresIn) {
        if (accessToken == null || !accessToken.matches("[!-~]+") || expiresIn <= 0) {
            throw new BaifenkaoTransportException("Invalid access token response");
        }
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    @Override
    public String toString() {
        return "AccessToken{accessToken=[REDACTED], expiresIn=" + expiresIn + '}';
    }
}
