package com.airline.api;

import com.airline.service.AirlineService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public AirlineService airlineService() {
        AirlineService service = new AirlineService();
        service.seedData();
        return service;
    }
}
