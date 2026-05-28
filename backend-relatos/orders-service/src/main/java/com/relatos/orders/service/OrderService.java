package com.relatos.orders.service;

import com.relatos.orders.dto.CatalogueAvailabilityResponse;
import com.relatos.orders.dto.OrderItemRequest;
import com.relatos.orders.dto.OrderRequest;
import com.relatos.orders.dto.OrderResponse;
import com.relatos.orders.entity.BookOrder;
import com.relatos.orders.entity.OrderItem;
import com.relatos.orders.exception.BadRequestException;
import com.relatos.orders.exception.CatalogueCommunicationException;
import com.relatos.orders.exception.HiddenBookException;
import com.relatos.orders.exception.InsufficientStockException;
import com.relatos.orders.exception.ResourceNotFoundException;
import com.relatos.orders.mapper.OrderMapper;
import com.relatos.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.orderMapper = orderMapper;
    }

    public OrderResponse findById(Long id) {
        BookOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la orden con id " + id));
        return orderMapper.toResponse(order);
    }

    public List<OrderResponse> findRecentByUserId(Long userId) {
        return orderRepository.findTop5ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    public List<OrderResponse> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        LOGGER.info("Creating order for userId={} with {} item(s)", request.getUserId(), request.getItems().size());

        if (request.getItems().isEmpty()) {
            throw new BadRequestException("La orden debe incluir al menos un libro");
        }

        BookOrder order = new BookOrder();
        order.setUserId(request.getUserId());
        order.setUserEmail(request.getUserEmail().trim());
        order.setStatus("CREATED");

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            CatalogueAvailabilityResponse availability = fetchAvailability(itemRequest);
            validateAvailability(itemRequest, availability);

            OrderItem item = new OrderItem();
            item.setBookId(availability.getId());
            item.setTitle(availability.getTitle());
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(availability.getPrice());
            order.addItem(item);

            totalAmount = totalAmount.add(item.getLineTotal());
        }

        order.setTotalAmount(totalAmount);
        BookOrder savedOrder = orderRepository.save(order);
        LOGGER.info("Order {} created successfully for userId={}", savedOrder.getId(), savedOrder.getUserId());
        return orderMapper.toResponse(savedOrder);
    }

    private CatalogueAvailabilityResponse fetchAvailability(OrderItemRequest itemRequest) {
        try {
            LOGGER.info("Validating book {} against catalogue-service using Eureka", itemRequest.getBookId());
            return restTemplate.getForObject(
                    "http://catalogue-service/books/{id}/availability?quantity={quantity}",
                    CatalogueAvailabilityResponse.class,
                    itemRequest.getBookId(),
                    itemRequest.getQuantity()
            );
        } catch (HttpStatusCodeException exception) {
            HttpStatusCode statusCode = exception.getStatusCode();
            if (statusCode.is4xxClientError()) {
                throw new BadRequestException("No fue posible validar el libro " + itemRequest.getBookId() + " en catalogue-service");
            }
            throw new CatalogueCommunicationException("Fallo la comunicación con catalogue-service", exception);
        } catch (ResourceAccessException exception) {
            throw new CatalogueCommunicationException("No fue posible conectarse con catalogue-service", exception);
        }
    }

    private void validateAvailability(OrderItemRequest itemRequest, CatalogueAvailabilityResponse availability) {
        if (availability == null || !availability.isExists()) {
            throw new ResourceNotFoundException("El libro " + itemRequest.getBookId() + " no existe");
        }
        if (!availability.isVisible()) {
            throw new HiddenBookException("El libro " + itemRequest.getBookId() + " está oculto");
        }
        if (!availability.isEnoughStock()) {
            throw new InsufficientStockException("El libro no tiene stock suficiente");
        }
        if (!availability.isPriceValid()) {
            throw new BadRequestException("El libro " + itemRequest.getBookId() + " no tiene un precio válido");
        }
    }
}
