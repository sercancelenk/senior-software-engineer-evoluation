package com.bootcamp.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/**
 * ============================================================================
 * GÜVENLİK PRATİKLERİ - Senior Developer Bootcamp
 * ============================================================================
 *
 * OWASP TOP 10 (Bilmeniz gereken güvenlik açıkları):
 * 1. Broken Access Control      → RBAC, ABAC, least privilege
 * 2. Cryptographic Failures     → Güçlü şifreleme, TLS
 * 3. Injection                  → Parameterized queries, input validation
 * 4. Insecure Design            → Threat modeling, secure by design
 * 5. Security Misconfiguration  → Hardened defaults, no defaults
 * 6. Vulnerable Components      → Dependency scanning, updates
 * 7. Auth Failures              → MFA, session management
 * 8. Data Integrity Failures    → Signed updates, CI/CD security
 * 9. Logging Failures           → Audit logging, monitoring
 * 10. SSRF                      → URL validation, allowlists
 *
 * SECURITY CONCEPTS:
 * - Authentication (Kim?) vs Authorization (Ne yapabilir?)
 * - JWT vs Session-based auth
 * - OAuth 2.0 / OpenID Connect
 * - CORS, CSRF, XSS, SQL Injection korumaları
 * - Password hashing (BCrypt, Argon2)
 * - Encryption (AES, RSA)
 * - API Security (API Keys, Rate Limiting, Input Validation)
 * ============================================================================
 */
public class SecurityPracticesShowcase {

    // ========================================================================
    // 1. PASSWORD HASHING
    // ========================================================================
    // ASLA düz metin (plaintext) şifre saklamayın!
    // BCrypt, Argon2 veya PBKDF2 kullanın.

    static class PasswordHasher {
        // PBKDF2 ile hash (Java built-in)
        public static String hashPassword(String password, byte[] salt) throws Exception {
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 310000, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        }

        public static byte[] generateSalt() {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            return salt;
        }

        public static boolean verifyPassword(String password, String hashedPassword, byte[] salt) throws Exception {
            String hash = hashPassword(password, salt);
            return hash.equals(hashedPassword);
        }
    }

    // ========================================================================
    // 2. AES ENCRYPTION
    // ========================================================================
    static class AESEncryptor {
        private static final String ALGORITHM = "AES/GCM/NoPadding";
        private static final int GCM_TAG_LENGTH = 128;
        private static final int IV_LENGTH = 12;

        public static SecretKey generateKey() throws Exception {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            return keyGen.generateKey();
        }

        public static String encrypt(String plainText, SecretKey key) throws Exception {
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // IV + encrypted data birlikte sakla
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            return Base64.getEncoder().encodeToString(combined);
        }

