package com.ecommerce.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

public class UserDTOs {

    @Data
    public static class CreateUserRequest {
        @NotBlank(message = "El nombre es obligatorio")
        private String name;

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "Email inválido")
        private String email;

        @NotBlank(message = "El teléfono es obligatorio")
        private String phone;

        @NotBlank(message = "La dirección es obligatoria")
        private String address;
    }

    @Data
    public static class UpdateUserRequest {
        private String name;
        private String phone;
        private String address;
    }

    @Data
    @Builder
    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private LocalDateTime createdAt;
    }
}
