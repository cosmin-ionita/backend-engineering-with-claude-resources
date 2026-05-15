package com.example.orders.service.impl;

import com.example.orders.IntegrationTestBase;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.OrderStatsResponse;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class OrderStatsIT extends IntegrationTestBase {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void getOrderStats_noOrders_returnsAllZeros() {
        OrderStatsResponse stats = orderService.getOrderStats();

        assertThat(stats.totalOrders()).isZero();
        assertThat(stats.pendingOrders()).isZero();
        assertThat(stats.shippedOrders()).isZero();
        assertThat(stats.cancelledOrders()).isZero();
    }

    @Test
    void getOrderStats_mixedStatuses_returnsCorrectCounts() {
        orderRepository.save(new Order(1L, "Address 1", OrderStatus.PENDING));
        orderRepository.save(new Order(2L, "Address 2", OrderStatus.PENDING));
        orderRepository.save(new Order(3L, "Address 3", OrderStatus.SHIPPED));
        orderRepository.save(new Order(4L, "Address 4", OrderStatus.CANCELLED));
        orderRepository.save(new Order(5L, "Address 5", OrderStatus.CANCELLED));
        orderRepository.save(new Order(6L, "Address 6", OrderStatus.CANCELLED));

        OrderStatsResponse stats = orderService.getOrderStats();

        assertThat(stats.totalOrders()).isEqualTo(6);
        assertThat(stats.pendingOrders()).isEqualTo(2);
        assertThat(stats.shippedOrders()).isEqualTo(1);
        assertThat(stats.cancelledOrders()).isEqualTo(3);
    }

    @Test
    void getOrderStats_onlyPendingOrders_returnsCorrectCounts() {
        orderRepository.save(new Order(1L, "Address 1", OrderStatus.PENDING));
        orderRepository.save(new Order(2L, "Address 2", OrderStatus.PENDING));

        OrderStatsResponse stats = orderService.getOrderStats();

        assertThat(stats.totalOrders()).isEqualTo(2);
        assertThat(stats.pendingOrders()).isEqualTo(2);
        assertThat(stats.shippedOrders()).isZero();
        assertThat(stats.cancelledOrders()).isZero();
    }
}
