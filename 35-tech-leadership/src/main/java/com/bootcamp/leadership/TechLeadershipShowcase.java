package com.bootcamp.leadership;

/**
 * ============================================================================
 * TECH LEADERSHIP & DECISION MAKING - Senior Developer Bootcamp
 * ============================================================================
 *
 * Senior engineer sadece kod yazmaz — teknik karar verir, yönlendirir,
 * mentorluk yapar ve sistemi bütünsel olarak düşünür.
 *
 * İÇİNDEKİLER:
 * 1. Architecture Decision Records (ADR)
 * 2. RFC (Request for Comments) Writing
 * 3. Technical Debt Management
 * 4. Code Review Best Practices
 * 5. Mentoring & Knowledge Sharing
 * 6. Incident Management & Postmortem
 * 7. Stakeholder Communication
 * 8. Career Growth Framework
 * ============================================================================
 */
public class TechLeadershipShowcase {

    // ========================================================================
    // 1. ARCHITECTURE DECISION RECORDS (ADR)
    // ========================================================================
    static void architectureDecisionRecords() {
        System.out.println("=== 1. Architecture Decision Records ===\n");

        System.out.println("""
              ADR NEDİR?
              → Önemli mimari kararları dokümante etme yöntemi
              → "Neden bu kararı aldık?" sorusuna gelecekte cevap
              → Git'te versiyonlanır → tarihçe korunur
              
              ADR TEMPLATE:
              ┌─────────────────────────────────────────────────────┐
              │ # ADR-001: Event Sourcing for Order Service        │
              │                                                     │
              │ **Date:** 2024-03-15                                │
              │ **Status:** Accepted | Deprecated | Superseded      │
              │ **Deciders:** Ali, Ayşe, Mehmet                     │
              │                                                     │
              │ ## Context                                          │
              │ Order service'te audit trail gereksinimi var.        │
              │ Mevcut CRUD yaklaşımı geçmiş durumları kaybediyor.  │
              │ Regülasyon gereği tüm değişiklikler izlenebilmeli.  │
              │                                                     │
              │ ## Decision                                         │
              │ Event Sourcing pattern'ini kullanacağız.             │
              │ EventStoreDB ile event store oluşturacağız.          │
              │ CQRS ile read model ayrılacak.                      │
              │                                                     │
              │ ## Alternatives Considered                          │
              │ 1. Audit table → Yetersiz, sadece son durum         │
              │ 2. CDC (Debezium) → Dış bağımlılık, karmaşıklık    │
              │ 3. Event Sourcing → Tam tarihçe, replay ✅          │
              │                                                     │
              │ ## Consequences                                     │
              │ ✅ Tam audit trail                                   │
              │ ✅ Time travel debugging                             │
              │ ✅ Event replay ile read model rebuild               │
              │ ❌ Ekip öğrenme eğrisi (2-3 sprint)                 │
              │ ❌ Event schema versioning karmaşıklığı              │
              │ ❌ Eventual consistency (UI'da dikkat)               │
              │                                                     │
              │ ## Follow-up Actions                                │
              │ - [ ] Event schema registry kurulumu                │
              │ - [ ] Ekip eğitimi planlanması                      │
              │ - [ ] Monitoring alertleri tanımlanması              │
              └─────────────────────────────────────────────────────┘
              
              ADR DOSYA YAPISI:
              docs/adr/
              ├── 0001-use-event-sourcing.md
              ├── 0002-choose-postgresql-over-mongodb.md
              ├── 0003-adopt-hexagonal-architecture.md
              └── 0004-implement-saga-pattern.md
              
              ARAÇ: adr-tools (CLI)
              adr new "Use Event Sourcing for Order Service"
              adr list
              adr link 4 "Supersedes" 2
              """);
    }

