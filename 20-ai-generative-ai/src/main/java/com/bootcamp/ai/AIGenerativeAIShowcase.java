package com.bootcamp.ai;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================================================
 * AI & GENERATIVE AI - Senior Developer Bootcamp
 * ============================================================================
 *
 * Senior developer'ın AI konusunda bilmesi gerekenler:
 *
 * 1. ML TEMELLERİ
 *    - Supervised / Unsupervised / Reinforcement Learning
 *    - Classification, Regression, Clustering
 *    - Overfitting / Underfitting
 *    - Training / Validation / Test split
 *    - Feature engineering
 *
 * 2. GENERATIVE AI & LLM
 *    - Transformer architecture
 *    - Tokenization
 *    - Prompt Engineering
 *    - RAG (Retrieval Augmented Generation)
 *    - Fine-tuning vs Prompt Engineering
 *    - Embedding & Vector Databases
 *    - Hallucination & Guardrails
 *
 * 3. AI INTEGRATION PATTERNS
 *    - API-based (OpenAI, Anthropic, Google)
 *    - Spring AI framework
 *    - Langchain4j
 *    - Vector stores (Pinecone, Weaviate, pgvector)
 *
 * 4. MÜLAKAT KONULARI
 *    - AI-powered features tasarımı
 *    - RAG system design
 *    - Prompt engineering best practices
 *    - Cost optimization
 *    - Ethical AI considerations
 * ============================================================================
 */
public class AIGenerativeAIShowcase {

    // ========================================================================
    // 1. BASIC ML CONCEPTS (Simplified implementations)
    // ========================================================================

    // K-Nearest Neighbors (KNN) - Classification
    static class SimpleKNN {
        record DataPoint(double[] features, String label) {}

        private final List<DataPoint> trainingData = new ArrayList<>();

        void train(double[] features, String label) {
            trainingData.add(new DataPoint(features, label));
        }

        String predict(double[] features, int k) {
            return trainingData.stream()
                    .sorted(Comparator.comparingDouble(dp -> euclideanDistance(dp.features(), features)))
                    .limit(k)
                    .collect(Collectors.groupingBy(DataPoint::label, Collectors.counting()))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("unknown");
        }

        private double euclideanDistance(double[] a, double[] b) {
            double sum = 0;
            for (int i = 0; i < a.length; i++) {
                sum += Math.pow(a[i] - b[i], 2);
            }
            return Math.sqrt(sum);
        }
    }

    // Simple Linear Regression
    static class SimpleLinearRegression {
        private double slope;
        private double intercept;

        void train(double[] x, double[] y) {
            int n = x.length;
            double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
            for (int i = 0; i < n; i++) {
                sumX += x[i];
                sumY += y[i];
                sumXY += x[i] * y[i];
                sumX2 += x[i] * x[i];
            }
            slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
            intercept = (sumY - slope * sumX) / n;
        }

        double predict(double x) {
            return slope * x + intercept;
        }

        @Override
        public String toString() {
            return String.format("y = %.2fx + %.2f", slope, intercept);
        }
    }

