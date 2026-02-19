package com.bootcamp.springboot.dto;

import jakarta.validation.constraints.*;

public record UpdateProductRequest(
    @NotBlank String name,
    String description,
    @NotNull @Positive Double price,
    @NotBlank String category,
    @Min(0) int stock
) {}

