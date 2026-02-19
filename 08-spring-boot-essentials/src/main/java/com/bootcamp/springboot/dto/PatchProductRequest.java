package com.bootcamp.springboot.dto;

// Patch request - tüm alanlar optional
public record PatchProductRequest(
    String name,
    String description,
    Double price,
    String category,
    Integer stock
) {}

