package com.bootcamp.statistics;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================================================
 * STATISTICS BASICS FOR SOFTWARE ENGINEERS - Senior Developer Bootcamp
 * ============================================================================
 *
 * Neden istatistik bilmek gerekiyor?
 * - SLA/SLO: p50, p95, p99 latency hedefleri
 * - A/B Testing: Feature flag sonuçlarını değerlendirme
 * - Monitoring: Anomaly detection, alerting thresholds
 * - Capacity Planning: Trafik tahminleme
 * - ML/AI: Model metriklerini anlama
 * - Data-Driven Decisions: Veriye dayalı kararlar
 *
 * ============================================================================
 */
public class StatisticsBasicsShowcase {

    // ========================================================================
    // 1. DESCRIPTIVE STATISTICS (Tanımlayıcı İstatistikler)
    // ========================================================================

    /**
     * Mean (Ortalama): Tüm değerlerin toplamı / değer sayısı
     * Kullanım: Ortalama response time, ortalama CPU kullanımı
     */
    static double mean(double[] data) {
        return Arrays.stream(data).average().orElse(0.0);
    }

    /**
     * Median (Ortanca): Sıralı dizinin ortasındaki değer
     * Kullanım: Outlier'lardan etkilenmez, p50 = median
     */
    static double median(double[] data) {
        double[] sorted = data.clone();
        Arrays.sort(sorted);
        int n = sorted.length;
        if (n % 2 == 0) {
            return (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
        }
        return sorted[n / 2];
    }

    /**
     * Mode (Mod): En sık tekrarlanan değer
     * Kullanım: En yaygın HTTP status code, en sık error type
     */
    static double mode(double[] data) {
        Map<Double, Long> freq = Arrays.stream(data).boxed()
                .collect(Collectors.groupingBy(d -> d, Collectors.counting()));
        return freq.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(0.0);
    }

    /**
     * Variance (Varyans): Verilerin ortalamadan ne kadar saptığı
     * Standard Deviation (Std Dev): Varyansın karekökü
     * Kullanım: Latency tutarlılığı, performans kararlılığı
     */
    static double variance(double[] data) {
        double avg = mean(data);
        return Arrays.stream(data)
                .map(d -> Math.pow(d - avg, 2))
                .average().orElse(0.0);
    }

    static double standardDeviation(double[] data) {
        return Math.sqrt(variance(data));
    }

    // ========================================================================
    // 2. PERCENTILES (Yüzdelikler) - SLA/SLO İçin Kritik
    // ========================================================================

    /**
     * Percentile hesaplama
     *
     * p50 = median → Tipik kullanıcı deneyimi
     * p90 → %90'ın altında kalan değer
     * p95 → %95'in altında kalan değer (SLO'lar için yaygın)
     * p99 → %99'un altında kalan değer (tail latency)
     *
     * ÖRNEK SLO:
     * "p95 latency < 200ms" → İsteklerin %95'i 200ms'den hızlı olacak
     */
    static double percentile(double[] data, double p) {
        double[] sorted = data.clone();
        Arrays.sort(sorted);
        int index = (int) Math.ceil(p / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, Math.min(index, sorted.length - 1))];
    }

    static void percentileDemo() {
        System.out.println("--- 2. Percentiles (SLA/SLO) ---");

        // Simüle edilmiş response time verileri (ms)
        Random random = new Random(42);
        double[] responseTimes = new double[1000];
        for (int i = 0; i < 1000; i++) {
            // %95 normal response, %5 yavaş response (long tail)
            if (random.nextDouble() < 0.95) {
                responseTimes[i] = 50 + random.nextGaussian() * 20; // Normal: ~50ms
            } else {
                responseTimes[i] = 200 + random.nextDouble() * 800; // Slow: 200-1000ms
            }
        }

        System.out.println("  p50 (median): " + String.format("%.1f", percentile(responseTimes, 50)) + "ms");
        System.out.println("  p90:          " + String.format("%.1f", percentile(responseTimes, 90)) + "ms");
        System.out.println("  p95:          " + String.format("%.1f", percentile(responseTimes, 95)) + "ms");
        System.out.println("  p99:          " + String.format("%.1f", percentile(responseTimes, 99)) + "ms");
        System.out.println("  mean:         " + String.format("%.1f", mean(responseTimes)) + "ms");
        System.out.println("  stddev:       " + String.format("%.1f", standardDeviation(responseTimes)) + "ms");
        System.out.println();
        System.out.println("  ⚠️  Mean yanıltıcı olabilir! p95/p99 daha doğru SLO metriğidir.");
        System.out.println("  Çünkü birkaç aşırı yavaş istek mean'i yukarı çeker.");
    }

