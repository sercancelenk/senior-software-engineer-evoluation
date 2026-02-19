package com.bootcamp.network;

import java.util.*;

/**
 * ============================================================================
 * NETWORK & PROTOCOL DEEP DIVE - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. OSI Model & TCP/IP Stack
 * 2. TCP Deep Dive (3-Way Handshake, Flow Control, Congestion)
 * 3. HTTP/1.1 vs HTTP/2 vs HTTP/3
 * 4. TLS/SSL Handshake
 * 5. DNS Resolution
 * 6. WebSocket vs SSE vs Long Polling
 * 7. gRPC & Protocol Buffers
 * 8. Connection Pooling & Keep-Alive
 * 9. CDN & Edge Computing
 * 10. Network Debugging Tools
 * ============================================================================
 */
public class NetworkProtocolsShowcase {

    // ========================================================================
    // 1. OSI MODEL & TCP/IP
    // ========================================================================
    static void osiModel() {
        System.out.println("=== 1. OSI Model & TCP/IP ===\n");

        System.out.println("""
              OSI MODEL vs TCP/IP:
              ┌─────────┬──────────────────┬────────────────┬──────────────────┐
              │ OSI #   │ OSI Layer        │ TCP/IP Layer   │ Protokoller      │
              ├─────────┼──────────────────┼────────────────┼──────────────────┤
              │ 7       │ Application      │                │ HTTP, gRPC, DNS  │
              │ 6       │ Presentation     │ Application    │ TLS, JSON, XML   │
              │ 5       │ Session          │                │ WebSocket        │
              ├─────────┼──────────────────┼────────────────┼──────────────────┤
              │ 4       │ Transport        │ Transport      │ TCP, UDP, QUIC   │
              ├─────────┼──────────────────┼────────────────┼──────────────────┤
              │ 3       │ Network          │ Internet       │ IP, ICMP         │
              ├─────────┼──────────────────┼────────────────┼──────────────────┤
              │ 2       │ Data Link        │ Network Access │ Ethernet, WiFi   │
              │ 1       │ Physical         │                │ Fiber, Copper    │
              └─────────┴──────────────────┴────────────────┴──────────────────┘
              
              BİR HTTP REQUEST'İN YOLCULUĞU:
              1. DNS resolve  → example.com → 93.184.216.34
              2. TCP connect  → 3-way handshake (SYN, SYN-ACK, ACK)
              3. TLS handshake→ Certificate verify, key exchange
              4. HTTP request → GET /api/users HTTP/2
              5. Response     → 200 OK + body
              6. Connection   → Keep-alive veya close
              """);
    }

    // ========================================================================
    // 2. TCP DEEP DIVE
    // ========================================================================
    static void tcpDeepDive() {
        System.out.println("=== 2. TCP Deep Dive ===\n");

        System.out.println("""
              3-WAY HANDSHAKE:
              Client              Server
              │                     │
              │ ── SYN (seq=x) ──→  │  1. Client bağlantı ister
              │                     │
              │ ←─ SYN-ACK ──────  │  2. Server kabul eder
              │    (seq=y, ack=x+1) │
              │                     │
              │ ── ACK (ack=y+1) →  │  3. Bağlantı kuruldu
              │                     │
              
              CONNECTION TERMINATION (4-Way):
              Client              Server
              │ ── FIN ──────────→ │  1. Kapatmak istiyorum
              │ ←─ ACK ──────────  │  2. Tamam, aldım
              │ ←─ FIN ──────────  │  3. Ben de kapatıyorum
              │ ── ACK ──────────→ │  4. Tamam, kapandı
              
              TCP FLOW CONTROL:
              → Sliding Window: Receiver buffer'a göre gönderme hızı
              → Window Size: Receiver'ın alabileceği veri miktarı
              → Window Scale: Büyük window'lar için (RFC 7323)
              
              TCP CONGESTION CONTROL:
              ┌──────────────┬──────────────────────────────────────────┐
              │ Slow Start   │ cwnd exponential artış (1, 2, 4, 8...)  │
              │ Cong. Avoid. │ cwnd linear artış (threshold sonrası)   │
              │ Fast Retrans.│ 3 duplicate ACK → hemen retransmit      │
              │ Fast Recovery │ cwnd yarıya düşür, linear devam        │
              └──────────────┴──────────────────────────────────────────┘
              
              TCP TUNING (Linux):
              net.core.somaxconn = 65535       → Max backlog queue
              net.ipv4.tcp_max_syn_backlog     → SYN queue size
              net.ipv4.tcp_keepalive_time      → Keep-alive timer
              net.ipv4.tcp_tw_reuse = 1        → TIME_WAIT reuse
              """);
    }

