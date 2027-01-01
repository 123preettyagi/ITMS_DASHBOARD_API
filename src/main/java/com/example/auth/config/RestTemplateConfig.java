package com.example.auth.config;

import java.time.Duration;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate parivahanRestTemplate(RestTemplateBuilder builder, ParivahanProperties props) 
    {
        return builder
                .connectTimeout(Duration.ofMillis(props.getTimeout().getConnectMs()))
                .readTimeout(Duration.ofMillis(props.getTimeout().getReadMs()))
                .build();
    }
    
}