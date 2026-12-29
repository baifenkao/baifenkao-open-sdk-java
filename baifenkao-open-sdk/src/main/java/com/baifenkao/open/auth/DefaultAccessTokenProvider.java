package com.baifenkao.open.auth;

import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.service.AuthService;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** In-memory token cache shared by authenticated requests from the same client. */
public final class DefaultAccessTokenProvider implements AccessTokenProvider {
    private final AuthService authService;
    private final long refreshAheadSeconds;
    private final LongSupplier nanoTime;
    private final Object refreshLock = new Object();
    private volatile CachedToken cached;

    public DefaultAccessTokenProvider(AuthService authService, BaifenkaoOpenConfig config) {
        this(authService, config.getTokenRefreshAheadSeconds(), System::nanoTime);
    }

    DefaultAccessTokenProvider(AuthService authService, long refreshAheadSeconds, LongSupplier nanoTime) {
        if (refreshAheadSeconds < 0) {
            throw new IllegalArgumentException("refreshAheadSeconds must be non-negative");
        }
        this.authService = Objects.requireNonNull(authService, "authService");
        this.refreshAheadSeconds = refreshAheadSeconds;
        this.nanoTime = nanoTime;
    }

    @Override
    public AccessToken getAccessToken() {
        CachedToken current = cached;
        if (canReuse(current)) {
            return current.token;
        }
        synchronized (refreshLock) {
            current = cached;
            if (canReuse(current)) {
                return current.token;
            }
            AccessToken token = authService.issueAccessToken();
            long lifetime = TimeUnit.SECONDS.toNanos(token.getExpiresIn());
            long ahead = TimeUnit.SECONDS.toNanos(refreshAheadSeconds);
            // Preserve a reuse window when the configured lead time covers the token's whole lifetime.
            long refreshDelay = lifetime - (ahead >= lifetime ? lifetime / 2 : ahead);
            cached = new CachedToken(token, nanoTime.getAsLong() + refreshDelay);
            return token;
        }
    }

    private boolean canReuse(CachedToken current) {
        return current != null && current.refreshAt - nanoTime.getAsLong() > 0;
    }

    @Override
    public void invalidate() {
        synchronized (refreshLock) {
            cached = null;
        }
    }

    @Override
    public void invalidate(AccessToken rejectedToken) {
        synchronized (refreshLock) {
            if (cached != null && cached.token == rejectedToken) {
                cached = null;
            }
        }
    }

    private static final class CachedToken {
        private final AccessToken token;
        private final long refreshAt;

        private CachedToken(AccessToken token, long refreshAt) {
            this.token = token;
            this.refreshAt = refreshAt;
        }
    }
}