    // ========================================================================
    // 2. TEXT SIMILARITY (Cosine Similarity)
    // ========================================================================
    // Embedding vektörleri karşılaştırmak için kullanılır
    static double cosineSimilarity(double[] a, double[] b) {
        double dotProduct = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    // ========================================================================
    // 3. SIMPLE TF-IDF (Term Frequency-Inverse Document Frequency)
    // ========================================================================
    static class SimpleTFIDF {
        private final List<Map<String, Integer>> documents = new ArrayList<>();
        private final Set<String> vocabulary = new HashSet<>();

        void addDocument(String text) {
            Map<String, Integer> wordCount = new HashMap<>();
            for (String word : text.toLowerCase().split("\\W+")) {
                wordCount.merge(word, 1, Integer::sum);
                vocabulary.add(word);
            }
            documents.add(wordCount);
        }

        double tf(String term, int docIndex) {
            Map<String, Integer> doc = documents.get(docIndex);
            int termCount = doc.getOrDefault(term.toLowerCase(), 0);
            int totalTerms = doc.values().stream().mapToInt(Integer::intValue).sum();
            return (double) termCount / totalTerms;
        }

        double idf(String term) {
            long docsWithTerm = documents.stream()
                    .filter(doc -> doc.containsKey(term.toLowerCase()))
                    .count();
            if (docsWithTerm == 0) return 0;
            return Math.log((double) documents.size() / docsWithTerm);
        }

        double tfidf(String term, int docIndex) {
            return tf(term, docIndex) * idf(term);
        }
    }

    // ========================================================================
    // 4. PROMPT ENGINEERING PATTERNS
    // ========================================================================
    static void promptEngineeringGuide() {
        System.out.println("""
              
              PROMPT ENGINEERING PATTERNS:
              
              1. ZERO-SHOT:
                 "Classify the following review as positive or negative:
                  'This product is amazing!'"
              
              2. FEW-SHOT:
                 "Classify reviews:
                  'Great quality' → Positive
                  'Terrible experience' → Negative
                  'Really enjoyed using it' → "
              
              3. CHAIN-OF-THOUGHT (CoT):
                 "Solve step by step:
                  A store has 42 apples. It sold 15 in the morning
                  and received 8 more. How many are left?
                  
                  Step 1: Start with 42 apples
                  Step 2: Sold 15 → 42 - 15 = 27
                  Step 3: Received 8 → 27 + 8 = 35
                  Answer: 35 apples"
              
              4. SYSTEM PROMPT:
                 "You are a senior Java developer. Review the following
                  code for potential issues, focusing on:
                  - Thread safety
                  - Memory leaks
                  - Error handling
                  - Performance
                  Provide actionable suggestions."
              
              5. RAG (Retrieval Augmented Generation):
                 ┌────────────┐     ┌──────────────┐
                 │ User Query │ → │ Embedding    │
                 └────────────┘     │ Generation   │
                                    └──────┬───────┘
                                           ↓
                                    ┌──────────────┐
                                    │ Vector DB    │ → Relevant docs
                                    │ (Similarity  │
                                    │  Search)     │
                                    └──────┬───────┘
                                           ↓
                                    ┌──────────────┐
                                    │ LLM          │ → Context + Query
                                    │ (Generate    │    → Answer
                                    │  Response)   │
                                    └──────────────┘
              
              6. PROMPT ANTI-PATTERNS:
                 ❌ Çok uzun, belirsiz prompt'lar
                 ❌ Negation kullanmak ("don't" yerine "avoid")
                 ❌ Birden fazla task tek prompt'ta
                 ❌ Context vermeden soru sormak
                 ❌ Output format belirtmemek
              """);
    }

    // ========================================================================
    // 5. AI INTEGRATION ARCHITECTURE
    // ========================================================================
    static void aiArchitecture() {
        System.out.println("""
              
              AI INTEGRATION ARCHITECTURE:
              
              ┌─────────────────────────────────────────────────────────────┐
              │                    Application Layer                        │
              │  ┌──────────┐  ┌──────────────┐  ┌──────────────┐        │
              │  │ REST API │  │ Chat UI      │  │ Batch Jobs   │        │
              │  └────┬─────┘  └──────┬───────┘  └──────┬───────┘        │
              │       │               │                  │                │
              │  ┌────┴───────────────┴──────────────────┴───────┐        │
              │  │              AI Service Layer                   │        │
              │  │  - Prompt management                           │        │
              │  │  - Context assembly                            │        │
              │  │  - Response parsing                            │        │
              │  │  - Rate limiting / Cost tracking               │        │
              │  │  - Caching (same queries)                      │        │
              │  │  - Guardrails (input/output validation)        │        │
              │  └────┬───────────────┬──────────────────┬───────┘        │
              │       │               │                  │                │
              │  ┌────┴────┐    ┌─────┴─────┐    ┌──────┴──────┐        │
              │  │ LLM API │    │ Vector DB │    │ Knowledge   │        │
              │  │ (OpenAI │    │ (pgvector │    │ Base        │        │
              │  │  Claude)│    │  Pinecone)│    │             │        │
              │  └─────────┘    └───────────┘    └─────────────┘        │
              └─────────────────────────────────────────────────────────┘
              
              SPRING AI INTEGRATION (pseudo-code):
              
              @Service
              class AIAssistantService {
                  private final ChatClient chatClient;
                  private final VectorStore vectorStore;
              
                  // RAG-based question answering
                  String answer(String question) {
                      // 1. Retrieve relevant context
                      List<Document> docs = vectorStore
                          .similaritySearch(question, 5);
              
                      // 2. Build prompt with context
                      String context = docs.stream()
                          .map(Document::getContent)
                          .collect(joining("\\n"));
              
                      // 3. Generate answer
                      return chatClient.prompt()
                          .system("Answer based on the context provided")
                          .user(question + "\\nContext: " + context)
                          .call()
                          .content();
                  }
              }
              
              COST OPTIMIZATION:
              ✅ Prompt caching (aynı sorular)
              ✅ Token sayısı optimizasyonu
              ✅ Küçük model kullan mümkünse (GPT-4 → GPT-3.5)
              ✅ Batch processing
              ✅ Rate limiting
              ✅ Response streaming
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== AI & Generative AI Demo ===\n");

        // KNN Classification
        System.out.println("--- 1. KNN Classification ---");
        SimpleKNN knn = new SimpleKNN();
        // Training data: [height, weight] → category
        knn.train(new double[]{170, 70}, "normal");
        knn.train(new double[]{180, 90}, "overweight");
        knn.train(new double[]{160, 55}, "underweight");
        knn.train(new double[]{175, 75}, "normal");
        knn.train(new double[]{165, 60}, "normal");
        knn.train(new double[]{185, 95}, "overweight");

        String prediction = knn.predict(new double[]{172, 68}, 3);
        System.out.println("  Prediction for [172, 68]: " + prediction);

        // Linear Regression
        System.out.println("\n--- 2. Linear Regression ---");
        SimpleLinearRegression lr = new SimpleLinearRegression();
        double[] x = {1, 2, 3, 4, 5};
        double[] y = {2.1, 4.0, 5.9, 8.1, 10.0};
        lr.train(x, y);
        System.out.println("  Model: " + lr);
        System.out.println("  Predict x=6: " + String.format("%.2f", lr.predict(6)));
        System.out.println("  Predict x=10: " + String.format("%.2f", lr.predict(10)));

        // Cosine Similarity
        System.out.println("\n--- 3. Cosine Similarity (Embeddings) ---");
        double[] embedding1 = {1, 2, 3}; // "java programming"
        double[] embedding2 = {1, 2, 4}; // "java development"
        double[] embedding3 = {5, 0, 1}; // "cooking recipes"
        System.out.println("  'java prog' vs 'java dev': " +
                String.format("%.4f", cosineSimilarity(embedding1, embedding2)));
        System.out.println("  'java prog' vs 'cooking': " +
                String.format("%.4f", cosineSimilarity(embedding1, embedding3)));

        // TF-IDF
        System.out.println("\n--- 4. TF-IDF ---");
        SimpleTFIDF tfidf = new SimpleTFIDF();
        tfidf.addDocument("Java is a programming language");
        tfidf.addDocument("Python is also a programming language");
        tfidf.addDocument("Machine learning uses Python and Java");

        System.out.println("  TF-IDF 'java' in doc 0: " + String.format("%.4f", tfidf.tfidf("java", 0)));
        System.out.println("  TF-IDF 'programming' in doc 0: " + String.format("%.4f", tfidf.tfidf("programming", 0)));
        System.out.println("  TF-IDF 'machine' in doc 2: " + String.format("%.4f", tfidf.tfidf("machine", 2)));

        promptEngineeringGuide();
        aiArchitecture();
    }
}

