package com.baifenkao.open.model.sso;

import java.util.Objects;

/** Identifies the learner for whom to issue a login code. */
public final class LoginCodeRequest {
    private final String externalUserId;

    public LoginCodeRequest(String externalUserId) {
        this.externalUserId = Objects.requireNonNull(externalUserId, "externalUserId");
    }

    public String getExternalUserId() {
        return externalUserId;
    }
}
