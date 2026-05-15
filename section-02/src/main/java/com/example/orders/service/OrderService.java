package com.example.orders.service;

import com.example.orders.dto.CreateOrderRequest;

import java.util.UUID;

public interface OrderService {

    UUID createOrder(CreateOrderRequest request);
}
