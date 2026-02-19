package com.bootcamp.api;

import java.util.*;

/**
 * ============================================================================
 * API DESIGN - Senior Developer Bootcamp
 * ============================================================================
 *
 * 1. REST API BEST PRACTICES
 * ===========================
 *
 * URL Tasarımı:
 * ✅ GET    /api/v1/users          → Listele
 * ✅ GET    /api/v1/users/123      → Tek kayıt
 * ✅ POST   /api/v1/users          → Oluştur → 201 Created
 * ✅ PUT    /api/v1/users/123      → Tümünü güncelle
 * ✅ PATCH  /api/v1/users/123      → Kısmi güncelle
 * ✅ DELETE /api/v1/users/123      → Sil → 204 No Content
 *
 * ❌ GET /api/v1/getUsers          → Fiil kullanma!
 * ❌ POST /api/v1/users/delete/123 → DELETE method kullan
 * ❌ GET /api/v1/user              → Çoğul kullan (users)
 *
 * İlişkili Kaynaklar:
 * GET /api/v1/users/123/orders         → Kullanıcının siparişleri
 * GET /api/v1/users/123/orders/456     → Belirli sipariş
 * POST /api/v1/users/123/orders        → Yeni sipariş oluştur
 *
 * Filtering, Sorting, Pagination:
 * GET /api/v1/products?category=electronics&minPrice=100&sort=price,desc&page=0&size=20
 *
 * HTTP Status Codes:
 * ┌──────────┬──────────────────────────────────────────────┐
 * │ 200 OK   │ Başarılı GET, PUT, PATCH                    │
 * │ 201      │ Başarılı POST (Created)                     │
 * │ 204      │ Başarılı DELETE (No Content)                 │
 * │ 400      │ Bad Request (validation error)               │
 * │ 401      │ Unauthorized (authentication required)       │
 * │ 403      │ Forbidden (insufficient permissions)         │
 * │ 404      │ Not Found                                    │
 * │ 409      │ Conflict (business rule violation)           │
 * │ 422      │ Unprocessable Entity (semantic error)        │
 * │ 429      │ Too Many Requests (rate limited)             │
 * │ 500      │ Internal Server Error                        │
 * │ 502      │ Bad Gateway                                  │
 * │ 503      │ Service Unavailable                          │
 * └──────────┴──────────────────────────────────────────────┘
 *
 * 2. API VERSIONING STRATEJİLERİ
 * ================================
 *
 * URL Path:    /api/v1/users → /api/v2/users (en yaygın)
 * Header:      Accept: application/vnd.myapp.v2+json
 * Query Param: /api/users?version=2
 *
 * 3. REST vs GraphQL vs gRPC
 * ===========================
 *
 * ┌──────────────┬──────────────┬──────────────┬──────────────┐
 * │              │ REST         │ GraphQL      │ gRPC         │
 * ├──────────────┼──────────────┼──────────────┼──────────────┤
 * │ Protocol     │ HTTP/JSON    │ HTTP/JSON    │ HTTP/2+Proto │
 * │ Data Format  │ JSON/XML     │ JSON         │ Protobuf     │
 * │ Contract     │ OpenAPI      │ Schema       │ Proto files  │
 * │ Fetching     │ Over/under   │ Exact fields │ Exact fields │
 * │ Real-time    │ Polling/SSE  │ Subscription │ Streaming    │
 * │ Performance  │ Good         │ Good         │ Excellent    │
 * │ Use Case     │ Public API   │ Flexible UI  │ Inter-service│
 * │ Learning     │ Easy         │ Medium       │ Medium       │
 * └──────────────┴──────────────┴──────────────┴──────────────┘
 *
 * REST Kullan: Public APIs, basit CRUD, geniş ekosistem
 * GraphQL Kullan: Mobile/Web BFF, karmaşık nested data
 * gRPC Kullan: Service-to-service, low latency, streaming
 *
 * 4. API SECURITY
 * ================
 * - API Key (basit ama sınırlı)
 * - OAuth 2.0 + JWT (en yaygın)
 * - Rate Limiting (abuse koruması)
 * - Input Validation (injection koruması)
 * - CORS (cross-origin koruması)
 * - Request/Response logging (audit)
 *
 * 5. API DOCUMENTATION
 * =====================
 * - OpenAPI/Swagger specification
 * - Springdoc-openapi (Spring Boot 3+)
 * - API-first design (spec önce, kod sonra)
 * - Postman collections
 *
 * 6. PAGINATION PATTERNS
 * =======================
 *
 * Offset-based (basit ama büyük offset'lerde yavaş):
 * GET /api/products?page=0&size=20
 * Response: { items: [...], totalPages: 10, totalElements: 200 }
 *
 * Cursor-based (performanslı, infinite scroll):
 * GET /api/products?cursor=abc123&limit=20
 * Response: { items: [...], nextCursor: "xyz789", hasMore: true }
 *
 * Keyset (ID-based):
 * GET /api/products?afterId=100&limit=20
 *
 * ============================================================================
 */
public class ApiDesignShowcase {

    // ========================================================================
    // HATEOAS (Hypermedia As The Engine Of Application State)
    // ========================================================================

    // Level 3 REST - Richardson Maturity Model
    record HateoasResponse<T>(T data, Map<String, Link> links) {
        record Link(String href, String method) {}
    }

    static HateoasResponse<Map<String, Object>> createUserResponse() {
        var user = Map.<String, Object>of(
            "id", 123,
            "name", "John Doe",
            "email", "john@example.com"
        );

        var links = Map.of(
            "self", new HateoasResponse.Link("/api/v1/users/123", "GET"),
            "update", new HateoasResponse.Link("/api/v1/users/123", "PUT"),
            "delete", new HateoasResponse.Link("/api/v1/users/123", "DELETE"),
            "orders", new HateoasResponse.Link("/api/v1/users/123/orders", "GET")
        );

        return new HateoasResponse<>(user, links);
    }

    // ========================================================================
    // API RESPONSE ENVELOPE
    // ========================================================================

    record ApiResponse<T>(boolean success, T data, ApiError error, Map<String, Object> metadata) {
        static <T> ApiResponse<T> ok(T data) {
            return new ApiResponse<>(true, data, null, null);
        }

        static <T> ApiResponse<T> ok(T data, Map<String, Object> metadata) {
            return new ApiResponse<>(true, data, null, metadata);
        }

        static <T> ApiResponse<T> error(String code, String message) {
            return new ApiResponse<>(false, null, new ApiError(code, message, null), null);
        }
    }

    record ApiError(String code, String message, java.util.List<FieldError> fieldErrors) {}
    record FieldError(String field, String message) {}

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== API Design Demo ===\n");

        // HATEOAS
        System.out.println("--- 1. HATEOAS Response ---");
        var response = createUserResponse();
        System.out.println("  Data: " + response.data());
        response.links().forEach((rel, link) ->
            System.out.println("  Link [" + rel + "]: " + link.method() + " " + link.href()));

        // API Response Envelope
        System.out.println("\n--- 2. API Response Patterns ---");
        var success = ApiResponse.ok(Map.of("id", 1, "name", "Product"),
                Map.of("page", 1, "totalPages", 5));
        System.out.println("  Success: " + success);

        var error = ApiResponse.error("VALIDATION_ERROR", "Invalid input");
        System.out.println("  Error: " + error);

        System.out.println("\n  See source code for comprehensive API design guidelines.");
    }
}