    // ========================================================================
    // 3. PROBABILITY BASICS (Olasılık Temelleri)
    // ========================================================================
    static void probabilityBasics() {
        System.out.println("\n--- 3. Probability Basics ---");

        // Bağımsız olaylar
        double serverUptime = 0.999; // %99.9 uptime
        int serverCount = 3;

        // Tüm sunucuların aynı anda çökmesi olasılığı
        double allDown = Math.pow(1 - serverUptime, serverCount);
        System.out.println("  Tek sunucu downtime: " + (1 - serverUptime) * 100 + "%");
        System.out.println("  3 sunucu aynı anda down: " + String.format("%.9f", allDown * 100) + "%");

        // En az 1 sunucunun çalışma olasılığı
        double atLeastOneUp = 1 - allDown;
        System.out.println("  En az 1 sunucu up: " + String.format("%.7f", atLeastOneUp * 100) + "%");

        // Nines hesaplama (availability)
        System.out.println("\n  AVAILABILITY TABLE:");
        System.out.println("  ┌──────────┬──────────────┬────────────────────┐");
        System.out.println("  │ Nines    │ Uptime %     │ Yıllık Downtime    │");
        System.out.println("  ├──────────┼──────────────┼────────────────────┤");
        System.out.println("  │ 2 nines  │ 99%          │ 3.65 gün           │");
        System.out.println("  │ 3 nines  │ 99.9%        │ 8.76 saat          │");
        System.out.println("  │ 4 nines  │ 99.99%       │ 52.6 dakika        │");
        System.out.println("  │ 5 nines  │ 99.999%      │ 5.26 dakika        │");
        System.out.println("  └──────────┴──────────────┴────────────────────┘");
    }

    // ========================================================================
    // 4. NORMAL DISTRIBUTION (Normal Dağılım)
    // ========================================================================
    static void normalDistribution() {
        System.out.println("\n--- 4. Normal Distribution ---");

        System.out.println("  68-95-99.7 Kuralı:");
        System.out.println("  ├── Mean ± 1σ → %68.2 veri");
        System.out.println("  ├── Mean ± 2σ → %95.4 veri");
        System.out.println("  └── Mean ± 3σ → %99.7 veri");
        System.out.println();

        // Latency alerting örneği
        double meanLatency = 100; // ms
        double stdDev = 15;       // ms

        System.out.println("  Latency Alerting Örneği (mean=100ms, σ=15ms):");
        System.out.println("  ├── Normal aralık (±1σ): " + (meanLatency - stdDev) + "ms - " + (meanLatency + stdDev) + "ms");
        System.out.println("  ├── Warning (>2σ):  >" + (meanLatency + 2 * stdDev) + "ms");
        System.out.println("  └── Critical (>3σ): >" + (meanLatency + 3 * stdDev) + "ms");
        System.out.println();
        System.out.println("  ✅ Monitoring: mean + 3σ üstündeki değerler anomali!");
    }

    // ========================================================================
    // 5. A/B TESTING FUNDAMENTALS
    // ========================================================================
    static void abTestingBasics() {
        System.out.println("\n--- 5. A/B Testing Fundamentals ---");

        System.out.println("""
              A/B Testing Adımları:
              1. Hipotez kur: "Yeni buton rengi conversion'ı artırır"
              2. Sample size hesapla (statistical power)
              3. Kontrol (A) ve Test (B) gruplarını oluştur
              4. Yeterli veri topla (min 1-2 hafta)
              5. Sonuçları istatistiksel olarak analiz et
              
              ÖNEMLİ KAVRAMLAR:
              ┌─────────────────────┬───────────────────────────────────────┐
              │ p-value             │ Sonucun şans eseri olma olasılığı     │
              │                     │ p < 0.05 → istatistiksel anlamlı      │
              ├─────────────────────┼───────────────────────────────────────┤
              │ Confidence Level    │ Genellikle %95 (α = 0.05)            │
              ├─────────────────────┼───────────────────────────────────────┤
              │ Statistical Power   │ Gerçek farkı yakalama olasılığı      │
              │                     │ Genellikle %80 hedeflenir             │
              ├─────────────────────┼───────────────────────────────────────┤
              │ Type I Error (α)    │ False positive - fark yokken var demek│
              ├─────────────────────┼───────────────────────────────────────┤
              │ Type II Error (β)   │ False negative - fark varken yok demek│
              ├─────────────────────┼───────────────────────────────────────┤
              │ Effect Size         │ Farkın büyüklüğü (practical impact)  │
              └─────────────────────┴───────────────────────────────────────┘
              """);

        // Simple A/B test simulation
        Random random = new Random(42);
        double conversionA = 0.10; // %10 conversion
        double conversionB = 0.12; // %12 conversion
        int sampleSize = 5000;

        int successA = 0, successB = 0;
        for (int i = 0; i < sampleSize; i++) {
            if (random.nextDouble() < conversionA) successA++;
            if (random.nextDouble() < conversionB) successB++;
        }

        double rateA = (double) successA / sampleSize * 100;
        double rateB = (double) successB / sampleSize * 100;
        double lift = (rateB - rateA) / rateA * 100;

        System.out.println("  Simülasyon (n=" + sampleSize + "):");
        System.out.println("  Grup A conversion: " + String.format("%.2f", rateA) + "%");
        System.out.println("  Grup B conversion: " + String.format("%.2f", rateB) + "%");
        System.out.println("  Lift: +" + String.format("%.1f", lift) + "%");
    }

