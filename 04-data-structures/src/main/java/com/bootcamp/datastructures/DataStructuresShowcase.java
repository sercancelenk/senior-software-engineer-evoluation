package com.bootcamp.datastructures;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * VERİ YAPILARI - Senior Developer Bootcamp
 * ============================================================================
 *
 * Bir senior developer'ın bilmesi gereken veri yapıları ve ne zaman kullanılacağı:
 *
 * 1. ARRAY / LIST       - Sıralı erişim, index-based
 * 2. SET                - Tekrarsız koleksiyon
 * 3. MAP / HASH TABLE   - Key-Value çiftleri, O(1) erişim
 * 4. STACK              - LIFO (Son giren ilk çıkar)
 * 5. QUEUE / DEQUE      - FIFO (İlk giren ilk çıkar)
 * 6. PRIORITY QUEUE     - Öncelikli kuyruk (Heap)
 * 7. TREE / TRIE        - Hiyerarşik yapı
 * 8. GRAPH              - İlişkisel yapı
 * 9. LINKED LIST        - Dinamik boyutlu liste
 * 10. CONCURRENT STRUCTURES - Thread-safe yapılar
 *
 * BIG O NOTATION:
 * O(1)       - Sabit zaman (HashMap get)
 * O(log n)   - Logaritmik (Binary Search, TreeMap)
 * O(n)       - Doğrusal (Array traversal)
 * O(n log n) - Linearithmik (Sorting)
 * O(n²)      - Karesel (Nested loops)
 * ============================================================================
 */
public class DataStructuresShowcase {

    // ========================================================================
    // 1. LIST IMPLEMENTATIONS ve NE ZAMAN KULLANILIR
    // ========================================================================
    static void listDemo() {
        System.out.println("--- 1. List Implementations ---");

        // ArrayList: Random access O(1), Insert/Delete O(n)
        // Kullan: Index ile erişim çok, ekleme/silme az ise
        List<String> arrayList = new ArrayList<>();
        arrayList.add("Java");
        arrayList.add("Kotlin");
        arrayList.add("Scala");
        System.out.println("  ArrayList get(0): " + arrayList.get(0)); // O(1)

        // LinkedList: Random access O(n), Insert/Delete head/tail O(1)
        // Kullan: Başa/sona sık ekleme/silme gerekiyorsa
        LinkedList<String> linkedList = new LinkedList<>();
        linkedList.addFirst("First");  // O(1)
        linkedList.addLast("Last");    // O(1)
        linkedList.add(1, "Middle");   // O(n) - ortaya ekleme

        // Unmodifiable List (Java 9+)
        List<String> immutableList = List.of("A", "B", "C");
        // immutableList.add("D"); // UnsupportedOperationException!

        // CopyOnWriteArrayList: Thread-safe, read-heavy scenarios
        List<String> cowList = new CopyOnWriteArrayList<>(arrayList);

        System.out.println("  LinkedList: " + linkedList);
        System.out.println("  Immutable: " + immutableList);
    }

    // ========================================================================
    // 2. SET IMPLEMENTATIONS
    // ========================================================================
    static void setDemo() {
        System.out.println("\n--- 2. Set Implementations ---");

        // HashSet: O(1) add/remove/contains, sırasız
        Set<String> hashSet = new HashSet<>(Arrays.asList("banana", "apple", "cherry", "apple"));
        System.out.println("  HashSet (no order): " + hashSet);

        // LinkedHashSet: O(1) operations + insertion order korunur
        Set<String> linkedHashSet = new LinkedHashSet<>(Arrays.asList("banana", "apple", "cherry"));
        System.out.println("  LinkedHashSet (insertion order): " + linkedHashSet);

        // TreeSet: O(log n) operations, sorted
        Set<String> treeSet = new TreeSet<>(Arrays.asList("banana", "apple", "cherry"));
        System.out.println("  TreeSet (sorted): " + treeSet);

        // EnumSet: Enum değerleri için optimize edilmiş set
        Set<DayOfWeek> weekend = EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        System.out.println("  EnumSet: " + weekend);

        // Set operations
        Set<Integer> setA = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
        Set<Integer> setB = new HashSet<>(Arrays.asList(3, 4, 5, 6, 7));

        // Union (Birleşim)
        Set<Integer> union = new HashSet<>(setA);
        union.addAll(setB);
        System.out.println("  Union: " + union);

        // Intersection (Kesişim)
        Set<Integer> intersection = new HashSet<>(setA);
        intersection.retainAll(setB);
        System.out.println("  Intersection: " + intersection);

        // Difference (Fark)
        Set<Integer> difference = new HashSet<>(setA);
        difference.removeAll(setB);
        System.out.println("  Difference (A-B): " + difference);
    }

