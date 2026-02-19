package com.bootcamp.springboot.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * DTO'lar (Data Transfer Objects):
 * - Entity'yi doğrudan expose etme!
 * - Request ve Response için ayrı DTO'lar kullan
 * - Validation annotation'ları request DTO'larına koy
 * - Record kullanarak immutable DTO'lar oluştur (Java 16+)
 */

// Create Request
public record CreateProductRequest(
    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    String description,

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    Double price,

    @NotBlank(message = "Category is required")
    String category,

    @Min(value = 0, message = "Stock cannot be negative")
    int stock
) {}

