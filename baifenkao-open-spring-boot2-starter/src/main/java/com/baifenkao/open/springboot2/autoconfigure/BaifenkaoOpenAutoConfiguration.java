package com.baifenkao.open.springboot2.autoconfigure;

import com.baifenkao.open.BaifenkaoOpenClient;
import com.baifenkao.open.BaifenkaoOpenConfig;
import com.baifenkao.open.auth.AccessTokenProvider;
import com.baifenkao.open.http.HttpTransport;
import com.baifenkao.open.http.OkHttpTransport;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

/** Registers the SDK client when application credentials are configured. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "baifenkao.open", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(BaifenkaoOpenProperties.class)
public class BaifenkaoOpenAutoConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(BaifenkaoOpenClient.class)
    @Conditional(BaifenkaoOpenAutoConfiguration.ConfiguredCredentials.class)
    public BaifenkaoOpenClient baifenkaoOpenClient(BaifenkaoOpenProperties properties,
                                                  ObjectProvider<HttpTransport> transports,
                                                  ObjectProvider<AccessTokenProvider> tokenProviders) {
        BaifenkaoOpenConfig config = BaifenkaoOpenConfig.builder()
                .appId(properties.getAppId())
                .appSecret(properties.getAppSecret())
                .baseUrl(properties.getBaseUrl())
                .connectTimeoutMillis(properties.getConnectTimeoutMillis())
                .readTimeoutMillis(properties.getReadTimeoutMillis())
                .tokenRefreshAheadSeconds(properties.getTokenRefreshAheadSeconds())
                .maxRateLimitRetries(properties.getMaxRateLimitRetries())
                .build();
        HttpTransport transport = transports.getIfAvailable();
        AccessTokenProvider tokenProvider = tokenProviders.getIfAvailable();
        // Spring owns the supplied transport bean and manages its shutdown.
        HttpTransport clientTransport = transport == null ? new OkHttpTransport(config) : transport::execute;
        return new BaifenkaoOpenClient(config, clientTransport, tokenProvider);
    }

    static class ConfiguredCredentials extends SpringBootCondition {

        @Override
        public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
            Binder binder = Binder.get(context.getEnvironment());
            if (StringUtils.hasText(binder.bind("baifenkao.open.app-id", String.class).orElse(null))
                    && StringUtils.hasText(binder.bind("baifenkao.open.app-secret", String.class).orElse(null))) {
                return ConditionOutcome.match("Baifenkao Open Platform credentials are configured");
            }
            return ConditionOutcome.noMatch("Both baifenkao.open.app-id and baifenkao.open.app-secret are required");
        }
    }
}
