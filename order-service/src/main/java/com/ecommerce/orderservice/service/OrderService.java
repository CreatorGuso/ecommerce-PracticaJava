package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductServiceClient;
import com.ecommerce.orderservice.dto.OrderDTOs.CreateOrderRequest;
import com.ecommerce.orderservice.dto.OrderDTOs.OrderItemRequest;
import com.ecommerce.orderservice.dto.OrderResponse;
import com.ecommerce.orderservice.dto.OrderResponse.OrderItemResponse;
import com.ecommerce.orderservice.dto.OrderResponse.ProductInfo;
import com.ecommerce.orderservice.dto.ProductDTO;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.model.OrderItem;
import com.ecommerce.orderservice.model.OrderStatus;
import com.ecommerce.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    // ─── Crear Orden ─────────────────────────────────────────────────────────

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creando orden para usuario {}", request.getUserId());

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Construir orden vacía primero
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .userId(request.getUserId())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        // Procesar cada item
        for (OrderItemRequest itemRequest : request.getItems()) {
            ProductDTO product = productServiceClient.getProductById(itemRequest.getProductId());

            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(product.getId())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .build();

            order.getItems().add(orderItem);

            itemResponses.add(OrderItemResponse.builder()
                    .product(ProductInfo.builder()
                            .id(product.getId())
                            .name(product.getName())
                            .price(product.getPrice())
                            .build())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .build());
        }

        order.setTotalAmount(totalAmount);
        Order saved = orderRepository.save(order);

        // Asignar IDs a los items en la respuesta
        for (int i = 0; i < saved.getItems().size(); i++) {
            itemResponses.get(i).setId(saved.getItems().get(i).getId());
        }

        log.info("Orden {} creada exitosamente con total {}", saved.getOrderNumber(), totalAmount);

        return OrderResponse.builder()
                .id(saved.getId())
                .orderNumber(saved.getOrderNumber())
                .userId(saved.getUserId())
                .items(itemResponses)
                .totalAmount(saved.getTotalAmount())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    // ─── Obtener todas las órdenes ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ─── Obtener orden por ID ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Orden con ID " + id + " no encontrada"));
        return mapToResponse(order);
    }

    // ─── Obtener órdenes por usuario ──────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ─── Actualizar estado ────────────────────────────────────────────────────

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Orden con ID " + id + " no encontrada"));
        order.setStatus(newStatus);
        return mapToResponse(orderRepository.save(order));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private String generateOrderNumber() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String candidate = "ORD-" + year + "-" + timestamp;
        // Garantizar unicidad
        while (orderRepository.existsByOrderNumber(candidate)) {
            candidate = "ORD-" + year + "-" + (System.currentTimeMillis() % 100000);
        }
        return candidate;
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> {
                    // Para el listado, intentamos obtener info del producto (puede fallar)
                    ProductInfo productInfo;
                    try {
                        ProductDTO product = productServiceClient.getProductById(item.getProductId());
                        productInfo = ProductInfo.builder()
                                .id(product.getId())
                                .name(product.getName())
                                .price(product.getPrice())
                                .build();
                    } catch (Exception e) {
                        // Si product service no está disponible, mostramos lo que tenemos
                        productInfo = ProductInfo.builder()
                                .id(item.getProductId())
                                .name("Producto #" + item.getProductId())
                                .price(item.getUnitPrice())
                                .build();
                    }
                    return OrderItemResponse.builder()
                            .id(item.getId())
                            .product(productInfo)
                            .quantity(item.getQuantity())
                            .unitPrice(item.getUnitPrice())
                            .subtotal(item.getSubtotal())
                            .build();
                })
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .items(items)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
