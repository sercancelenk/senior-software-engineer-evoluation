package com.bootcamp.distributed;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

/**
 * ============================================================================
 * DISTRIBUTED SYSTEMS DEEP DIVE - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. CAP Theorem & PACELC
 * 2. Consistency Models
 * 3. Distributed Consensus (Raft simplified)
 * 4. Distributed Locks
 * 5. Vector Clocks & Lamport Timestamps
 * 6. Consistent Hashing
 * 7. Gossip Protocol
 * 8. Split Brain & Fencing
 * ============================================================================
 */
public class DistributedSystemsShowcase {

    // ========================================================================
    // 1. CAP THEOREM & PACELC
    // ========================================================================
    static void capTheorem() {
        System.out.println("=== 1. CAP Theorem & PACELC ===\n");

        System.out.println("""
              CAP THEOREM: Bir distributed sistem aynı anda en fazla 2 garantiyi sağlar.
              
                          Consistency
                             /\\
                            /  \\
                           /    \\
                          / CP   \\
                         /________\\
                        CA        AP
                   Availability  Partition
                                 Tolerance
              
              ⚠️ Network partition KAÇINILMAZ → Gerçekte seçim: CP veya AP
              
              ┌──────────┬─────────┬─────────────────────────────────────┐
              │ Tür      │ Örnekler│ Açıklama                           │
              ├──────────┼─────────┼─────────────────────────────────────┤
              │ CP       │ ZooKeeper│ Partition'da tutarsızlık yerine    │
              │          │ etcd    │ unavailable olur (write reject)     │
              │          │ Redis*  │                                     │
              ├──────────┼─────────┼─────────────────────────────────────┤
              │ AP       │ Cassandra│ Partition'da tutarsız veri kabul   │
              │          │ DynamoDB│ edilir (eventual consistency)       │
              │          │ CouchDB │                                     │
              └──────────┴─────────┴─────────────────────────────────────┘
              
              PACELC (CAP'ın genişletilmişi):
              Partition olduğunda → A vs C seç
              Else (partition yok) → Latency vs Consistency seç
              
              ┌──────────┬────────────┬──────────────────┐
              │ Sistem   │ PA/PC      │ EL/EC            │
              ├──────────┼────────────┼──────────────────┤
              │ DynamoDB │ PA (avail.)│ EL (low latency) │
              │ Cassandra│ PA         │ EL               │
              │ MongoDB  │ PC (cons.) │ EC (consistency) │
              │ Spanner  │ PC         │ EC               │
              └──────────┴────────────┴──────────────────┘
              """);
    }

    // ========================================================================
    // 2. CONSISTENCY MODELS
    // ========================================================================
    static void consistencyModels() {
        System.out.println("=== 2. Consistency Models ===\n");

        System.out.println("""
              CONSISTENCY SPECTRUM (Güçlüden Zayıfa):
              
              ┌─────────────────────────────────────────────────────┐
              │ STRONG           → Linearizability                   │
              │ ████████████████ → Her okuma en son yazmayı görür   │
              │                    (single copy illusion)            │
              ├─────────────────────────────────────────────────────┤
              │ SEQUENTIAL       → Sequential Consistency            │
              │ ███████████████  → Global total order var            │
              │                    ama real-time guarantee yok       │
              ├─────────────────────────────────────────────────────┤
              │ CAUSAL           → Causal Consistency                │
              │ ██████████████   → Nedensel ilişkili yazımlar        │
              │                    sıralı, bağımsızlar sırasız       │
              ├─────────────────────────────────────────────────────┤
              │ READ-YOUR-WRITES → Session Consistency               │
              │ █████████████    → Kendi yazdığını her zaman okur   │
              ├─────────────────────────────────────────────────────┤
              │ EVENTUAL         → Eventual Consistency              │
              │ ████████████     → Sonunda tutarlı olur             │
              │                    (convergence guarantee)           │
              └─────────────────────────────────────────────────────┘
              
              QUORUM READ/WRITE:
              N = total replicas, W = write quorum, R = read quorum
              
              W + R > N → Strong consistency
              W + R ≤ N → Eventual consistency
              
              Örnek: N=3, W=2, R=2 → 2+2=4 > 3 → Strong ✅
              Örnek: N=3, W=1, R=1 → 1+1=2 < 3 → Eventual ❌
              """);
    }

    // ========================================================================
    // 3. DISTRIBUTED CONSENSUS (Simplified Raft)
    // ========================================================================

    enum NodeState { FOLLOWER, CANDIDATE, LEADER }