        public static String decrypt(String cipherText, SecretKey key) throws Exception {
            byte[] combined = Base64.getDecoder().decode(cipherText);
            byte[] iv = Arrays.copyOfRange(combined, 0, IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(combined, IV_LENGTH, combined.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        }
    }

    // ========================================================================
    // 3. INPUT VALIDATION & SANITIZATION
    // ========================================================================
    static class InputValidator {
        // SQL Injection koruması - parameterized query kullan!
        // ❌ String query = "SELECT * FROM users WHERE email = '" + email + "'";
        // ✅ String query = "SELECT * FROM users WHERE email = ?";
        //    preparedStatement.setString(1, email);

        static boolean isValidEmail(String email) {
            return email != null && email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
        }

        static boolean isValidUsername(String username) {
            return username != null && username.matches("^[a-zA-Z0-9_]{3,30}$");
        }

        // XSS koruması - HTML escape
        static String sanitizeHtml(String input) {
            if (input == null) return null;
            return input
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
        }

        // Path traversal koruması
        static boolean isValidFileName(String filename) {
            return filename != null &&
                    !filename.contains("..") &&
                    !filename.contains("/") &&
                    !filename.contains("\\") &&
                    filename.matches("^[a-zA-Z0-9._-]+$");
        }
    }

    // ========================================================================
    // 4. JWT TOKEN STRUCTURE (Educational)
    // ========================================================================
    static void jwtExplained() {
        System.out.println("""
              
              JWT TOKEN YAPISI:
              ┌─────────────────────────────────────────────────────────────┐
              │ HEADER.PAYLOAD.SIGNATURE                                    │
              ├─────────────────────────────────────────────────────────────┤
              │ Header: {"alg": "HS256", "typ": "JWT"}                    │
              │                                                            │
              │ Payload: {                                                 │
              │   "sub": "user-123",           // Subject                  │
              │   "email": "user@example.com",                             │
              │   "roles": ["USER", "ADMIN"],   // Claims                  │
              │   "iat": 1708300800,            // Issued At               │
              │   "exp": 1708304400             // Expiration              │
              │ }                                                          │
              │                                                            │
              │ Signature: HMACSHA256(                                     │
              │   base64UrlEncode(header) + "." +                          │
              │   base64UrlEncode(payload),                                │
              │   secret                                                   │
              │ )                                                          │
              └─────────────────────────────────────────────────────────────┘
              
              JWT BEST PRACTICES:
              1. Access Token: Kısa ömürlü (15-30 dk)
              2. Refresh Token: Uzun ömürlü (7-30 gün), secure storage
              3. Secret key: Güçlü, environment variable'da
              4. Sensitive data payload'a KOYMA (çünkü decode edilebilir!)
              5. HTTPS üzerinden gönder
              6. HttpOnly cookie veya Authorization header
              7. Token rotation & revocation mekanizması
              """);
    }

    // ========================================================================
    // 5. SECURITY CHECKLIST
    // ========================================================================
    static void securityChecklist() {
        System.out.println("""
              SENIOR DEVELOPER SECURITY CHECKLIST:
              
              ✅ Authentication & Authorization
                 - JWT / OAuth2 / OpenID Connect
                 - Role-based (RBAC) + Attribute-based (ABAC)
                 - Method-level security (@PreAuthorize)
                 - Password policy enforcement
              
              ✅ Data Protection
                 - Encryption at rest (AES-256)
                 - Encryption in transit (TLS 1.3)
                 - PII masking in logs
                 - Database encryption
              
              ✅ API Security
                 - Rate limiting
                 - Input validation (whitelist approach)
                 - Output encoding
                 - CORS configuration
                 - CSRF protection (state-changing requests)
              
              ✅ Infrastructure
                 - Secrets management (Vault, AWS Secrets Manager)
                 - Container security (non-root, minimal images)
                 - Network policies (zero trust)
                 - Dependency vulnerability scanning (Dependabot, Snyk)
              
              ✅ Monitoring & Response
                 - Security audit logging
                 - Intrusion detection
                 - Incident response plan
                 - Regular security reviews & pen testing
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) throws Exception {
        System.out.println("=== Security Practices Demo ===\n");

        // Password Hashing
        System.out.println("--- 1. Password Hashing ---");
        byte[] salt = PasswordHasher.generateSalt();
        String hashed = PasswordHasher.hashPassword("MySecurePassword123!", salt);
        System.out.println("  Hashed: " + hashed);
        System.out.println("  Verify correct: " + PasswordHasher.verifyPassword("MySecurePassword123!", hashed, salt));
        System.out.println("  Verify wrong: " + PasswordHasher.verifyPassword("WrongPassword", hashed, salt));

        // AES Encryption
        System.out.println("\n--- 2. AES Encryption ---");
        SecretKey key = AESEncryptor.generateKey();
        String sensitive = "Credit Card: 4111-1111-1111-1111";
        String encrypted = AESEncryptor.encrypt(sensitive, key);
        String decrypted = AESEncryptor.decrypt(encrypted, key);
        System.out.println("  Original: " + sensitive);
        System.out.println("  Encrypted: " + encrypted.substring(0, 40) + "...");
        System.out.println("  Decrypted: " + decrypted);

        // Input Validation
        System.out.println("\n--- 3. Input Validation ---");
        System.out.println("  Valid email 'user@test.com': " + InputValidator.isValidEmail("user@test.com"));
        System.out.println("  Invalid email 'not-email': " + InputValidator.isValidEmail("not-email"));
        System.out.println("  XSS sanitize '<script>alert(1)</script>': " +
                InputValidator.sanitizeHtml("<script>alert(1)</script>"));
        System.out.println("  Valid filename 'report.pdf': " + InputValidator.isValidFileName("report.pdf"));
        System.out.println("  Path traversal '../../etc/passwd': " + InputValidator.isValidFileName("../../etc/passwd"));

        jwtExplained();
        securityChecklist();
    }
}