    // ========================================================================
    // 2. RFC (Request for Comments) WRITING
    // ========================================================================
    static void rfcWriting() {
        System.out.println("=== 2. RFC Writing ===\n");

        System.out.println("""
              RFC NEDİR?
              → Büyük teknik değişiklikler için yazılı öneri
              → Ekipten feedback alma mekanizması
              → Async communication ve karar verme
              
              RFC vs ADR:
              ┌──────────┬─────────────────────┬─────────────────────┐
              │          │ RFC                 │ ADR                 │
              ├──────────┼─────────────────────┼─────────────────────┤
              │ Zamanlama│ Karar ÖNCESI        │ Karar SONRASI       │
              │ Amaç     │ Feedback almak      │ Kararı kaydetmek    │
              │ Boyut    │ Detaylı (2-10 sayfa)│ Kısa (1 sayfa)      │
              │ Süreç    │ Review + approval   │ Dokümantasyon       │
              └──────────┴─────────────────────┴─────────────────────┘
              
              RFC TEMPLATE:
              ┌─────────────────────────────────────────────────────┐
              │ # RFC: Migration from Monolith to Microservices    │
              │                                                     │
              │ **Author:** Ali Veli                                │
              │ **Status:** Draft → Review → Accepted/Rejected      │
              │ **Review Deadline:** 2024-04-01                     │
              │                                                     │
              │ ## Summary (1-2 paragraf)                           │
              │ Neden yapıyoruz, ne öneriyoruz?                    │
              │                                                     │
              │ ## Motivation                                       │
              │ Hangi problem çözülecek?                            │
              │ Mevcut durum neden yetersiz?                        │
              │                                                     │
              │ ## Detailed Design                                  │
              │ Teknik detaylar, diagrams, API specs                │
              │ Migration planı, timeline                           │
              │                                                     │
              │ ## Alternatives Considered                          │
              │ Neden diğer seçenekler reddedildi?                 │
              │                                                     │
              │ ## Risks & Mitigations                              │
              │ Olası riskler ve azaltma stratejileri               │
              │                                                     │
              │ ## Rollout Plan                                     │
              │ Phase 1, 2, 3... Rollback planı                    │
              │                                                     │
              │ ## Open Questions                                   │
              │ Henüz cevaplanmamış sorular                        │
              │                                                     │
              │ ## References                                       │
              │ İlgili ADR'lar, makaleler, benchmarklar             │
              └─────────────────────────────────────────────────────┘
              """);
    }

    // ========================================================================
    // 3. TECHNICAL DEBT MANAGEMENT
    // ========================================================================
    static void technicalDebtManagement() {
        System.out.println("=== 3. Technical Debt Management ===\n");

        System.out.println("""
              TECHNICAL DEBT TÜRLERİ:
              ┌──────────────────┬──────────────────┬───────────────────────┐
              │                  │ Kasıtlı          │ Kasıtsız              │
              ├──────────────────┼──────────────────┼───────────────────────┤
              │ İhtiyatlı        │ "Biliyoruz ama   │ "Daha iyi yolunu     │
              │ (Prudent)        │  hız için şimdilik│  sonra öğrendik"     │
              │                  │  böyle yapalım"  │                       │
              ├──────────────────┼──────────────────┼───────────────────────┤
              │ Dikkatsiz        │ "Design'a zamanı-│ "Layered architecture │
              │ (Reckless)       │  mız yok"        │  nedir ki?"           │
              └──────────────────┴──────────────────┴───────────────────────┘
              
              TECH DEBT YÖNETME STRATEJİLERİ:
              
              1. GÖRÜNÜR KIL:
              → Tech debt backlog oluştur
              → Her sprint'te %15-20 tech debt ayır
              → Impact × Effort matrisinde önceliklendir
              
              2. ÖNCELİKLENDİR:
              ┌───────────────────────────────────────────────┐
              │        Impact (Yüksek)                        │
              │           │                                   │
              │   ┌───────┼──────────┐                        │
              │   │ QUICK │ PLAN &   │                        │
              │   │ WINS  │ EXECUTE  │                        │
              │   │ ★★★   │ ★★★★★   │                        │
              │   ├───────┼──────────┤                        │
              │   │IGNORE │ BACKLOG  │                        │
              │   │ ★     │ ★★      │                        │
              │   └───────┼──────────┘                        │
              │           │         Effort (Yüksek)           │
              └───────────────────────────────────────────────┘
              
              3. SÜRDÜRÜLEBILIR YARATMA:
              → Boy Scout Rule: "Kodu bulduğundan daha temiz bırak"
              → Refactoring on the fly (ticket'a gerek yok)
              → Büyük refactoring → RFC + plan
              → Metrics: Code coverage, complexity, duplication
              """);
    }