    enum DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    // ========================================================================
    // 3. MAP IMPLEMENTATIONS
    // ========================================================================
    static void mapDemo() {
        System.out.println("\n--- 3. Map Implementations ---");

        // HashMap: O(1) get/put, sırasız
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("Java", 1995);
        hashMap.put("Python", 1991);
        hashMap.put("Go", 2009);

        // LinkedHashMap: insertion order korunur
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>(hashMap);

        // TreeMap: Key'lere göre sorted, O(log n)
        Map<String, Integer> treeMap = new TreeMap<>(hashMap);

        System.out.println("  HashMap: " + hashMap);
        System.out.println("  TreeMap (sorted): " + treeMap);

        // Useful Map methods (Java 8+)
        hashMap.putIfAbsent("Rust", 2010);
        hashMap.computeIfAbsent("Kotlin", k -> 2011);
        hashMap.merge("Java", 1, (oldVal, newVal) -> oldVal); // Merge

        // getOrDefault
        int year = hashMap.getOrDefault("C++", 1979);
        System.out.println("  getOrDefault C++: " + year);

        // forEach
        hashMap.forEach((lang, y) -> {});

        // Word frequency counter (çok sık kullanılan pattern)
        String text = "the quick brown fox jumps over the lazy dog the fox";
        Map<String, Long> wordFrequency = Arrays.stream(text.split(" "))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        System.out.println("  Word frequency: " + wordFrequency);

        // LRU Cache with LinkedHashMap
        Map<String, String> lruCache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > 3; // Max 3 entry
            }
        };
        lruCache.put("a", "1");
        lruCache.put("b", "2");
        lruCache.put("c", "3");
        lruCache.get("a"); // 'a' en son erişilen oldu
        lruCache.put("d", "4"); // 'b' çıkarılır (LRU)
        System.out.println("  LRU Cache: " + lruCache);
    }

    // ========================================================================
    // 4. STACK (LIFO)
    // ========================================================================
    static void stackDemo() {
        System.out.println("\n--- 4. Stack (LIFO) ---");

        // Java'da Stack yerine Deque kullanılmalı (Stack legacy class'tır)
        Deque<String> stack = new ArrayDeque<>();
        stack.push("bottom");
        stack.push("middle");
        stack.push("top");

        System.out.println("  Peek: " + stack.peek());  // top (çıkarmadan bakar)
        System.out.println("  Pop: " + stack.pop());     // top (çıkarır)
        System.out.println("  Pop: " + stack.pop());     // middle

        // Gerçek dünya: Parantez eşleştirme
        System.out.println("  Balanced: " + isBalanced("({[]})"));
        System.out.println("  Balanced: " + isBalanced("({[})"));
    }

    static boolean isBalanced(String expression) {
        Deque<Character> stack = new ArrayDeque<>();
        Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{');

        for (char c : expression.toCharArray()) {
            if ("({[".indexOf(c) >= 0) {
                stack.push(c);
            } else if (pairs.containsKey(c)) {
                if (stack.isEmpty() || !stack.pop().equals(pairs.get(c))) {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    // ========================================================================
    // 5. QUEUE / DEQUE (FIFO)
    // ========================================================================
    static void queueDemo() {
        System.out.println("\n--- 5. Queue (FIFO) ---");

        Queue<String> queue = new LinkedList<>();
        queue.offer("Task 1");
        queue.offer("Task 2");
        queue.offer("Task 3");

        System.out.println("  Peek: " + queue.peek());   // Task 1
        System.out.println("  Poll: " + queue.poll());    // Task 1 (çıkarır)
        System.out.println("  Poll: " + queue.poll());    // Task 2

        // Deque: Çift yönlü kuyruk
        Deque<String> deque = new ArrayDeque<>();
        deque.offerFirst("A");
        deque.offerLast("B");
        deque.offerFirst("C");
        System.out.println("  Deque: " + deque); // [C, A, B]
    }

    // ========================================================================
    // 6. PRIORITY QUEUE (Min-Heap / Max-Heap)
    // ========================================================================
    static void priorityQueueDemo() {
        System.out.println("\n--- 6. Priority Queue ---");

        // Min-Heap (varsayılan)
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        minHeap.addAll(Arrays.asList(5, 1, 3, 8, 2));
        System.out.print("  Min-Heap order: ");
        while (!minHeap.isEmpty()) {
            System.out.print(minHeap.poll() + " "); // 1 2 3 5 8
        }
        System.out.println();

        // Max-Heap
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        maxHeap.addAll(Arrays.asList(5, 1, 3, 8, 2));
        System.out.print("  Max-Heap order: ");
        while (!maxHeap.isEmpty()) {
            System.out.print(maxHeap.poll() + " "); // 8 5 3 2 1
        }
        System.out.println();

        // Custom priority: Task scheduling
        record Task(String name, int priority) implements Comparable<Task> {
            @Override
            public int compareTo(Task other) {
                return Integer.compare(this.priority, other.priority);
            }
        }

        PriorityQueue<Task> taskQueue = new PriorityQueue<>();
        taskQueue.add(new Task("Low priority task", 3));
        taskQueue.add(new Task("Critical task", 1));
        taskQueue.add(new Task("Medium task", 2));

        System.out.println("  Task priority order:");
        while (!taskQueue.isEmpty()) {
            Task t = taskQueue.poll();
            System.out.println("    Priority " + t.priority() + ": " + t.name());
        }
    }

    // ========================================================================
    // 7. TRIE (Prefix Tree) - Autocomplete / Search
    // ========================================================================
    static class Trie {
        private final TrieNode root = new TrieNode();

        static class TrieNode {
            Map<Character, TrieNode> children = new HashMap<>();
            boolean isEndOfWord = false;
        }

        public void insert(String word) {
            TrieNode current = root;
            for (char c : word.toCharArray()) {
                current = current.children.computeIfAbsent(c, k -> new TrieNode());
            }
            current.isEndOfWord = true;
        }

        public boolean search(String word) {
            TrieNode node = findNode(word);
            return node != null && node.isEndOfWord;
        }

        public boolean startsWith(String prefix) {
            return findNode(prefix) != null;
        }

        public List<String> autocomplete(String prefix) {
            List<String> results = new ArrayList<>();
            TrieNode node = findNode(prefix);
            if (node != null) {
                collectWords(node, new StringBuilder(prefix), results);
            }
            return results;
        }

        private TrieNode findNode(String prefix) {
            TrieNode current = root;
            for (char c : prefix.toCharArray()) {
                current = current.children.get(c);
                if (current == null) return null;
            }
            return current;
        }

        private void collectWords(TrieNode node, StringBuilder prefix, List<String> results) {
            if (node.isEndOfWord) results.add(prefix.toString());
            for (var entry : node.children.entrySet()) {
                prefix.append(entry.getKey());
                collectWords(entry.getValue(), prefix, results);
                prefix.deleteCharAt(prefix.length() - 1);
            }
        }
    }

    static void trieDemo() {
        System.out.println("\n--- 7. Trie (Autocomplete) ---");
        Trie trie = new Trie();
        trie.insert("apple");
        trie.insert("app");
        trie.insert("application");
        trie.insert("apply");
        trie.insert("banana");

        System.out.println("  Search 'app': " + trie.search("app"));           // true
        System.out.println("  Search 'apt': " + trie.search("apt"));           // false
        System.out.println("  StartsWith 'app': " + trie.startsWith("app"));   // true
        System.out.println("  Autocomplete 'app': " + trie.autocomplete("app")); // [app, apple, application, apply]
    }

    // ========================================================================
    // 8. GRAPH (Adjacency List)
    // ========================================================================
    static class Graph {
        private final Map<String, List<String>> adjacencyList = new HashMap<>();

        public void addVertex(String vertex) {
            adjacencyList.putIfAbsent(vertex, new ArrayList<>());
        }

        public void addEdge(String from, String to) {
            adjacencyList.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adjacencyList.computeIfAbsent(to, k -> new ArrayList<>()).add(from); // Undirected
        }

        // BFS - Genişlik öncelikli arama
        public List<String> bfs(String start) {
            List<String> visited = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            Queue<String> queue = new LinkedList<>();

            queue.offer(start);
            seen.add(start);

            while (!queue.isEmpty()) {
                String vertex = queue.poll();
                visited.add(vertex);

                for (String neighbor : adjacencyList.getOrDefault(vertex, Collections.emptyList())) {
                    if (seen.add(neighbor)) {
                        queue.offer(neighbor);
                    }
                }
            }
            return visited;
        }

        // DFS - Derinlik öncelikli arama
        public List<String> dfs(String start) {
            List<String> visited = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            dfsHelper(start, seen, visited);
            return visited;
        }

        private void dfsHelper(String vertex, Set<String> seen, List<String> visited) {
            seen.add(vertex);
            visited.add(vertex);
            for (String neighbor : adjacencyList.getOrDefault(vertex, Collections.emptyList())) {
                if (!seen.contains(neighbor)) {
                    dfsHelper(neighbor, seen, visited);
                }
            }
        }

        // Shortest path (BFS-based)
        public List<String> shortestPath(String start, String end) {
            Map<String, String> parent = new HashMap<>();
            Queue<String> queue = new LinkedList<>();
            Set<String> visited = new HashSet<>();

            queue.offer(start);
            visited.add(start);
            parent.put(start, null);

            while (!queue.isEmpty()) {
                String current = queue.poll();
                if (current.equals(end)) break;

                for (String neighbor : adjacencyList.getOrDefault(current, Collections.emptyList())) {
                    if (visited.add(neighbor)) {
                        parent.put(neighbor, current);
                        queue.offer(neighbor);
                    }
                }
            }

            // Reconstruct path
            List<String> path = new LinkedList<>();
            String current = end;
            while (current != null) {
                path.add(0, current);
                current = parent.get(current);
            }
            return path.get(0).equals(start) ? path : Collections.emptyList();
        }
    }

    static void graphDemo() {
        System.out.println("\n--- 8. Graph ---");
        Graph graph = new Graph();
        graph.addEdge("Istanbul", "Ankara");
        graph.addEdge("Istanbul", "Izmir");
        graph.addEdge("Ankara", "Antalya");
        graph.addEdge("Izmir", "Antalya");
        graph.addEdge("Antalya", "Adana");

        System.out.println("  BFS from Istanbul: " + graph.bfs("Istanbul"));
        System.out.println("  DFS from Istanbul: " + graph.dfs("Istanbul"));
        System.out.println("  Shortest path Istanbul→Adana: " + graph.shortestPath("Istanbul", "Adana"));
    }

    // ========================================================================
    // 9. CONCURRENT DATA STRUCTURES
    // ========================================================================
    static void concurrentDemo() {
        System.out.println("\n--- 9. Concurrent Data Structures ---");

        // ConcurrentHashMap: Thread-safe HashMap
        ConcurrentMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("counter", 0);
        concurrentMap.compute("counter", (k, v) -> v + 1); // Atomic update

        // CopyOnWriteArrayList: Thread-safe for read-heavy workloads
        List<String> cowList = new CopyOnWriteArrayList<>();
        cowList.add("safe");

        // BlockingQueue: Producer-Consumer pattern
        BlockingQueue<String> blockingQueue = new LinkedBlockingQueue<>(10);
        blockingQueue.offer("task1");
        System.out.println("  BlockingQueue poll: " + blockingQueue.poll());

        // ConcurrentLinkedQueue: Non-blocking thread-safe queue
        ConcurrentLinkedQueue<String> clq = new ConcurrentLinkedQueue<>();
        clq.offer("item1");

        System.out.println("  ConcurrentMap: " + concurrentMap);
        System.out.println("  All concurrent structures are thread-safe without external sync!");
    }

    // ========================================================================
    // DOĞRU VERİ YAPISI SEÇİM REHBERİ
    // ========================================================================
    static void selectionGuide() {
        System.out.println("\n--- Data Structure Selection Guide ---");
        System.out.println("""
              ┌─────────────────────────────────────────────────────────────────────┐
              │ Senaryo                          │ Veri Yapısı                      │
              ├─────────────────────────────────────────────────────────────────────┤
              │ Index ile hızlı erişim           │ ArrayList                        │
              │ Sık başa/sona ekleme             │ LinkedList / Deque               │
              │ Tekrarsız koleksiyon             │ HashSet                          │
              │ Sıralı tekrarsız koleksiyon      │ TreeSet                          │
              │ Key-Value hızlı erişim           │ HashMap                          │
              │ Sıralı Key-Value                 │ TreeMap                          │
              │ FIFO kuyruk                      │ ArrayDeque (Queue)               │
              │ Öncelikli işleme                 │ PriorityQueue                    │
              │ LIFO (undo/redo)                 │ ArrayDeque (Stack)               │
              │ Prefix arama / autocomplete      │ Trie                             │
              │ İlişki/bağlantı modelleme        │ Graph (Adjacency List)           │
              │ Thread-safe Map                  │ ConcurrentHashMap                │
              │ Thread-safe Queue                │ LinkedBlockingQueue              │
              │ Thread-safe read-heavy List      │ CopyOnWriteArrayList             │
              │ Sıralı insertion + LRU cache     │ LinkedHashMap                    │
              └─────────────────────────────────────────────────────────────────────┘
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Data Structures Demo ===\n");
        listDemo();
        setDemo();
        mapDemo();
        stackDemo();
        queueDemo();
        priorityQueueDemo();
        trieDemo();
        graphDemo();
        concurrentDemo();
        selectionGuide();
    }
}

