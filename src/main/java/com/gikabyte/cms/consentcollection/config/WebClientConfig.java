package com.gikabyte.cms.consentcollection.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    // ✅ Explicit Builder bean (FIXES YOUR ERROR)
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient dataPrincipalWebClient(
            WebClient.Builder webClientBuilder,
            @Value("${services.data-principal.base-url}") String baseUrl
    ) {
        return webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }
}
