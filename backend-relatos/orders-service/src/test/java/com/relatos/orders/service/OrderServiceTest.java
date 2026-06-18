package com.relatos.orders.service;

import com.relatos.orders.dto.CatalogueAvailabilityResponse;
import com.relatos.orders.dto.OrderItemRequest;
import com.relatos.orders.dto.OrderRequest;
import com.relatos.orders.dto.OrderResponse;
import com.relatos.orders.entity.BookOrder;
import com.relatos.orders.event.OrderCreatedEvent;
import com.relatos.orders.exception.BadRequestException;
import com.relatos.orders.exception.HiddenBookException;
import com.relatos.orders.exception.InsufficientStockException;
import com.relatos.orders.mapper.OrderMapper;
import com.relatos.orders.repository.OrderRepository;
import com.relatos.orders.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    private OrderMapper orderMapper = new OrderMapper();

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    private OrderService orderService;
    private AuthenticatedUser customer;
    private AuthenticatedUser admin;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, restTemplate, orderMapper, applicationEventPublisher);
        customer = new AuthenticatedUser(1L, "lucia@relatosdepapel.com", "Lucia", "ROLE_CUSTOMER");
        admin = new AuthenticatedUser(99L, "admin@relatosdepapel.com", "Admin", "ROLE_ADMIN");
    }

    @Test
    void placeOrderPersistsOrderAndPublishesEvent() {
        OrderRequest request = new OrderRequest();
        OrderItemRequest item = new OrderItemRequest();
        item.setBookId(7L);
        item.setQuantity(2);
        request.setItems(List.of(item));

        CatalogueAvailabilityResponse availability = new CatalogueAvailabilityResponse();
        availability.setId(7L);
        availability.setTitle("Relatos de Papel Vol. 7");
        availability.setExists(true);
        availability.setVisible(true);
        availability.setEnoughStock(true);
        availability.setPriceValid(true);
        availability.setPrice(new BigDecimal("16.05"));

        when(restTemplate.getForObject(
                eq("http://catalogue-service/books/{id}/availability?quantity={quantity}"),
                eq(CatalogueAvailabilityResponse.class),
                eq(7L),
                eq(2)
        )).thenReturn(availability);

        when(orderRepository.save(any(BookOrder.class))).thenAnswer(invocation -> {
            BookOrder order = invocation.getArgument(0);
            order.setId(25L);
            order.setCreatedAt(LocalDateTime.parse("2026-06-18T10:15:30"));
            return order;
        });

        OrderResponse response = orderService.placeOrder(request, customer);

        ArgumentCaptor<BookOrder> orderCaptor = ArgumentCaptor.forClass(BookOrder.class);
        verify(orderRepository).save(orderCaptor.capture());
        BookOrder persistedOrder = orderCaptor.getValue();

        assertThat(persistedOrder.getUserId()).isEqualTo(1L);
        assertThat(persistedOrder.getUserEmail()).isEqualTo("lucia@relatosdepapel.com");
        assertThat(persistedOrder.getItems()).hasSize(1);
        assertThat(persistedOrder.getTotalAmount()).isEqualByComparingTo("32.10");

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(applicationEventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getOrderId()).isEqualTo(25L);
        assertThat(eventCaptor.getValue().getUserEmail()).isEqualTo("lucia@relatosdepapel.com");

        assertThat(response.getId()).isEqualTo(25L);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("32.10");
    }

    @Test
    void placeOrderFailsWhenBookIsHidden() {
        OrderRequest request = new OrderRequest();
        OrderItemRequest item = new OrderItemRequest();
        item.setBookId(14L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        CatalogueAvailabilityResponse availability = new CatalogueAvailabilityResponse();
        availability.setId(14L);
        availability.setExists(true);
        availability.setVisible(false);
        availability.setEnoughStock(true);
        availability.setPriceValid(true);

        when(restTemplate.getForObject(any(String.class), eq(CatalogueAvailabilityResponse.class), eq(14L), eq(1)))
                .thenReturn(availability);

        assertThatThrownBy(() -> orderService.placeOrder(request, customer))
                .isInstanceOf(HiddenBookException.class)
                .hasMessage("El libro 14 está oculto");
    }

    @Test
    void placeOrderFailsWhenStockIsInsufficient() {
        OrderRequest request = new OrderRequest();
        OrderItemRequest item = new OrderItemRequest();
        item.setBookId(2L);
        item.setQuantity(5);
        request.setItems(List.of(item));

        CatalogueAvailabilityResponse availability = new CatalogueAvailabilityResponse();
        availability.setId(2L);
        availability.setExists(true);
        availability.setVisible(true);
        availability.setEnoughStock(false);
        availability.setPriceValid(true);

        when(restTemplate.getForObject(any(String.class), eq(CatalogueAvailabilityResponse.class), eq(2L), eq(5)))
                .thenReturn(availability);

        assertThatThrownBy(() -> orderService.placeOrder(request, customer))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("El libro no tiene stock suficiente");
    }

    @Test
    void findByIdRejectsAnotherUsersOrderForNonAdmin() {
        BookOrder order = new BookOrder();
        order.setId(5L);
        order.setUserId(42L);

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.findById(5L, customer))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("No tiene permisos para consultar órdenes de otro usuario");
    }

    @Test
    void findByIdAllowsAdminToInspectAnotherUsersOrder() {
        BookOrder order = new BookOrder();
        order.setId(5L);
        order.setUserId(42L);
        order.setUserEmail("cliente@relatosdepapel.com");
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.parse("2026-06-18T10:00:00"));
        order.setTotalAmount(new BigDecimal("10.00"));

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.findById(5L, admin);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getUserId()).isEqualTo(42L);
    }
}
