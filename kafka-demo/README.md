# Kafka Producer/Consumer Demo

One Spring Boot app that both produces and consumes — simplest way to see
the full loop without needing two separate services running.

## Run
```bash
docker-compose up -d      # Kafka + Zookeeper
mvn spring-boot:run       # app on 8092
```

## Try it
```bash
curl -X POST http://localhost:8092/orders \
  -H "Content-Type: application/json" \
  -d '{"product":"Keyboard","quantity":2}'
```

Watch the console logs — you'll see both:
```
Published order <id> to partition 1
Consumed order event: orderId=<id>, product=Keyboard, qty=2, ...
```

## What each piece does

- `config/KafkaTopicConfig.java` — declares the `order-events` topic (3 partitions, replication factor 1) so it exists automatically when the app starts
- `producer/OrderEventProducer.java` — sends the event, keyed by `orderId`. Keying matters: Kafka guarantees ordering *within* a partition, so using orderId as the key means every event for the same order always lands on the same partition and is processed in order
- `consumer/OrderEventConsumer.java` — `@KafkaListener` picks up messages as they arrive. The `groupId` controls scaling: multiple instances with the *same* group-id split the partitions between them (each message processed once); different group-ids each get a full independent copy of the stream
- `application.yml` — uses `JsonSerializer`/`JsonDeserializer` so `OrderEvent` objects are sent as JSON over the wire, not raw strings (contrast with the plain `StringSerializer` used in the earlier microservices-demo repo)

## Things to try next

- Run **two instances** of this app on different ports with the same `group-id` in application.yml — post several orders and watch the console logs split between them
- Change `group-id` on one instance — now both instances get every message independently
- `docker exec -it kafka-demo-kafka-1 kafka-console-consumer --bootstrap-server localhost:9092 --topic order-events --from-beginning` to see raw messages on the topic outside of Spring entirely
