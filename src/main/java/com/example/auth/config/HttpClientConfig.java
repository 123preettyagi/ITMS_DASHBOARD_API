package com.example.auth.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/* 
@Configuration
@EnableConfigurationProperties(ItmsProperties.class)
public class HttpClientConfig {

    @Bean
    public RestTemplate restTemplate(
            RestTemplateBuilder builder,
            ItmsProperties props) {

        return builder
                .connectTimeout(Duration.ofMillis(
                        props.getConnectTimeoutMs()))
                .readTimeout(Duration.ofMillis(
                        props.getReadTimeoutMs()))
                .build();
    }
} */


@Configuration
@EnableConfigurationProperties(ItmsProperties.class)
public class HttpClientConfig {

    @Bean(name = "itmsRestTemplate")
    public RestTemplate itmsRestTemplate(
            RestTemplateBuilder builder,
            ItmsProperties props) {

        return builder
                .connectTimeout(Duration.ofMillis(
                        props.getConnectTimeoutMs()))
                .readTimeout(Duration.ofMillis(
                        props.getReadTimeoutMs()))
                .build();
    }
}