    // ========================================================================
    // 4. CODE REVIEW BEST PRACTICES
    // ========================================================================
    static void codeReviewPractices() {
        System.out.println("=== 4. Code Review Best Practices ===\n");

        System.out.println("""
              REVIEWER OLARAK:
              ┌─────────────────────────────────────────────────────┐
              │ ✅ YAPIN                                            │
              │ • Yapıcı ol, kişiye değil koda odaklan              │
              │ • "Bu neden böyle?" yerine "Bunu X şekilde yapma-  │
              │   yı düşündün mü?" de                               │
              │ • Alternatif öner, sadece problem belirtme          │
              │ • Küçük PR'ları tercih et (<400 satır)              │
              │ • 24 saat içinde review'la (flow'u bozma)          │
              │ • Önemli vs nitpick'i belirt (nit: prefix)         │
              │ • İyi kodu da ov (👍 "Güzel çözüm!")               │
              │                                                     │
              │ ❌ YAPMAYIN                                         │
              │ • Bikeshedding (önemsiz detaylara takılma)          │
              │ • Style tartışması (formatter/linter bunu yapsın)   │
              │ • Gate-keeping (başka yol var ama bu da iyi)        │
              │ • Approval vermeden "LGTM" yazma                   │
              └─────────────────────────────────────────────────────┘
              
              AUTHOR OLARAK:
              ✅ PR açıklaması yaz (ne, neden, nasıl)
              ✅ Self-review yap (PR açmadan önce)
              ✅ Test sonuçlarını ekle
              ✅ Breaking change'leri belirt
              ✅ PR küçük tut (tek concern)
              
              CODE REVIEW CHECKLIST:
              ┌───┬────────────────────────────────────────────────┐
              │ □ │ İş mantığı doğru mu?                           │
              │ □ │ Edge case'ler düşünülmüş mü?                  │
              │ □ │ Error handling yeterli mi?                      │
              │ □ │ Testler var mı ve yeterli mi?                  │
              │ □ │ Performance riski var mı? (N+1, büyük veri)    │
              │ □ │ Security riski var mı? (injection, auth)       │
              │ □ │ Naming açık ve anlamlı mı?                     │
              │ □ │ Gereksiz karmaşıklık var mı?                   │
              │ □ │ API backward compatible mi?                     │
              │ □ │ Logging/monitoring yeterli mi?                 │
              └───┴────────────────────────────────────────────────┘
              
              PR BOYUTU HEDEFI:
              ┌───────────────┬────────────┬──────────────────────┐
              │ Satır         │ Review Time│ Kalite               │
              ├───────────────┼────────────┼──────────────────────┤
              │ <200          │ 15-30 min  │ ★★★★★ Mükemmel      │
              │ 200-400       │ 30-60 min  │ ★★★★ İyi            │
              │ 400-800       │ 1-2 saat   │ ★★★ Orta            │
              │ >800          │ Yarım gün+ │ ★ Kötü (bölünmeli!) │
              └───────────────┴────────────┴──────────────────────┘
              """);
    }

    // ========================================================================
    // 5. INCIDENT MANAGEMENT & POSTMORTEM
    // ========================================================================
    static void incidentManagement() {
        System.out.println("=== 5. Incident Management & Postmortem ===\n");

        System.out.println("""
              INCIDENT SEVERITY LEVELS:
              ┌────────┬──────────────────────────────────────────────┐
              │ SEV-1  │ Sistem çökmüş, tüm kullanıcılar etkileniyor│
              │        │ → Tüm ekip, CEO bilgilendirilir             │
              │        │ → SLA: 15 dk response, 1 saat resolution    │
              ├────────┼──────────────────────────────────────────────┤
              │ SEV-2  │ Major özellik çalışmıyor, çok kullanıcı     │
              │        │ → On-call + ekip lead                       │
              │        │ → SLA: 30 dk response, 4 saat resolution    │
              ├────────┼──────────────────────────────────────────────┤
              │ SEV-3  │ Minor özellik bozuk, az kullanıcı           │
              │        │ → Normal iş saatlerinde çözüm               │
              │        │ → SLA: 4 saat response, 1 iş günü           │
              ├────────┼──────────────────────────────────────────────┤
              │ SEV-4  │ Kozmetik, workaround var                    │
              │        │ → Backlog'a al                               │
              └────────┴──────────────────────────────────────────────┘
              
              INCIDENT RESPONSE SÜRECİ:
              1. DETECT    → Monitoring alert veya kullanıcı raporu
              2. TRIAGE    → Severity belirle, doğru ekibi çağır
              3. MITIGATE  → Hızlıca etkiyi azalt (rollback, scale, toggle)
              4. RESOLVE   → Root cause fix
              5. POSTMORTEM→ Öğrenimleri dokümante et
              
              BLAMELESS POSTMORTEM TEMPLATE:
              ┌─────────────────────────────────────────────────────┐
              │ # Incident Postmortem: Payment Processing Outage   │
              │                                                     │
              │ **Date:** 2024-03-15 14:30 - 15:45 UTC             │
              │ **Severity:** SEV-1                                 │
              │ **Duration:** 75 minutes                            │
              │ **Impact:** %100 payment failures (50K affected)    │
              │ **Authors:** Ali, Ayşe                              │
              │                                                     │
              │ ## Summary                                          │
              │ DB connection pool tükenmesi nedeniyle ödeme         │
              │ servisi yanıt veremedi.                              │
              │                                                     │
              │ ## Timeline                                         │
              │ 14:30 - Alert: p99 latency > 5s                    │
              │ 14:35 - On-call engineer acknowledge                │
              │ 14:45 - Root cause: DB pool exhaustion              │
              │ 15:00 - Mitigation: Pool size artırıldı             │
              │ 15:30 - Fix: Slow query optimize edildi             │
              │ 15:45 - All clear                                   │
              │                                                     │
              │ ## Root Cause                                       │
              │ Yeni deploy'da unindexed query eklendi.              │
              │ Query 30s+ sürünce tüm pool bağlantıları doldu.     │
              │                                                     │
              │ ## Action Items                                     │
              │ - [ ] Slow query alert ekle (>1s)                   │
              │ - [ ] PR'da EXPLAIN ANALYZE zorunlu kıl             │
              │ - [ ] Pool monitoring dashboard                     │
              │ - [ ] Canary deployment aktive et                   │
              │                                                     │
              │ ## Lessons Learned                                  │
              │ • DB index review PR checklist'e eklenmeli          │
              │ • Connection pool alerting eksikti                  │
              │ • Rollback prosedürü 5 dk'dan fazla sürdü           │
              └─────────────────────────────────────────────────────┘
              
              ⚠️ BLAMELESS: Kişileri suçlama, sistemi iyileştir!
              """);
    }

