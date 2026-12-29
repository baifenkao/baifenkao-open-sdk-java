package com.baifenkao.open.auth;

/** Supplies tokens for authenticated requests. */
public interface AccessTokenProvider {
    AccessToken getAccessToken();

    void invalidate();

    /**
     * Invalidates a token rejected by the server. Caching implementations can
     * override this method to preserve a token obtained by a concurrent refresh.
     */
    default void invalidate(AccessToken rejectedToken) {
        invalidate();
    }
}
