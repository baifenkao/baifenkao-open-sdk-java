package com.baifenkao.open.model.sso;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A single-use login code and its lifetime in seconds. */
public final class LoginCode {
    private final String code;
    private final int expiresIn;

    @JsonCreator
    public LoginCode(@JsonProperty("code") String code,
                     @JsonProperty("expiresIn") int expiresIn) {
        this.code = code;
        this.expiresIn = expiresIn;
    }

    public String getCode() {
        return code;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    @Override
    public String toString() {
        return "LoginCode{code=[REDACTED], expiresIn=" + expiresIn + '}';
    }
}
