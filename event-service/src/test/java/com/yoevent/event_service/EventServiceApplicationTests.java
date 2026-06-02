package com.yoevent.event_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(properties = {
    "spring.liquibase.enabled=false"
})
class EventServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}