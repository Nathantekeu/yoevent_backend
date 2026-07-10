package com.yoevent;

import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * YoEvent Monolith Application.
 *
 * This single deployable JAR consolidates:
 *   - auth-service
 *   - event-service
 *   - ticketing-service
 *   - payment-service
 *   - notification-service
 *   - search-service
 *
 * All services retain their original package namespaces (com.yoevent.*_service.*).
 * Inter-service communication that previously used HTTP (RestTemplate) continues
 * to work via loopback since all endpoints are served on the same port.
 * Kafka messaging is replaced by Spring ApplicationEvents.
 */
@SpringBootApplication(scanBasePackages = "com.yoevent")
@EnableAsync
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "PT10M")
public class YoEventApplication {

    public static void main(String[] args) {
        SpringApplication.run(YoEventApplication.class, args);
    }
}
