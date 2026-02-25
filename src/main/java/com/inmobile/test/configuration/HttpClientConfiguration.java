package com.inmobile.test.configuration;

import com.inmobile.test.client.GoogleTokenClient;
import com.inmobile.test.client.GoogleUserInfoClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class HttpClientConfiguration {
    @Bean
    GoogleTokenClient googleTokenClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://oauth2.googleapis.com")
                .build();
        return createClient(restClient, GoogleTokenClient.class);
    }

    @Bean
    GoogleUserInfoClient googleUserInfoClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://openidconnect.googleapis.com")
                .build();
        return createClient(restClient, GoogleUserInfoClient.class);
    }

    private <T> T createClient(RestClient restClient, Class<T> clientClass) {
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();
        return factory.createClient(clientClass);
    }
}