    static class RaftNode {
        final String id;
        volatile NodeState state = NodeState.FOLLOWER;
        volatile int currentTerm = 0;
        volatile String votedFor = null;
        volatile String leaderId = null;
        final List<String> log = new CopyOnWriteArrayList<>();

        RaftNode(String id) { this.id = id; }

        // Simplified election
        boolean requestVote(int term, String candidateId) {
            if (term > currentTerm) {
                currentTerm = term;
                votedFor = candidateId;
                state = NodeState.FOLLOWER;
                return true;
            }
            return false;
        }

        // Simplified append entries (heartbeat + log replication)
        boolean appendEntries(int term, String leaderId, String entry) {
            if (term >= currentTerm) {
                currentTerm = term;
                this.leaderId = leaderId;
                state = NodeState.FOLLOWER;
                if (entry != null) log.add(entry);
                return true;
            }
            return false;
        }

        @Override
        public String toString() {
            return String.format("Node{%s, %s, term=%d, log=%s}", id, state, currentTerm, log);
        }
    }

    static void raftConsensusDemo() {
        System.out.println("=== 3. Distributed Consensus (Raft) ===\n");

        System.out.println("""
              RAFT CONSENSUS ALGORITHM:
              
              1. LEADER ELECTION:
              ┌──────────┐ timeout ┌───────────┐ majority ┌──────────┐
              │ Follower │ ──────→ │ Candidate │ ──────→  │ Leader   │
              └──────────┘         └───────────┘          └──────────┘
                   ↑                                           │
                   └───── higher term discovered ──────────────┘
              
              2. LOG REPLICATION:
              Leader → AppendEntries RPC → Followers
              Majority acknowledge → Committed
              
              3. SAFETY:
              → Her term'de en fazla 1 leader
              → Leader'ın log'u en güncel
              → Committed entry kaybolmaz
              """);

        // Raft demo
        RaftNode node1 = new RaftNode("node-1");
        RaftNode node2 = new RaftNode("node-2");
        RaftNode node3 = new RaftNode("node-3");
        List<RaftNode> cluster = List.of(node1, node2, node3);

        // Node1 becomes candidate
        node1.state = NodeState.CANDIDATE;
        node1.currentTerm = 1;
        node1.votedFor = node1.id;

        // Request votes
        int votes = 1; // Self-vote
        if (node2.requestVote(1, node1.id)) votes++;
        if (node3.requestVote(1, node1.id)) votes++;

        // Majority check
        if (votes > cluster.size() / 2) {
            node1.state = NodeState.LEADER;
            System.out.println("  " + node1.id + " elected as leader (term=1, votes=" + votes + ")");
        }

        // Leader replicates log
        String entry = "SET key=value";
        int acks = 1; // Self
        for (RaftNode node : List.of(node2, node3)) {
            if (node.appendEntries(1, node1.id, entry)) acks++;
        }
        node1.log.add(entry);

        System.out.println("  Log replicated (acks=" + acks + "/" + cluster.size() + ")");
        cluster.forEach(n -> System.out.println("  " + n));
    }

    // ========================================================================
    // 4. DISTRIBUTED LOCKS
    // ========================================================================
    static void distributedLocks() {
        System.out.println("\n=== 4. Distributed Locks ===\n");

        System.out.println("""
              REDIS DISTRIBUTED LOCK (Redlock):
              
              // Acquire lock
              SET resource_name unique_value NX PX 30000
              // NX = sadece yoksa set et
              // PX = 30 saniye TTL (auto-release)
              
              // Release lock (Lua script ile atomik)
              if redis.call("GET", key) == unique_value then
                  return redis.call("DEL", key)
              end
              
              FENCING TOKEN:
              ┌────────┐         ┌────────┐         ┌────────┐
              │Client A │ lock   │ Lock   │         │Resource│
              │         │ ──────→│ Server │         │        │
              │         │ ←──────│ token=33│        │        │
              │         │        └────────┘         │        │
              │  (GC pause)                         │        │
              │         │                            │        │
              │Client B │ lock   ┌────────┐         │        │
              │         │ ──────→│ Lock   │         │        │
              │         │ ←──────│ token=34│        │        │
              │         │        └────────┘         │        │
              │         │ write(token=34) ─────────→│ ✅ OK  │
              │Client A │ write(token=33) ─────────→│ ❌ Stale│
              └────────┘                            └────────┘
              → Token monoton artar, eski token reddedilir
              
              ⚠️ DIKKAT:
              • Lock mutlaka TTL'li olmalı (deadlock prevention)
              • Clock skew problemine dikkat (Redlock tartışması)
              • Fencing token kullan (Martin Kleppmann önerisi)
              """);

        // Simplified distributed lock simulation
        AtomicLong fencingTokenCounter = new AtomicLong(0);
        Map<String, Long> lockStore = new ConcurrentHashMap<>();

        // Acquire lock
        String resourceId = "order-123";
        long token = fencingTokenCounter.incrementAndGet();
        lockStore.put(resourceId, token);
        System.out.println("  Lock acquired: resource=" + resourceId + ", token=" + token);

        // Fencing: operation with token
        long resourceLastToken = 0;
        if (token > resourceLastToken) {
            System.out.println("  Write accepted: token=" + token + " > lastToken=" + resourceLastToken);
        }

        // Release lock
        lockStore.remove(resourceId);
        System.out.println("  Lock released: " + resourceId);
    }

