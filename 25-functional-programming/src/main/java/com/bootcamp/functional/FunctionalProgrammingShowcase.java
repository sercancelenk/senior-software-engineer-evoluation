package com.bootcamp.functional;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * ============================================================================
 * FUNCTIONAL PROGRAMMING IN JAVA - Senior Developer Bootcamp
 * ============================================================================
 *
 * Modern Java (17-21+) ile fonksiyonel programlama tekniklerini öğrenin.
 *
 * İÇİNDEKİLER:
 * 1. Pure Functions & Immutability
 * 2. Higher-Order Functions
 * 3. Function Composition
 * 4. Optional as Monad
 * 5. Sealed Classes & Pattern Matching (Java 17+)
 * 6. Records & Immutable Data
 * 7. Collectors & Custom Collectors
 * 8. Functional Error Handling (Either/Try pattern)
 * 9. Currying & Partial Application
 * 10. Lazy Evaluation
 * ============================================================================
 */
public class FunctionalProgrammingShowcase {

    // ========================================================================
    // 1. PURE FUNCTIONS & IMMUTABILITY
    // ========================================================================
    static void pureFunctionsAndImmutability() {
        System.out.println("=== 1. Pure Functions & Immutability ===\n");

        // ❌ Impure function - side effect var, dış state'e bağımlı
        // int counter = 0;
        // int impure() { return ++counter; } // Her çağrıda farklı sonuç!

        // ✅ Pure function - aynı input → her zaman aynı output
        Function<Integer, Integer> square = x -> x * x;
        System.out.println("  square(5) = " + square.apply(5)); // Her zaman 25
        System.out.println("  square(5) = " + square.apply(5)); // Her zaman 25

        // ✅ Immutable collection
        List<String> immutableList = List.of("a", "b", "c");
        // immutableList.add("d"); // UnsupportedOperationException!

        Map<String, Integer> immutableMap = Map.of("x", 1, "y", 2);
        System.out.println("  Immutable list: " + immutableList);
        System.out.println("  Immutable map: " + immutableMap);

        // ✅ Immutable transformation (yeni koleksiyon döndür)
        List<String> upper = immutableList.stream()
                .map(String::toUpperCase)
                .toList(); // Java 16+, unmodifiable list
        System.out.println("  Transformed (new list): " + upper);
        System.out.println("  Original unchanged: " + immutableList);
    }

    // ========================================================================
    // 2. HIGHER-ORDER FUNCTIONS
    // ========================================================================
    static void higherOrderFunctions() {
        System.out.println("\n=== 2. Higher-Order Functions ===\n");

        // Fonksiyon parametre olarak alan fonksiyon
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // filter: Predicate<T> alır
        List<Integer> evens = filter(numbers, n -> n % 2 == 0);
        System.out.println("  Evens: " + evens);

        // map: Function<T,R> alır
        List<String> strings = map(numbers, n -> "Item-" + n);
        System.out.println("  Mapped: " + strings.subList(0, 5) + "...");

        // reduce: BinaryOperator<T> alır
        int sum = reduce(numbers, 0, Integer::sum);
        System.out.println("  Sum: " + sum);

        // Fonksiyon döndüren fonksiyon (factory)
        Function<Integer, Predicate<Integer>> greaterThan = threshold ->
                n -> n > threshold;

        List<Integer> gt5 = filter(numbers, greaterThan.apply(5));
        System.out.println("  Greater than 5: " + gt5);

        // Method reference tipleri
        System.out.println("\n  Method Reference Types:");
        System.out.println("  ├── Static:    Integer::parseInt");
        System.out.println("  ├── Instance:  String::toUpperCase");
        System.out.println("  ├── Bound:     System.out::println");
        System.out.println("  └── Constructor: ArrayList::new");
    }

    static <T> List<T> filter(List<T> list, Predicate<T> predicate) {
        return list.stream().filter(predicate).toList();
    }

    static <T, R> List<R> map(List<T> list, Function<T, R> mapper) {
        return list.stream().map(mapper).toList();
    }

    static <T> T reduce(List<T> list, T identity, BinaryOperator<T> accumulator) {
        return list.stream().reduce(identity, accumulator);
    }

