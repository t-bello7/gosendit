package com.gosendit.gosendit.tracking.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class TrackingConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
