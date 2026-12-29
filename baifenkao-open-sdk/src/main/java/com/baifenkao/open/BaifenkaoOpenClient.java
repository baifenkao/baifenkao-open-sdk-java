package com.baifenkao.open;

import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.auth.DefaultAccessTokenProvider;
import com.baifenkao.open.http.HttpTransport;
import com.baifenkao.open.http.OkHttpTransport;
import com.baifenkao.open.internal.OpenApiExecutor;
import com.baifenkao.open.service.AuthService;
import com.baifenkao.open.service.DepartmentService;
import com.baifenkao.open.service.SsoService;
import com.baifenkao.open.service.UserService;

import java.util.Objects;

/**
 * Entry point for the <a href="https://www.baifenkao.com">Baifenkao</a> Java SDK.
 * See the <a href="https://docs.baifenkao.com/open-platform/overview.html">Open Platform documentation</a>.
 */
public final class BaifenkaoOpenClient implements AutoCloseable {
    private final BaifenkaoOpenConfig config;
    private final HttpTransport transport;
    private final AuthService auth;
    private final SsoService sso;
    private final DepartmentService departments;
    private final UserService users;

    public BaifenkaoOpenClient(BaifenkaoOpenConfig config) {
        this(config, new OkHttpTransport(config));
    }

    /** Creates a client that owns the supplied transport and closes it on shutdown. */
    public BaifenkaoOpenClient(BaifenkaoOpenConfig config, HttpTransport transport) {
        this(config, transport, null);
    }

    /**
     * Creates a client that owns the supplied transport and uses the supplied token provider for authenticated requests.
     * A {@code null} token provider selects the default in-memory provider.
     */
    public BaifenkaoOpenClient(BaifenkaoOpenConfig config, HttpTransport transport, AccessTokenProvider tokenProvider) {
        this.config = Objects.requireNonNull(config, "config");
        this.transport = Objects.requireNonNull(transport, "transport");
        OpenApiExecutor executor = new OpenApiExecutor(config, transport);
        this.auth = new AuthService(config, executor);
        AccessTokenProvider tokens = tokenProvider == null ? new DefaultAccessTokenProvider(auth, config) : tokenProvider;
        this.sso = new SsoService(executor, tokens);
        this.departments = new DepartmentService(executor, tokens);
        this.users = new UserService(executor, tokens);
    }

    public AuthService auth() {
        return auth;
    }

    public SsoService sso() {
        return sso;
    }

    public DepartmentService departments() {
        return departments;
    }

    public UserService users() {
        return users;
    }

    public BaifenkaoOpenConfig config() {
        return config;
    }

    @Override
    public void close() {
        transport.close();
    }
}
