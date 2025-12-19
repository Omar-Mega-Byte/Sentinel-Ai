package com.sentinel.aiclassification.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Configuration for WebClient beans used for HTTP calls.
 */
@Configuration
public class RestClientConfig {

        @Value("${groq.api.url}")
        private String groqApiUrl;

        @Value("${groq.api.key}")
        private String groqApiKey;

        @Value("${groq.api.timeout}")
        private int groqTimeout;

        @Value("${ticket-ingestion.service.url}")
        private String ticketIngestionUrl;

        @Value("${ticket-ingestion.service.timeout}")
        private int ticketIngestionTimeout;

        /**
         * WebClient for Groq AI API calls.
         */
        @Bean
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        public WebClient groqWebClient() {
                HttpClient httpClient = HttpClient.create()
                                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, groqTimeout)
                                .responseTimeout(Duration.ofMillis(groqTimeout))
                                .doOnConnected(conn -> conn
                                                .addHandlerLast(new ReadTimeoutHandler(groqTimeout,
                                                                TimeUnit.MILLISECONDS))
                                                .addHandlerLast(new WriteTimeoutHandler(groqTimeout,
                                                                TimeUnit.MILLISECONDS)));

                return WebClient.builder()
                                .baseUrl(groqApiUrl)
                                .defaultHeader("Authorization", "Bearer " + groqApiKey)
                                .defaultHeader("Content-Type", "application/json")
                                .clientConnector(new ReactorClientHttpConnector(httpClient))
                                .build();
        }

        /**
         * WebClient for Ticket Ingestion Service calls.
         */
        @Bean
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        public WebClient ticketIngestionWebClient() {
                HttpClient httpClient = HttpClient.create()
                                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, ticketIngestionTimeout)
                                .responseTimeout(Duration.ofMillis(ticketIngestionTimeout))
                                .doOnConnected(conn -> conn
                                                .addHandlerLast(new ReadTimeoutHandler(ticketIngestionTimeout,
                                                                TimeUnit.MILLISECONDS))
                                                .addHandlerLast(new WriteTimeoutHandler(ticketIngestionTimeout,
                                                                TimeUnit.MILLISECONDS)));

                return WebClient.builder()
                                .baseUrl(ticketIngestionUrl)
                                .defaultHeader("Content-Type", "application/json")
                                .clientConnector(new ReactorClientHttpConnector(httpClient))
                                .build();
        }
}