    // ========================================================================
    // 5. VECTOR CLOCKS & LAMPORT TIMESTAMPS
    // ========================================================================

    // Lamport Clock
    static class LamportClock {
        private final AtomicLong counter = new AtomicLong(0);

        long tick() { return counter.incrementAndGet(); }

        long send() { return tick(); }

        long receive(long remoteTimestamp) {
            return counter.updateAndGet(local -> Math.max(local, remoteTimestamp) + 1);
        }

        long getTime() { return counter.get(); }
    }

    // Vector Clock
    static class VectorClock {
        private final Map<String, Long> clock = new ConcurrentHashMap<>();
        private final String nodeId;

        VectorClock(String nodeId) { this.nodeId = nodeId; }

        void tick() { clock.merge(nodeId, 1L, Long::sum); }

        Map<String, Long> send() {
            tick();
            return new HashMap<>(clock);
        }

        void receive(Map<String, Long> remote) {
            remote.forEach((node, time) ->
                    clock.merge(node, time, Math::max));
            tick();
        }

        // Causality check
        boolean happensBefore(VectorClock other) {
            boolean atLeastOneLess = false;
            for (String node : getAllNodes(other)) {
                long mine = clock.getOrDefault(node, 0L);
                long theirs = other.clock.getOrDefault(node, 0L);
                if (mine > theirs) return false;
                if (mine < theirs) atLeastOneLess = true;
            }
            return atLeastOneLess;
        }

        private Set<String> getAllNodes(VectorClock other) {
            Set<String> all = new HashSet<>(clock.keySet());
            all.addAll(other.clock.keySet());
            return all;
        }

        @Override
        public String toString() { return clock.toString(); }
    }

    static void vectorClocksDemo() {
        System.out.println("\n=== 5. Vector Clocks & Lamport Timestamps ===\n");

        System.out.println("""
              LAMPORT CLOCK: Total ordering (nedensellik belirsiz)
              VECTOR CLOCK: Causal ordering (nedenselliği yakalar)
              
              Vector Clock Örneği:
              Node A: {A:1} → send → {A:2} → send → {A:3}
              Node B:                 recv    {A:2, B:1} → send → {A:2, B:2}
              
              Karşılaştırma:
              {A:2, B:1} < {A:2, B:2}  → Happens-before (causal)
              {A:3} || {A:2, B:2}       → Concurrent (conflict!)
              """);

        // Vector Clock demo
        VectorClock vcA = new VectorClock("A");
        VectorClock vcB = new VectorClock("B");
        VectorClock vcC = new VectorClock("C");

        // A sends to B
        Map<String, Long> msgA1 = vcA.send();
        System.out.println("  A sends: " + vcA);

        vcB.receive(msgA1);
        System.out.println("  B receives from A: " + vcB);

        // B sends to C
        Map<String, Long> msgB1 = vcB.send();
        System.out.println("  B sends: " + vcB);

        vcC.receive(msgB1);
        System.out.println("  C receives from B: " + vcC);

        // A makes local event (concurrent with C)
        vcA.tick();
        System.out.println("  A local event: " + vcA);

        System.out.println("\n  Causality:");
        VectorClock vcA_snapshot = new VectorClock("A");
        vcA_snapshot.receive(msgA1); // Rebuild A's state at msgA1 time
        System.out.println("  A(at msg1) happens-before C? " + vcA_snapshot.happensBefore(vcC));
    }

    // ========================================================================
    // 6. CONSISTENT HASHING
    // ========================================================================

    static class ConsistentHash<T> {
        private final TreeMap<Long, T> ring = new TreeMap<>();
        private final int virtualNodes;

        ConsistentHash(int virtualNodes) {
            this.virtualNodes = virtualNodes;
        }

        void addNode(T node) {
            for (int i = 0; i < virtualNodes; i++) {
                long hash = hash(node.toString() + "#" + i);
                ring.put(hash, node);
            }
        }

