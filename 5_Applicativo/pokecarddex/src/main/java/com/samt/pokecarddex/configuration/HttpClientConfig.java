package com.samt.pokecarddex.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

    @Bean
    public RestClient tcgDexClient() {
        return RestClient.builder()
                .baseUrl("https://api.tcgdex.net/v2")
                .defaultHeader("Accept", "application/json")
                .build();
    }
}