    // ========================================================================
    // 3. HTTP/1.1 vs HTTP/2 vs HTTP/3
    // ========================================================================
    static void httpComparison() {
        System.out.println("=== 3. HTTP Version Comparison ===\n");

        System.out.println("""
              HTTP/1.1 vs HTTP/2 vs HTTP/3:
              ┌────────────┬─────────────┬─────────────┬─────────────────┐
              │            │ HTTP/1.1    │ HTTP/2      │ HTTP/3          │
              ├────────────┼─────────────┼─────────────┼─────────────────┤
              │ Transport  │ TCP         │ TCP         │ QUIC (UDP)      │
              │ Multiplexing│ ❌ (1 req/ │ ✅ (streams)│ ✅ (streams)    │
              │            │   conn)     │             │                 │
              │ Header Comp│ ❌          │ HPACK       │ QPACK           │
              │ Server Push│ ❌          │ ✅          │ ✅              │
              │ HOL Blocking│ ✅ (TCP)   │ ⚠️ (TCP)    │ ❌ (per-stream) │
              │ TLS        │ Optional    │ Zorunlu*    │ Built-in (1-RTT)│
              │ Connection │ 6 per host  │ 1 per host  │ 1 per host      │
              └────────────┴─────────────┴─────────────┴─────────────────┘
              
              HTTP/2 MULTIPLEXING:
              ┌──────────────────────────────────────────┐
              │ Single TCP Connection                     │
              │ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐     │
              │ │Str 1 │ │Str 3 │ │Str 5 │ │Str 7 │     │
              │ │ GET  │ │ GET  │ │ POST │ │ GET  │     │
              │ │/api  │ │/img  │ │/data │ │/css  │     │
              │ └──────┘ └──────┘ └──────┘ └──────┘     │
              │ Paralel request/response aynı connection │
              └──────────────────────────────────────────┘
              
              HTTP/3 (QUIC):
              ┌──────────────────────────────────────────┐
              │ Advantages:                               │
              │ • 0-RTT connection (daha hızlı bağlantı) │
              │ • Stream-level flow control               │
              │ • No head-of-line blocking                │
              │ • Connection migration (IP değişse bile)  │
              │ • Built-in encryption                     │
              └──────────────────────────────────────────┘
              """);
    }

    // ========================================================================
    // 4. TLS/SSL HANDSHAKE
    // ========================================================================
    static void tlsHandshake() {
        System.out.println("=== 4. TLS 1.3 Handshake ===\n");

        System.out.println("""
              TLS 1.3 HANDSHAKE (1-RTT):
              
              Client                              Server
              │                                     │
              │ ── ClientHello ──────────────────→  │
              │    + supported ciphers               │
              │    + key share (ECDHE)               │
              │                                     │
              │ ←─ ServerHello ──────────────────   │
              │    + chosen cipher                   │
              │    + key share                       │
              │    + {Certificate}                   │
              │    + {CertificateVerify}             │
              │    + {Finished}                      │
              │                                     │
              │ ── {Finished} ───────────────────→  │
              │                                     │
              │ ═══ Encrypted Communication ═══     │
              
              TLS 1.2 vs TLS 1.3:
              ┌──────────────┬──────────┬──────────┐
              │              │ TLS 1.2  │ TLS 1.3  │
              ├──────────────┼──────────┼──────────┤
              │ Handshake    │ 2-RTT    │ 1-RTT    │
              │ Resumption   │ 1-RTT    │ 0-RTT    │
              │ Key Exchange │ RSA, DHE │ ECDHE    │
              │ Ciphers      │ Many     │ 5 only   │
              │ Security     │ Good     │ Better   │
              └──────────────┴──────────┴──────────┘
              
              CERTIFICATE CHAIN:
              Root CA → Intermediate CA → Server Certificate
              → Trust store: JVM cacerts (keytool -list)
              → mTLS: Client de certificate sunar (zero-trust)
              """);
    }

    // ========================================================================
    // 5. WEBSOCKET vs SSE vs LONG POLLING
    // ========================================================================
    static void realtimeProtocols() {
        System.out.println("=== 5. Real-Time Communication ===\n");

        System.out.println("""
              ┌──────────────────┬──────────────┬──────────────┬────────────────┐
              │                  │ WebSocket    │ SSE          │ Long Polling   │
              ├──────────────────┼──────────────┼──────────────┼────────────────┤
              │ Direction        │ Bidirectional│ Server→Client│ Client→Server  │
              │ Protocol         │ ws://        │ HTTP         │ HTTP           │
              │ Connection       │ Persistent   │ Persistent   │ Repeated       │
              │ Binary support   │ ✅           │ ❌ (text)    │ ✅             │
              │ Auto-reconnect   │ Manual       │ ✅ Built-in  │ Manual         │
              │ Scalability      │ Harder       │ Easy         │ Easy           │
              │ Proxy-friendly   │ ⚠️           │ ✅           │ ✅             │
              │ Use case         │ Chat, gaming │ Notifications│ Simple updates │
              │                  │ collab. edit │ live feed    │ polling alt.   │
              └──────────────────┴──────────────┴──────────────┴────────────────┘
              
              WEBSOCKET LIFECYCLE:
              Client                     Server
              │ GET /chat HTTP/1.1        │
              │ Upgrade: websocket        │
              │ Connection: Upgrade       │
              │                           │
              │ ← 101 Switching Protocols │
              │                           │
              │ ←→ Full-duplex frames ←→  │
              │                           │
              │ ← Close frame            │
              
              SSE (Server-Sent Events):
              // Server
              @GetMapping(path = "/stream", produces = TEXT_EVENT_STREAM_VALUE)
              public Flux<ServerSentEvent<String>> stream() {
                  return Flux.interval(Duration.ofSeconds(1))
                      .map(i -> ServerSentEvent.builder("data-" + i).build());
              }
              
              // Client (JavaScript)
              const source = new EventSource('/stream');
              source.onmessage = (e) => console.log(e.data);
              """);
    }

