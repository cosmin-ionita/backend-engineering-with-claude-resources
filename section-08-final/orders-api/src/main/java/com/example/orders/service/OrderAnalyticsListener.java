package com.example.orders.service;

import com.example.orders.events.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderAnalyticsListener {

    private static final Logger log = LoggerFactory.getLogger(OrderAnalyticsListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Analytics: recording order {} with {} items",
                event.orderId(), event.itemCount());
    }
}
