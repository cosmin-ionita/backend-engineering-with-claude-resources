package com.example.orders.service;

import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.OrderDetailResponse;
import com.example.orders.dto.OrderStatsResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    UUID createOrder(CreateOrderRequest request);

    List<OrderDetailResponse> getOrdersByCustomer(Long customerId);

    List<OrderDetailResponse> searchByStatus(String status);

    void cancelOrder(UUID orderId);

    OrderStatsResponse getOrderStats();
}
