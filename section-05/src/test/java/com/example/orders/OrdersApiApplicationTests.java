package com.example.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class OrdersApiApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts without errors.
        // In Section 3 this will be backed by Testcontainers.
    }
}
