package com.relatos.orders.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {
    @Bean
    public TopicExchange ordersExchange(@Value("${orders.events.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue ordersQueue(@Value("${orders.events.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding ordersBinding(Queue ordersQueue, TopicExchange ordersExchange, @Value("${orders.events.routing-key}") String routingKey) {
        return BindingBuilder.bind(ordersQueue).to(ordersExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
