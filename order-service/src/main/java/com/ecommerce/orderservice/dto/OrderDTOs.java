package com.ecommerce.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

// ─── Request DTOs ───────────────────────────────────────────────────────────

public class OrderDTOs {

    @Data
    public static class CreateOrderRequest {

        @NotNull(message = "El userId es obligatorio")
        private Long userId;

        @NotEmpty(message = "La orden debe tener al menos un item")
        @Valid
        private List<OrderItemRequest> items;
    }

    @Data
    public static class OrderItemRequest {

        @NotNull(message = "El productId es obligatorio")
        private Long productId;

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        private Integer quantity;
    }
}
