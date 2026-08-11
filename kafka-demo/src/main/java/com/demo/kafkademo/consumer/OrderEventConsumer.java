package com.demo.kafkademo.consumer;

import com.demo.kafkademo.model.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    // groupId matters: if you ran 2 instances of this app with the SAME group-id,
    // Kafka splits the topic's partitions between them (no duplicate processing).
    // With DIFFERENT group-ids, each instance gets its own full copy of every message.
    @KafkaListener(topics = "order-events", groupId = "kafka-demo-group")
    public void consume(OrderEvent event) {
        log.info("Consumed order event: orderId={}, product={}, qty={}, at={}",
                event.getOrderId(), event.getProduct(), event.getQuantity(), event.getTimestamp());

        // real handling would go here: update inventory, notify shipping, etc.
    }
}
