package com.bootcamp.springboot.service;

import com.bootcamp.springboot.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<ProductResponse> findAll(Pageable pageable);
    ProductResponse findById(Long id);
    ProductResponse create(CreateProductRequest request);
    ProductResponse update(Long id, UpdateProductRequest request);
    ProductResponse patch(Long id, PatchProductRequest request);
    void delete(Long id);
    Page<ProductResponse> search(String query, String category, double minPrice, double maxPrice, Pageable pageable);
}

