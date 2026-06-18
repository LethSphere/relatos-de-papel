package com.relatos.orders.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderCreatedRabbitPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderCreatedRabbitPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public OrderCreatedRabbitPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${orders.events.exchange}") String exchange,
            @Value("${orders.events.routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        LOGGER.info("Published ORDER_CREATED event for orderId={}", event.getOrderId());
    }
}
