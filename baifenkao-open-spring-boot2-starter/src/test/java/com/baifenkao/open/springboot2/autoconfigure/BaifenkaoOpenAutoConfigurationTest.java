package com.baifenkao.open.springboot2.autoconfigure;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.auth.AccessToken;
import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.http.HttpRequest;
import com.baifenkao.open.http.HttpResponse;
import com.baifenkao.open.http.HttpTransport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class BaifenkaoOpenAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(HostApplication.class);

    @Test
    void discoversAndConfiguresClient() {
        runner.withPropertyValues(
                "baifenkao.open.app-id=00123",
                "baifenkao.open.app-secret=sample-secret",
                "baifenkao.open.base-url=https://example.com/",
                "baifenkao.open.connect-timeout-millis=2000",
                "baifenkao.open.read-timeout-millis=3000",
                "baifenkao.open.token-refresh-ahead-seconds=45",
                "baifenkao.open.max-rate-limit-retries=2"
        ).run(context -> {
            assertThat(context).hasSingleBean(BaifenkaoOpenClient.class);
            BaifenkaoOpenConfig config = context.getBean(BaifenkaoOpenClient.class).config();
            assertThat(config.getAppId()).isEqualTo("00123");
            assertThat(config.getAppSecret()).isEqualTo("sample-secret");
            assertThat(config.getBaseUrl()).isEqualTo("https://example.com");
            assertThat(config.getConnectTimeoutMillis()).isEqualTo(2000);
            assertThat(config.getReadTimeoutMillis()).isEqualTo(3000);
            assertThat(config.getTokenRefreshAheadSeconds()).isEqualTo(45);
            assertThat(config.getMaxRateLimitRetries()).isEqualTo(2);
            AbstractBeanDefinition definition = (AbstractBeanDefinition) context.getBeanFactory()
                    .getBeanDefinition("baifenkaoOpenClient");
            assertThat(definition.getDestroyMethodName()).isEqualTo("close");
        });
    }

    @Test
    void usesCustomTransportAndTokenProviderBeans() {
        AtomicInteger closeCount = new AtomicInteger();
        HttpTransport transport = new HttpTransport() {
            @Override
            public HttpResponse execute(HttpRequest request) {
                assertThat(request.getUrl()).endsWith("/departments/get");
                assertThat(request.getHeaders()).containsEntry("Authorization", "Bearer shared-token");
                return new HttpResponse(200, "{\"code\":\"OK\",\"data\":{}}");
            }

            @Override
            public void close() {
                closeCount.incrementAndGet();
            }
        };
        AccessTokenProvider tokenProvider = new AccessTokenProvider() {
            @Override
            public AccessToken getAccessToken() {
                return new AccessToken("shared-token", 3600);
            }

            @Override
            public void invalidate() {
                throw new AssertionError("The token was accepted");
            }
        };

        runner.withPropertyValues("baifenkao.open.app-id=00123", "baifenkao.open.app-secret=sample-secret")
                .withBean(HttpTransport.class, () -> transport,
                        bean -> ((AbstractBeanDefinition) bean).setDestroyMethodName("close"))
                .withBean(AccessTokenProvider.class, () -> tokenProvider)
                .run(context -> {
                    BaifenkaoOpenClient client = context.getBean(BaifenkaoOpenClient.class);
                    assertThat(client.departments().get("department-1")).isNotNull();
                });

        assertThat(closeCount.get()).isEqualTo(1);
    }

    @Test
    void usesDefaultTokenProviderWithCustomTransport() {
        HttpTransport transport = request -> {
            if (request.getUrl().endsWith("/auth/token")) {
                return new HttpResponse(200, "{\"code\":\"OK\",\"data\":"
                        + "{\"accessToken\":\"issued-token\",\"expiresIn\":3600}}");
            }
            assertThat(request.getUrl()).endsWith("/departments/get");
            assertThat(request.getHeaders()).containsEntry("Authorization", "Bearer issued-token");
            return new HttpResponse(200, "{\"code\":\"OK\",\"data\":{}}");
        };

        runner.withPropertyValues("baifenkao.open.app-id=00123", "baifenkao.open.app-secret=sample-secret")
                .withBean(HttpTransport.class, () -> transport)
                .run(context -> {
                    BaifenkaoOpenClient client = context.getBean(BaifenkaoOpenClient.class);
                    assertThat(client.departments().get("department-1")).isNotNull();
                });
    }

    @Test
    void bindsEnvironmentCredentialsAndUsesDefaults() {
        Map<String, Object> environment = new HashMap<>();
        environment.put("BAIFENKAO_OPEN_APPID", "00123");
        environment.put("BAIFENKAO_OPEN_APPSECRET", "sample-secret");

        runner.withInitializer(context -> context.getEnvironment().getPropertySources().addFirst(
                new SystemEnvironmentPropertySource("systemEnvironment", environment)))
                .run(context -> {
                    assertThat(context).hasSingleBean(BaifenkaoOpenClient.class);
                    BaifenkaoOpenConfig config = context.getBean(BaifenkaoOpenClient.class).config();
                    assertThat(config.getAppId()).isEqualTo("00123");
                    assertThat(config.getBaseUrl()).isEqualTo(BaifenkaoOpenConfig.DEFAULT_BASE_URL);
                    assertThat(config.getConnectTimeoutMillis()).isEqualTo(5000);
                    assertThat(config.getReadTimeoutMillis()).isEqualTo(15000);
                    assertThat(config.getTokenRefreshAheadSeconds()).isEqualTo(120);
                    assertThat(config.getMaxRateLimitRetries()).isZero();
                });
    }

    @Test
    void requiresBothCredentials() {
        runner.run(context -> assertThat(context).doesNotHaveBean(BaifenkaoOpenClient.class));
        runner.withPropertyValues("baifenkao.open.app-id=123")
                .run(context -> assertThat(context).doesNotHaveBean(BaifenkaoOpenClient.class));
        runner.withPropertyValues("baifenkao.open.app-secret=sample-secret")
                .run(context -> assertThat(context).doesNotHaveBean(BaifenkaoOpenClient.class));
        runner.withPropertyValues("baifenkao.open.app-id=123", "baifenkao.open.app-secret=")
                .run(context -> assertThat(context).doesNotHaveBean(BaifenkaoOpenClient.class));
    }

    @Test
    void canBeDisabled() {
        runner.withPropertyValues("baifenkao.open.enabled=false",
                        "baifenkao.open.app-id=123", "baifenkao.open.app-secret=sample-secret")
                .run(context -> assertThat(context).doesNotHaveBean(BaifenkaoOpenClient.class));
    }

    @Test
    void backsOffWhenApplicationProvidesClient() {
        try (BaifenkaoOpenClient client = new BaifenkaoOpenClient(BaifenkaoOpenConfig.builder()
                .appId("456").appSecret("custom-secret").build())) {
            runner.withBean("customClient", BaifenkaoOpenClient.class, () -> client)
                    .withPropertyValues("baifenkao.open.app-id=123", "baifenkao.open.app-secret=sample-secret")
                    .run(context -> {
                        assertThat(context).hasSingleBean(BaifenkaoOpenClient.class);
                        assertThat(context.getBean(BaifenkaoOpenClient.class)).isSameAs(client);
                    });
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class HostApplication {
    }
}
