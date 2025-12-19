package com.sentinel.ticketingestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TicketIngestionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketIngestionServiceApplication.class, args);
    }
}
