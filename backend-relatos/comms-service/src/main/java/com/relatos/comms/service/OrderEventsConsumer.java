package com.relatos.comms.service;

import com.relatos.comms.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventsConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderEventsConsumer.class);

    private final MailNotificationService mailNotificationService;

    public OrderEventsConsumer(MailNotificationService mailNotificationService) {
        this.mailNotificationService = mailNotificationService;
    }

    @RabbitListener(queues = "${orders.events.queue}")
    public void onOrderCreated(OrderCreatedEvent event) {
        try {
            LOGGER.info("Received ORDER_CREATED event for orderId={}", event.getOrderId());
            mailNotificationService.sendOrderCreatedEmail(event);
        } catch (Exception exception) {
            LOGGER.error("Failed to process ORDER_CREATED event for orderId={}", event.getOrderId(), exception);
        }
    }
}
