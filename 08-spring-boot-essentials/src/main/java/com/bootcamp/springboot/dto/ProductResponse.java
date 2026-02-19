package com.bootcamp.springboot.dto;

import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    String description,
    Double price,
    String category,
    int stock,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

