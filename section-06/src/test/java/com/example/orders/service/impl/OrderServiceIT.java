package com.example.orders.service.impl;

import com.example.orders.IntegrationTestBase;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderItem;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.CreateOrderItemRequest;
import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.OrderDetailResponse;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class OrderServiceIT extends IntegrationTestBase {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("createOrder: persists order to database and returns a non-null UUID")
    void createOrder_validRequest_persistsAndReturnsUuid() {
        CreateOrderRequest request = buildRequest(1L, "10 Main St",
                List.of(item(101L, 2), item(102L, 5)));

        UUID orderId = orderService.createOrder(request);

        assertThat(orderId).isNotNull();

        Optional<Order> loaded = orderRepository.findById(orderId);
        assertThat(loaded).isPresent();

        Order order = loaded.get();
        assertThat(order.getCustomerId()).isEqualTo(1L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getShippingAddress()).isEqualTo("10 Main St");

        List<OrderItem> items = order.getItems();
        assertThat(items).hasSize(2);
        assertThat(items).extracting(OrderItem::getProductId)
                .containsExactlyInAnyOrder(101L, 102L);
        assertThat(items).extracting(OrderItem::getQuantity)
                .containsExactlyInAnyOrder(2, 5);
    }

    @Test
    @DisplayName("getOrdersByCustomer: returns all orders for the given customer")
    void getOrdersByCustomer_twoOrders_returnsBoth() {
        Long customerId = 42L;
        orderService.createOrder(buildRequest(customerId, "Address A",
                List.of(item(1L, 1))));
        orderService.createOrder(buildRequest(customerId, "Address B",
                List.of(item(2L, 3), item(3L, 1))));

        List<OrderDetailResponse> results = orderService.getOrdersByCustomer(customerId);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(OrderDetailResponse::customerId)
                .containsOnly(customerId);
        assertThat(results).extracting(OrderDetailResponse::shippingAddress)
                .containsExactlyInAnyOrder("Address A", "Address B");
    }

    @Test
    @DisplayName("getOrdersByCustomer: returns only the requested customer's orders")
    void getOrdersByCustomer_multipleCustomers_returnsOnlyMatchingCustomer() {
        Long customerA = 100L;
        Long customerB = 200L;

        orderService.createOrder(buildRequest(customerA, "A's address",
                List.of(item(10L, 1))));
        orderService.createOrder(buildRequest(customerB, "B's address",
                List.of(item(20L, 2))));
        orderService.createOrder(buildRequest(customerA, "A's second address",
                List.of(item(30L, 4))));

        List<OrderDetailResponse> resultsA = orderService.getOrdersByCustomer(customerA);
        assertThat(resultsA).hasSize(2);
        assertThat(resultsA).extracting(OrderDetailResponse::customerId)
                .containsOnly(customerA);

        List<OrderDetailResponse> resultsB = orderService.getOrdersByCustomer(customerB);
        assertThat(resultsB).hasSize(1);
        assertThat(resultsB.get(0).customerId()).isEqualTo(customerB);
        assertThat(resultsB.get(0).shippingAddress()).isEqualTo("B's address");
    }

    private static CreateOrderRequest buildRequest(Long customerId, String address,
                                                    List<CreateOrderItemRequest> items) {
        return new CreateOrderRequest(customerId, items, address);
    }

    private static CreateOrderItemRequest item(Long productId, int quantity) {
        return new CreateOrderItemRequest(productId, quantity);
    }
}