    // ========================================================================
    // 6. CAREER GROWTH FRAMEWORK
    // ========================================================================
    static void careerGrowth() {
        System.out.println("=== 6. Senior Engineer Career Growth ===\n");

        System.out.println("""
              ENGINEERING LADDER:
              ┌──────────────────┬──────────────────────────────────────┐
              │ Level            │ Beklentiler                          │
              ├──────────────────┼──────────────────────────────────────┤
              │ Junior (L1-L2)   │ • Rehberlik ile görev tamamlar      │
              │                  │ • Temel teknolojileri öğrenir         │
              │                  │ • Kod yazma becerisi geliştirir       │
              ├──────────────────┼──────────────────────────────────────┤
              │ Mid (L3-L4)      │ • Bağımsız çalışır                  │
              │                  │ • Feature'ları baştan sona çıkarır  │
              │                  │ • Code review yapabilir              │
              │                  │ • Ekip içi iletişim                  │
              ├──────────────────┼──────────────────────────────────────┤
              │ Senior (L5)      │ • Teknik karar verir                │
              │                  │ • Ekip genelinde etki                │
              │                  │ • Mentorluk yapar                    │
              │                  │ • System design yapar                │
              │                  │ • Trade-off analizi                  │
              ├──────────────────┼──────────────────────────────────────┤
              │ Staff (L6)       │ • Organizasyon genelinde etki       │
              │                  │ • Teknik yön belirler               │
              │                  │ • Cross-team problemler çözer        │
              │                  │ • Technical vision                   │
              ├──────────────────┼──────────────────────────────────────┤
              │ Principal (L7)   │ • Şirket genelinde etki             │
              │                  │ • Stratejik teknik kararlar          │
              │                  │ • Industry-level expertise           │
              └──────────────────┴──────────────────────────────────────┘
              
              SENIOR ENGINEER'IN 4 AYAĞI:
              
              1. 🔧 TECHNICAL EXCELLENCE
                 → Deep expertise + breadth
                 → System design capability
                 → Performance, security, reliability
              
              2. 📋 PROJECT LEADERSHIP
                 → Büyük projeleri yönetme
                 → Risk assessment
                 → Stakeholder management
              
              3. 👥 PEOPLE & MENTORING
                 → Junior'ları yetiştirme
                 → Knowledge sharing
                 → Constructive feedback
              
              4. 📊 BUSINESS IMPACT
                 → Teknik kararların iş etkisini anlama
                 → ROI düşünerek önceliklendirme
                 → Build vs buy kararları
              
              IMPACT ARTIRMA STRATEJİLERİ:
              ✅ RFC/ADR yazarak düşüncelerini dokümante et
              ✅ Tech talks vererek bilgi paylaş
              ✅ Open-source'a katkıda bulun
              ✅ Blog yaz, conference'larda konuş
              ✅ Postmortem'lerde öncülük et
              ✅ Cross-team problemlere gönüllü ol
              ✅ "Multiplier" ol — başkalarını daha verimli yap
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   TECH LEADERSHIP & DECISION MAKING                ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        architectureDecisionRecords();
        rfcWriting();
        technicalDebtManagement();
        codeReviewPractices();
        incidentManagement();
        careerGrowth();
    }
}

