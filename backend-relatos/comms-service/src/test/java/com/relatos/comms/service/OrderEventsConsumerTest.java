package com.relatos.comms.service;

import com.relatos.comms.dto.OrderCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class OrderEventsConsumerTest {
    @Mock
    private MailNotificationService mailNotificationService;

    @Test
    void onOrderCreatedDelegatesToMailService() {
        OrderEventsConsumer consumer = new OrderEventsConsumer(mailNotificationService);
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(10L);

        consumer.onOrderCreated(event);

        verify(mailNotificationService).sendOrderCreatedEmail(event);
    }

    @Test
    void onOrderCreatedSwallowsMailExceptions() {
        OrderEventsConsumer consumer = new OrderEventsConsumer(mailNotificationService);
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(10L);
        doThrow(new RuntimeException("smtp down")).when(mailNotificationService).sendOrderCreatedEmail(event);

        consumer.onOrderCreated(event);

        verify(mailNotificationService).sendOrderCreatedEmail(event);
        verifyNoMoreInteractions(mailNotificationService);
    }
}
