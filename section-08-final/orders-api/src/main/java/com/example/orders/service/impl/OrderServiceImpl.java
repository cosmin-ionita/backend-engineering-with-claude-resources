package com.example.orders.service.impl;

import com.example.orders.domain.Order;
import com.example.orders.events.OrderCancelledEvent;
import com.example.orders.events.OrderCreatedEvent;
import com.example.orders.domain.OrderItem;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.OrderDetailResponse;
import com.example.orders.dto.OrderItemResponse;
import com.example.orders.dto.OrderStatsResponse;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;
    private final Timer createOrderTimer;

    public OrderServiceImpl(OrderRepository orderRepository, ApplicationEventPublisher eventPublisher,
                            MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.meterRegistry = meterRegistry;

        this.createOrderTimer = Timer.builder("orders.creation.duration")
                .tag("operation", "create")
                .description("Time taken to create an order")
                .register(meterRegistry);

        meterRegistry.gauge("orders.pending.count",
                List.of(io.micrometer.core.instrument.Tag.of("status", "PENDING")),
                orderRepository,
                repo -> repo.countByStatus(OrderStatus.PENDING));
    }

    @Override
    @Transactional
    public UUID createOrder(CreateOrderRequest request) {
        return createOrderTimer.record(() -> {
            Order order = new Order(request.customerId(), request.shippingAddress(), OrderStatus.PENDING);

            request.items().forEach(itemRequest -> {
                OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.quantity());
                order.addItem(item);
            });

            Order saved = orderRepository.save(order);

            Counter.builder("orders.created")
                    .tag("status", saved.getStatus().name())
                    .description("Total orders created")
                    .register(meterRegistry)
                    .increment();

            eventPublisher.publishEvent(new OrderCreatedEvent(
                    saved.getId(), saved.getCustomerId(), saved.getItems().size()));

            return saved.getId();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetailResponse> getOrdersByCustomer(Long customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);

        return orders.stream()
                .map(this::toDetailResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetailResponse> searchByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Order status is required. Valid values: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED");
        }

        OrderStatus orderStatus;
        try {
            orderStatus = OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid order status. Valid values: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED");
        }

        List<Order> orders = orderRepository.findByStatus(orderStatus);

        return orders.stream()
                .map(this::toDetailResponse)
                .toList();
    }

    private static final Set<OrderStatus> CANCELLABLE_STATUSES =
            EnumSet.of(OrderStatus.PENDING, OrderStatus.CONFIRMED);

    @Override
    @Transactional
    public void cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (!CANCELLABLE_STATUSES.contains(order.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot cancel order with status " + order.getStatus()
                            + ". Only PENDING or CONFIRMED orders can be cancelled.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        eventPublisher.publishEvent(new OrderCancelledEvent(
                order.getId(), order.getCustomerId(), "Cancelled by customer"));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderStatsResponse getOrderStats() {
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        long shippedOrders = orderRepository.countByStatus(OrderStatus.SHIPPED);
        long cancelledOrders = orderRepository.countByStatus(OrderStatus.CANCELLED);
        return new OrderStatsResponse(totalOrders, pendingOrders, shippedOrders, cancelledOrders);
    }

    private OrderDetailResponse toDetailResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> new OrderItemResponse(item.getProductId(), item.getQuantity()))
                .toList();

        return new OrderDetailResponse(
                order.getId(),
                order.getCustomerId(),
                order.getShippingAddress(),
                order.getStatus().name(),
                itemResponses
        );
    }
}
