package com.relatos.comms.service;

import com.relatos.comms.dto.OrderCreatedEvent;
import com.relatos.comms.dto.OrderCreatedItemEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MailNotificationServiceTest {
    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendOrderCreatedEmailBuildsExpectedMessage() {
        MailNotificationService service = new MailNotificationService(mailSender, "noreply@relatosdepapel.com");

        OrderCreatedItemEvent item = new OrderCreatedItemEvent();
        item.setTitle("Relatos de Papel Vol. 1");
        item.setQuantity(2);

        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(25L);
        event.setUserEmail("lucia@relatosdepapel.com");
        event.setCreatedAt(LocalDateTime.parse("2026-06-18T10:30:00"));
        event.setTotal(new BigDecimal("26.70"));
        event.setItems(List.of(item));

        service.sendOrderCreatedEmail(event);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();

        assertThat(message.getFrom()).isEqualTo("noreply@relatosdepapel.com");
        assertThat(message.getTo()).containsExactly("lucia@relatosdepapel.com");
        assertThat(message.getSubject()).contains("pedido recibido");
        assertThat(message.getText()).contains("pedido #25");
        assertThat(message.getText()).contains("Relatos de Papel Vol. 1 x2");
        assertThat(message.getText()).contains("26.70 EUR");
    }
}
