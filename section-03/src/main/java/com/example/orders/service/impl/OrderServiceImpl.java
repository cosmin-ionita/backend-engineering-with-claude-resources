package com.example.orders.service.impl;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderItem;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.OrderDetailResponse;
import com.example.orders.dto.OrderItemResponse;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public UUID createOrder(CreateOrderRequest request) {
        Order order = new Order(request.customerId(), request.shippingAddress(), OrderStatus.PENDING);

        request.items().forEach(itemRequest -> {
            OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.quantity());
            order.addItem(item);
        });

        Order saved = orderRepository.save(order);
        return saved.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDetailResponse> getOrdersByCustomer(Long customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);

        return orders.stream()
                .map(this::toDetailResponse)
                .toList();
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

/**
 * 
 * 

Review all @Transactional annotations in the Orders API codebase and audit them.

For each method that has @Transactional, answer:
1. Is it on a public method of a Spring-managed bean? (If not, it's silently ignored)
2. Is it on the service layer, not the controller? (Architecture rule)
3. Should it be readOnly = true? (Read-only methods should declare this for
   Hibernate flush optimization)
4. Is the propagation level correct for what the method does?

List any problems you find and suggest fixes.

 */