package com.bootcamp.springboot.controller;

import com.bootcamp.springboot.dto.*;
import com.bootcamp.springboot.exception.*;
import com.bootcamp.springboot.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * ============================================================================
 * REST Controller Best Practices - Senior Developer Bootcamp
 * ============================================================================
 *
 * Senior bir developer'ın controller yazarken dikkat etmesi gerekenler:
 *
 * 1. Doğru HTTP method'ları kullan (GET, POST, PUT, PATCH, DELETE)
 * 2. Doğru HTTP status code'ları döndür
 * 3. Request/Response DTO'ları kullan (Entity'yi doğrudan expose etme!)
 * 4. Validation uygula (@Valid)
 * 5. Pagination ve sorting destekle
 * 6. Proper error responses (ProblemDetail - RFC 7807)
 * 7. API versioning
 * ============================================================================
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    // ✅ Constructor injection (field injection KULLANMA!)
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET - Listele (paginated)
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(pageable));
    }

    // GET - Tek kayıt
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    // POST - Oluştur → 201 Created + Location header
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = URI.create("/api/v1/products/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    // PUT - Tamamını güncelle
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    // PATCH - Kısmi güncelle
    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patchProduct(
            @PathVariable Long id,
            @RequestBody PatchProductRequest request) {
        return ResponseEntity.ok(productService.patch(id, request));
    }

    // DELETE - Sil → 204 No Content
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.delete(id);
    }

    // GET - Arama
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam String query,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") double minPrice,
            @RequestParam(defaultValue = "999999") double maxPrice,
            Pageable pageable) {
        return ResponseEntity.ok(
                productService.search(query, category, minPrice, maxPrice, pageable));
    }
}

