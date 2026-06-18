package com.relatos.comms.service;

import com.relatos.comms.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailNotificationService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailNotificationService(JavaMailSender mailSender, @Value("${app.support.email-from}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendOrderCreatedEmail(OrderCreatedEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(event.getUserEmail());
        message.setSubject("Relatos de Papel - pedido recibido");
        message.setText(buildBody(event));
        mailSender.send(message);
        LOGGER.info("Order confirmation email sent to {}", event.getUserEmail());
    }

    private String buildBody(OrderCreatedEvent event) {
        StringBuilder builder = new StringBuilder();
        builder.append("Hola,\n\n");
        builder.append("Hemos recibido tu pedido #").append(event.getOrderId()).append(".\n");
        builder.append("Fecha: ").append(event.getCreatedAt()).append("\n");
        builder.append("Total: ").append(event.getTotal()).append(" EUR\n\n");
        builder.append("Productos:\n");
        event.getItems().forEach(item ->
                builder.append("- ").append(item.getTitle()).append(" x").append(item.getQuantity()).append("\n")
        );
        builder.append("\nGracias por comprar en Relatos de Papel.");
        return builder.toString();
    }
}
