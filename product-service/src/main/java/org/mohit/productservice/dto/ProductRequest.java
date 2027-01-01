package org.mohit.productservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "product name is required")
        @Size(max = 150, message = "number of characters cannot exceed 150")
        String name,

        @NotBlank(message = "product sku is required")
        @Size(max = 50, message = "number of characters cannot exceed 50")
        String sku,

        @NotBlank(message = "product description is required")
        @Size(max = 1000, message = "number of characters cannot exceed 1000")
        String description,

        @NotBlank(message = "product name is required")
        @DecimalMin(value = "0.01", message = "price must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Price must have upto 10 digits")
        BigDecimal price,

        @NotBlank(message = "product stock quantity is required")
        @PositiveOrZero(message = "stock quantity cannot be negative")
        Integer stockQuantity
) {}