    // ========================================================================
    // 6. gRPC & PROTOCOL BUFFERS
    // ========================================================================
    static void grpcAndProtobuf() {
        System.out.println("=== 6. gRPC & Protocol Buffers ===\n");

        System.out.println("""
              gRPC vs REST:
              ┌──────────────────┬───────────────────┬───────────────────┐
              │                  │ REST              │ gRPC              │
              ├──────────────────┼───────────────────┼───────────────────┤
              │ Protocol         │ HTTP/1.1 or 2     │ HTTP/2            │
              │ Data format      │ JSON (text)       │ Protobuf (binary) │
              │ Serialization    │ Slow              │ 10x faster        │
              │ Payload size     │ Large             │ ~30% smaller      │
              │ Code generation  │ Manual / OpenAPI  │ Built-in          │
              │ Streaming        │ Limited           │ ✅ 4 types        │
              │ Browser support  │ ✅ Native         │ ⚠️ grpc-web       │
              │ Human readable   │ ✅                │ ❌                │
              │ Use case         │ Public APIs       │ Internal services │
              └──────────────────┴───────────────────┴───────────────────┘
              
              gRPC COMMUNICATION PATTERNS:
              1. Unary RPC       → req → res (normal call)
              2. Server Streaming→ req → stream of res
              3. Client Streaming→ stream of req → res
              4. Bi-directional  → stream ←→ stream
              
              PROTOBUF EXAMPLE:
              syntax = "proto3";
              
              service OrderService {
                  rpc CreateOrder(CreateOrderRequest) returns (Order);
                  rpc ListOrders(ListRequest) returns (stream Order);
              }
              
              message Order {
                  string id = 1;
                  string customer_id = 2;
                  double total = 3;
                  OrderStatus status = 4;
              }
              
              NE ZAMAN gRPC?
              ✅ Microservice-to-microservice communication
              ✅ Low latency, high throughput
              ✅ Streaming data
              ✅ Polyglot environment (code gen for many languages)
              ❌ Public-facing API (browser uyumsuz)
              ❌ Simple CRUD operations
              """);
    }

    // ========================================================================
    // 7. NETWORK DEBUGGING
    // ========================================================================
    static void networkDebugging() {
        System.out.println("=== 7. Network Debugging Tools ===\n");

        System.out.println("""
              NETWORK DEBUG ARAÇLARI:
              ┌──────────────────┬──────────────────────────────────────────┐
              │ Araç             │ Kullanım                                │
              ├──────────────────┼──────────────────────────────────────────┤
              │ curl -v          │ HTTP request detayları, headers          │
              │ wget             │ Dosya indirme, basit test               │
              │ nslookup/dig     │ DNS resolution debug                    │
              │ traceroute       │ Paket yolunu izleme                     │
              │ ping             │ Connectivity ve latency test            │
              │ netstat/ss       │ Aktif bağlantılar, port'lar            │
              │ tcpdump          │ Paket yakalama (low-level)              │
              │ wireshark        │ GUI paket analizi                       │
              │ openssl s_client │ TLS/SSL test                            │
              │ mtr              │ traceroute + ping (sürekli)             │
              │ ab / wrk / k6    │ Load testing                            │
              └──────────────────┴──────────────────────────────────────────┘
              
              ÖNEMLİ KOMUTLAR:
              
              # DNS debug
              dig example.com +trace
              nslookup -type=CNAME api.example.com
              
              # TLS certificate kontrolü
              openssl s_client -connect example.com:443 -servername example.com
              
              # TCP bağlantıları
              ss -tunapl | grep :8080
              netstat -an | grep ESTABLISHED | wc -l
              
              # HTTP debug
              curl -v -X POST https://api.example.com/orders \\
                   -H "Content-Type: application/json" \\
                   -d '{"item": "test"}'
              
              # Packet capture
              tcpdump -i eth0 port 443 -w capture.pcap
              
              LATENCY BREAKDOWN:
              Total latency = DNS + TCP + TLS + Server + Transfer
              → Chrome DevTools: Timing tab ile her adımı gör
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   NETWORK & PROTOCOL DEEP DIVE                     ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        osiModel();
        tcpDeepDive();
        httpComparison();
        tlsHandshake();
        realtimeProtocols();
        grpcAndProtobuf();
        networkDebugging();
    }
}