    // ========================================================================
    // 3. FUNCTION COMPOSITION
    // ========================================================================
    static void functionComposition() {
        System.out.println("\n=== 3. Function Composition ===\n");

        // compose: g.compose(f) → g(f(x)) — f önce çalışır
        Function<Integer, Integer> multiplyBy2 = x -> x * 2;
        Function<Integer, Integer> add10 = x -> x + 10;

        Function<Integer, Integer> multiplyThenAdd = add10.compose(multiplyBy2);
        System.out.println("  compose: (5*2)+10 = " + multiplyThenAdd.apply(5)); // 20

        // andThen: f.andThen(g) → g(f(x)) — f önce çalışır
        Function<Integer, Integer> addThenMultiply = add10.andThen(multiplyBy2);
        System.out.println("  andThen: (5+10)*2 = " + addThenMultiply.apply(5)); // 30

        // Pipeline pattern
        Function<String, String> pipeline = ((Function<String, String>) String::trim)
                .andThen(String::toLowerCase)
                .andThen(s -> s.replaceAll("\\s+", "-"))
                .andThen(s -> s.replaceAll("[^a-z0-9-]", ""));

        String slug = pipeline.apply("  Hello World! This is JAVA  ");
        System.out.println("  Pipeline (slugify): '" + slug + "'");

        // Predicate composition
        Predicate<Integer> isEven = n -> n % 2 == 0;
        Predicate<Integer> isPositive = n -> n > 0;
        Predicate<Integer> isEvenAndPositive = isEven.and(isPositive);
        Predicate<Integer> isEvenOrNegative = isEven.or(isPositive.negate());

        System.out.println("  4 even & positive: " + isEvenAndPositive.test(4));
        System.out.println("  -3 even or negative: " + isEvenOrNegative.test(-3));
    }

    // ========================================================================
    // 4. OPTIONAL AS MONAD
    // ========================================================================
    // Records for Optional monad demo (class-level to avoid local record ordering issues)
    record Address(String city, Optional<String> zipCode) {}
    record User(String name, Optional<Address> address) {}

    static void optionalAsMonad() {
        System.out.println("\n=== 4. Optional as Monad ===\n");

        // Optional chain (flatMap = monad bind)
        User user = new User("Ali", Optional.of(
                new Address("Istanbul", Optional.of("34000"))));

        // ✅ Monadic chaining - null check yok!
        String zip = Optional.of(user)
                .flatMap(User::address)
                .flatMap(Address::zipCode)
                .orElse("Unknown");
        System.out.println("  Zip code: " + zip);

        // ❌ Anti-pattern: Optional.get() kullanma!
        // ❌ Anti-pattern: Optional<List<T>> kullanma → boş list döndür
        // ❌ Anti-pattern: Optional field olarak kullanma

        // ✅ Optional best practices
        Optional<String> name = Optional.of("Java");

        // map vs flatMap
        Optional<Integer> nameLength = name.map(String::length);
        System.out.println("  name.map(length): " + nameLength);

        // or (Java 9+) - alternatif Optional
        Optional<String> result = Optional.<String>empty()
                .or(() -> Optional.of("fallback"));
        System.out.println("  empty.or(fallback): " + result);

        // ifPresentOrElse (Java 9+)
        name.ifPresentOrElse(
                n -> System.out.println("  Present: " + n),
                () -> System.out.println("  Empty!")
        );

        // stream() (Java 9+) - Optional → Stream
        long count = Optional.of("value").stream().count();
        System.out.println("  Optional.stream().count(): " + count);
    }

    // ========================================================================
    // 5. SEALED CLASSES & PATTERN MATCHING (Java 17-21)
    // ========================================================================

