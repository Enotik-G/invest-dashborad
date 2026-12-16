package org.example.investdashborad.tinvest;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration(proxyBeanMethods = false)
class TInvestConfiguration {

    @Bean
    TInvestClient tInvestClient(SslBundles bundles, @Value("${API_T_TOKEN:}") String token) {
        var http = HttpClient.newBuilder()
                .sslContext(bundles.getBundle("tinvest").createSslContext())
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(10));
        return new TInvestClient(RestClient.builder().requestFactory(factory), token);
    }

    @Bean
    @ConditionalOnProperty(name = "tinvest.check", havingValue = "true")
    ApplicationRunner checkTInvest(TInvestClient client) {
        return args -> LoggerFactory.getLogger(TInvestClient.class)
                .info("Т-Инвестиции — {}", client.checkConnection());
    }
}
