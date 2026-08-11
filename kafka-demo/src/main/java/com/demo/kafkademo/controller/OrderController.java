package com.demo.kafkademo.controller;

import com.demo.kafkademo.model.OrderEvent;
import com.demo.kafkademo.producer.OrderEventProducer;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderEventProducer producer;

    public OrderController(OrderEventProducer producer) {
        this.producer = producer;
    }

    // POST /orders {"product": "Keyboard", "quantity": 2}
    @PostMapping
    public Map<String, String> placeOrder(@RequestBody Map<String, Object> body) {
        String orderId = UUID.randomUUID().toString();
        OrderEvent event = new OrderEvent(
                orderId,
                (String) body.get("product"),
                (Integer) body.get("quantity")
        );
        producer.publish(event);
        return Map.of("status", "published", "orderId", orderId);
    }
}