    // Sealed class - sadece izin verilen alt sınıflar extend edebilir
    sealed interface Shape permits Circle, Rectangle, Triangle {}
    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}

    // Sealed class ile ADT (Algebraic Data Type)
    sealed interface Result<T> permits Success, Failure {}
    record Success<T>(T value) implements Result<T> {}
    record Failure<T>(String error) implements Result<T> {}

    static void sealedClassesAndPatternMatching() {
        System.out.println("\n=== 5. Sealed Classes & Pattern Matching ===\n");

        // Pattern matching with switch (Java 21)
        List<Shape> shapes = List.of(
                new Circle(5),
                new Rectangle(4, 6),
                new Triangle(3, 8)
        );

        for (Shape shape : shapes) {
            String description = switch (shape) {
                case Circle c     -> String.format("Circle(r=%.1f) area=%.2f", c.radius(), Math.PI * c.radius() * c.radius());
                case Rectangle r  -> String.format("Rect(%.1fx%.1f) area=%.2f", r.width(), r.height(), r.width() * r.height());
                case Triangle t   -> String.format("Triangle(b=%.1f,h=%.1f) area=%.2f", t.base(), t.height(), 0.5 * t.base() * t.height());
            };
            System.out.println("  " + description);
        }

        // Guarded patterns (Java 21)
        Shape shape = new Circle(10);
        String size = switch (shape) {
            case Circle c when c.radius() > 10 -> "Large circle";
            case Circle c when c.radius() > 5  -> "Medium circle";
            case Circle c                       -> "Small circle";
            case Rectangle r when r.width() * r.height() > 50 -> "Large rect";
            default -> "Other shape";
        };
        System.out.println("  Guarded: " + size);

        // Result ADT kullanımı
        Result<Integer> success = divide(10, 3);
        Result<Integer> failure = divide(10, 0);

        System.out.println("  10/3 = " + unwrap(success));
        System.out.println("  10/0 = " + unwrap(failure));
    }

    static Result<Integer> divide(int a, int b) {
        if (b == 0) return new Failure<>("Division by zero");
        return new Success<>(a / b);
    }

    static <T> String unwrap(Result<T> result) {
        return switch (result) {
            case Success<T> s -> "Success: " + s.value();
            case Failure<T> f -> "Error: " + f.error();
        };
    }

    // ========================================================================
    // 6. CUSTOM COLLECTORS
    // ========================================================================
    static void customCollectors() {
        System.out.println("\n=== 6. Custom Collectors ===\n");

        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // Built-in collectors
        Map<Boolean, List<Integer>> partitioned = numbers.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0));
        System.out.println("  Partitioned: " + partitioned);

        Map<String, List<Integer>> grouped = numbers.stream()
                .collect(Collectors.groupingBy(n -> n <= 5 ? "low" : "high"));
        System.out.println("  Grouped: " + grouped);

        // teeing collector (Java 12+) - iki collector birden
        var stats = numbers.stream().collect(
                Collectors.teeing(
                        Collectors.summingInt(Integer::intValue),
                        Collectors.counting(),
                        (sum, count) -> "sum=" + sum + ", count=" + count + ", avg=" + (double) sum / count
                )
        );
        System.out.println("  Teeing: " + stats);

        // Custom collector - String birleştirme
        String csv = numbers.stream().collect(
                Collector.of(
                        StringBuilder::new,              // supplier
                        (sb, n) -> {                     // accumulator
                            if (!sb.isEmpty()) sb.append(",");
                            sb.append(n);
                        },
                        (sb1, sb2) -> {                  // combiner (parallel)
                            if (!sb1.isEmpty()) sb1.append(",");
                            sb1.append(sb2);
                            return sb1;
                        },
                        StringBuilder::toString          // finisher
                )
        );
        System.out.println("  Custom CSV: " + csv);
    }

    // ========================================================================
    // 7. FUNCTIONAL ERROR HANDLING (Either Pattern)
    // ========================================================================

    // Either monad - hata yönetimi exception olmadan
    sealed interface Either<L, R> {
        record Left<L, R>(L value) implements Either<L, R> {}
        record Right<L, R>(R value) implements Either<L, R> {}

        default <T> Either<L, T> map(Function<R, T> mapper) {
            return switch (this) {
                case Right<L, R> right -> new Right<>(mapper.apply(right.value()));
                case Left<L, R> left -> new Left<>(left.value());
            };
        }

        @SuppressWarnings("unchecked")
        default <T> Either<L, T> flatMap(Function<R, Either<L, T>> mapper) {
            return switch (this) {
                case Right<L, R> right -> mapper.apply(right.value());
                case Left<L, R> left -> (Either<L, T>) left;
            };
        }

        default R getOrElse(R defaultValue) {
            return switch (this) {
                case Right<L, R> right -> right.value();
                case Left<L, R> left -> defaultValue;
            };
        }
    }

    static void functionalErrorHandling() {
        System.out.println("\n=== 7. Functional Error Handling ===\n");

        // Either kullanımı
        Either<String, Integer> result = parseAge("25")
                .flatMap(age -> validateAge(age))
                .map(age -> age + 1); // Yaşı 1 artır

        System.out.println("  parseAge('25'): " + result);

        Either<String, Integer> error = parseAge("abc")
                .flatMap(age -> validateAge(age));
        System.out.println("  parseAge('abc'): " + error);

        Either<String, Integer> invalid = parseAge("-5")
                .flatMap(age -> validateAge(age));
        System.out.println("  parseAge('-5'): " + invalid);
    }

    static Either<String, Integer> parseAge(String input) {
        try {
            return new Either.Right<>(Integer.parseInt(input));
        } catch (NumberFormatException e) {
            return new Either.Left<>("'" + input + "' is not a number");
        }
    }

    static Either<String, Integer> validateAge(int age) {
        if (age < 0 || age > 150) return new Either.Left<>("Age " + age + " is invalid");
        return new Either.Right<>(age);
    }

    // ========================================================================
    // 8. CURRYING & PARTIAL APPLICATION
    // ========================================================================
    static void curryingAndPartialApplication() {
        System.out.println("\n=== 8. Currying & Partial Application ===\n");

        // Normal function: (a, b) -> result
        BiFunction<Integer, Integer, Integer> add = Integer::sum;
        System.out.println("  add(3, 4) = " + add.apply(3, 4));

        // Curried: a -> b -> result
        Function<Integer, Function<Integer, Integer>> curriedAdd =
                a -> b -> a + b;
        System.out.println("  curriedAdd(3)(4) = " + curriedAdd.apply(3).apply(4));

        // Partial application
        Function<Integer, Integer> add5 = curriedAdd.apply(5);
        System.out.println("  add5(3) = " + add5.apply(3));
        System.out.println("  add5(10) = " + add5.apply(10));

        // Practical: curried logger
        Function<String, Function<String, String>> logger =
                level -> message -> "[" + level + "] " + message;

        Function<String, String> errorLog = logger.apply("ERROR");
        Function<String, String> infoLog = logger.apply("INFO");

        System.out.println("  " + errorLog.apply("DB connection failed"));
        System.out.println("  " + infoLog.apply("Server started"));

        // Curried config
        Function<String, Function<Integer, Function<Boolean, String>>> config =
                host -> port -> ssl ->
                        String.format("jdbc:%s:%d?ssl=%s", host, port, ssl);

        var prodConfig = config.apply("prod-db.example.com").apply(5432).apply(true);
        var devConfig = config.apply("localhost").apply(5432).apply(false);
        System.out.println("  Prod: " + prodConfig);
        System.out.println("  Dev:  " + devConfig);
    }

    // ========================================================================
    // 9. LAZY EVALUATION
    // ========================================================================
    static void lazyEvaluation() {
        System.out.println("\n=== 9. Lazy Evaluation ===\n");

        // Lazy Supplier - değer ilk erişimde hesaplanır
        Supplier<String> expensiveOp = memoize(() -> {
            System.out.println("  [Computing expensive value...]");
            return "Computed at " + System.currentTimeMillis();
        });

        System.out.println("  Before first access - nothing computed yet");
        System.out.println("  First access:  " + expensiveOp.get());
        System.out.println("  Second access: " + expensiveOp.get()); // Cached!

        // Lazy stream - sadece ihtiyaç kadar hesapla
        System.out.println("\n  Lazy Stream (first 5 from infinite):");
        Stream.iterate(1, n -> n + 1)    // Sonsuz stream
                .filter(n -> n % 3 == 0)  // Lazy - ihtiyaç kadar filtrele
                .limit(5)                  // Sadece 5 tane al
                .forEach(n -> System.out.println("    " + n));

        // Lazy initialization pattern
        System.out.println("\n  Lazy Init Patterns:");
        System.out.println("  ├── Supplier<T> + memoize → thread-safe lazy value");
        System.out.println("  ├── Stream.iterate() → infinite lazy sequence");
        System.out.println("  └── Optional.or(() -> ...) → lazy alternative");
    }

    @SuppressWarnings("unchecked")
    static <T> Supplier<T> memoize(Supplier<T> supplier) {
        Object[] cache = {null};
        boolean[] computed = {false};
        return () -> {
            if (!computed[0]) {
                synchronized (cache) {
                    if (!computed[0]) {
                        cache[0] = supplier.get();
                        computed[0] = true;
                    }
                }
            }
            return (T) cache[0];
        };
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   FUNCTIONAL PROGRAMMING IN JAVA                    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        pureFunctionsAndImmutability();
        higherOrderFunctions();
        functionComposition();
        optionalAsMonad();
        sealedClassesAndPatternMatching();
        customCollectors();
        functionalErrorHandling();
        curryingAndPartialApplication();
        lazyEvaluation();
    }
}