    // ========================================================================
    // 6. CORRELATION vs CAUSATION
    // ========================================================================
    static void correlationVsCausation() {
        System.out.println("\n--- 6. Correlation vs Causation ---");

        System.out.println("""
              ⚠️  Korelasyon ≠ Nedensellik!
              
              Örnek: Dondurma satışları ↑ = Boğulma vakaları ↑
              → Dondurma boğulmaya neden olmaz! Her ikisi de sıcak havadan etkilenir.
              
              Yazılımda:
              ❌ "Deploy sonrası error arttı" → Her zaman deploy suçlu olmayabilir
              ✅ Kontrollü test yap (A/B, canary deployment)
              ✅ Confounding variable'ları kontrol et
              ✅ Temporal correlation bile yetmez (post hoc ergo propter hoc)
              """);

        // Pearson Correlation Coefficient
        double[] x = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        double[] y = {2.1, 3.9, 6.2, 7.8, 10.1, 12.3, 13.9, 16.0, 18.2, 20.1};

        double correlation = pearsonCorrelation(x, y);
        System.out.println("  Pearson Correlation: " + String.format("%.4f", correlation));
        System.out.println("  Yorum: " + interpretCorrelation(correlation));
    }

    static double pearsonCorrelation(double[] x, double[] y) {
        double meanX = mean(x), meanY = mean(y);
        double sumXY = 0, sumX2 = 0, sumY2 = 0;
        for (int i = 0; i < x.length; i++) {
            double dx = x[i] - meanX, dy = y[i] - meanY;
            sumXY += dx * dy;
            sumX2 += dx * dx;
            sumY2 += dy * dy;
        }
        return sumXY / Math.sqrt(sumX2 * sumY2);
    }

    static String interpretCorrelation(double r) {
        double abs = Math.abs(r);
        if (abs > 0.9) return "Çok güçlü " + (r > 0 ? "pozitif" : "negatif") + " korelasyon";
        if (abs > 0.7) return "Güçlü " + (r > 0 ? "pozitif" : "negatif") + " korelasyon";
        if (abs > 0.4) return "Orta " + (r > 0 ? "pozitif" : "negatif") + " korelasyon";
        if (abs > 0.2) return "Zayıf " + (r > 0 ? "pozitif" : "negatif") + " korelasyon";
        return "Korelasyon yok";
    }

    // ========================================================================
    // 7. BAYESIAN THINKING
    // ========================================================================
    static void bayesianThinking() {
        System.out.println("\n--- 7. Bayesian Thinking ---");

        System.out.println("""
              Bayes Teoremi: P(A|B) = P(B|A) × P(A) / P(B)
              
              YAZILIMDA KULLANIM:
              
              Örnek: Monitoring Alert Doğruluğu
              - P(Gerçek hata) = 0.01 (sistemde %1 oranında gerçek hata)
              - P(Alert | Gerçek hata) = 0.95 (alert gerçek hatayı %95 yakalar)
              - P(Alert | Hata yok) = 0.05 (false positive oranı %5)
              """);

        // Bayes hesaplama
        double pError = 0.01;          // Prior: gerçek hata olasılığı
        double pAlertGivenError = 0.95; // Sensitivity
        double pAlertGivenNoError = 0.05; // False positive rate

        double pAlert = pAlertGivenError * pError + pAlertGivenNoError * (1 - pError);
        double pErrorGivenAlert = pAlertGivenError * pError / pAlert;

        System.out.println("  P(Alert) = " + String.format("%.4f", pAlert));
        System.out.println("  P(Gerçek hata | Alert) = " + String.format("%.2f", pErrorGivenAlert * 100) + "%");
        System.out.println();
        System.out.println("  ⚠️  Alert geldiğinde gerçek hata olma olasılığı sadece "
                + String.format("%.0f", pErrorGivenAlert * 100) + "%!");
        System.out.println("  → Bu yüzden alert fatigue ciddi bir problem.");
        System.out.println("  → False positive'leri azaltmak kritik.");
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Statistics Basics for Software Engineers ===\n");

        // 1. Descriptive Statistics
        System.out.println("--- 1. Descriptive Statistics ---");
        double[] data = {10, 20, 30, 40, 50, 50, 60, 70, 80, 90, 100, 500};
        System.out.println("  Data: " + Arrays.toString(data));
        System.out.println("  Mean: " + String.format("%.1f", mean(data)));
        System.out.println("  Median: " + String.format("%.1f", median(data)));
        System.out.println("  Mode: " + String.format("%.1f", mode(data)));
        System.out.println("  Std Dev: " + String.format("%.1f", standardDeviation(data)));
        System.out.println("  ⚠️ Mean (91.7) vs Median (55.0) farkına dikkat! Outlier (500) mean'i etkiler.");

        // 2-7
        percentileDemo();
        probabilityBasics();
        normalDistribution();
        abTestingBasics();
        correlationVsCausation();
        bayesianThinking();
    }
}

