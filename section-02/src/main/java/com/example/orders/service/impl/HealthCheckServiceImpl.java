package com.example.orders.service.impl;

import com.example.orders.service.HealthCheckService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class HealthCheckServiceImpl implements HealthCheckService {

    @Override
    public Map<String, String> getStatus() {
        return Map.of("status", "UP");
    }
}