        void removeNode(T node) {
            for (int i = 0; i < virtualNodes; i++) {
                long hash = hash(node.toString() + "#" + i);
                ring.remove(hash);
            }
        }

        T getNode(String key) {
            if (ring.isEmpty()) return null;
            long hash = hash(key);
            Map.Entry<Long, T> entry = ring.ceilingEntry(hash);
            if (entry == null) entry = ring.firstEntry();
            return entry.getValue();
        }

        private long hash(String key) {
            // Simple hash for demo
            long h = 0;
            for (char c : key.toCharArray()) {
                h = 31 * h + c;
            }
            return Math.abs(h);
        }
    }

    static void consistentHashingDemo() {
        System.out.println("\n=== 6. Consistent Hashing ===\n");

        System.out.println("""
              CONSISTENT HASHING:
              Düğüm eklenip çıkarıldığında minimum key yeniden dağılımı.
              
              Hash Ring:
                      ┌──── Node A
                  ┌───┴────┐
                 ╱          ╲
                │   RING     │  ← Key'ler saat yönünde
                │   0..2^32  │     ilk düğüme atanır
                 ╲          ╱
                  └───┬────┘
                      └──── Node B
              
              Virtual Nodes:
              → Her fiziksel düğüm birden fazla noktada temsil edilir
              → Daha dengeli dağılım sağlar
              """);

        ConsistentHash<String> ring = new ConsistentHash<>(150);
        ring.addNode("server-1");
        ring.addNode("server-2");
        ring.addNode("server-3");

        // Key distribution
        Map<String, Integer> distribution = new HashMap<>();
        for (int i = 0; i < 10000; i++) {
            String server = ring.getNode("key-" + i);
            distribution.merge(server, 1, Integer::sum);
        }

        System.out.println("  Distribution (10K keys, 3 nodes):");
        distribution.forEach((server, count) ->
                System.out.printf("  ├── %-15s %d keys (%.1f%%)%n", server, count, count / 100.0));

        // Node eklenmesi - minimal redistribution
        ring.addNode("server-4");
        Map<String, Integer> newDist = new HashMap<>();
        for (int i = 0; i < 10000; i++) {
            String server = ring.getNode("key-" + i);
            newDist.merge(server, 1, Integer::sum);
        }

        System.out.println("\n  After adding server-4:");
        newDist.forEach((server, count) ->
                System.out.printf("  ├── %-15s %d keys (%.1f%%)%n", server, count, count / 100.0));
    }

    // ========================================================================
    // 7. SPLIT BRAIN & LEADER ELECTION
    // ========================================================================
    static void splitBrainAndLeaderElection() {
        System.out.println("\n=== 7. Split Brain & Fencing ===\n");

        System.out.println("""
              SPLIT BRAIN:
              Network partition sonucu birden fazla leader oluşması.
              
              ┌─────────────┐   PARTITION   ┌─────────────┐
              │ Partition A  │      ║        │ Partition B  │
              │              │      ║        │              │
              │ Node1 (L)    │      ║        │ Node3 (L!)   │
              │ Node2        │      ║        │              │
              └─────────────┘      ║        └─────────────┘
              
              → İki leader = data inconsistency!
              
              ÇÖZÜMLER:
              1. QUORUM: Majority olmadan leader olamaz
                 (3 node → min 2 gerekli, 5 node → min 3)
              
              2. FENCING: Epoch/fence token ile eski leader'ı engelle
              
              3. STONITH: "Shoot The Other Node In The Head"
                 → Eski leader'ı zorla kapat
              
              4. ODD NUMBER NODES: Her zaman tek sayıda düğüm kullan
                 (3, 5, 7...) → majority her zaman belirlenebilir
              
              ────────────────────────────────────────────────────
              
              LEADER ELECTION PATTERNLERİ:
              ┌──────────────────┬──────────────────────────────────┐
              │ Bully Algorithm  │ En yüksek ID kazanır             │
              │ Ring Algorithm   │ Token ring üzerinde seçim         │
              │ Raft             │ Term-based, randomized timeout    │
              │ ZooKeeper        │ Ephemeral znodes ile seçim        │
              │ etcd             │ Lease-based leader election       │
              └──────────────────┴──────────────────────────────────┘
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   DISTRIBUTED SYSTEMS DEEP DIVE                     ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        capTheorem();
        consistencyModels();
        raftConsensusDemo();
        distributedLocks();
        vectorClocksDemo();
        consistentHashingDemo();
        splitBrainAndLeaderElection();
    }
}

