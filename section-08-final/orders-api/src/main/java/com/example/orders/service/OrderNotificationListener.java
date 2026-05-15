package com.example.orders.service;

import com.example.orders.events.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.net.ConnectException;

@Component
public class OrderNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(OrderNotificationListener.class);

    @Async("orderTaskExecutor")
    @EventListener
    @Retryable(
            retryFor = ConnectException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Sending notification for order {} on thread {}",
                event.orderId(), Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Notification sent for order {} on thread {}",
                event.orderId(), Thread.currentThread().getName());
    }

    @Recover
    public void recover(ConnectException ex, OrderCreatedEvent event) {
        log.error("All retry attempts exhausted for order {}. Manual follow-up required.",
                event.orderId(), ex);
    }
}
