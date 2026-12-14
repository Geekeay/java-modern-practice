package com.ganesh.practice.fourInterface;
// ============================================================================
//  FunctionalInterfacesDemo.java
//  Brush-up file for Java 8 functional interfaces and the Java 8 Map methods.
//
//  How to run (Java 22 or later, e.g. your JDK 25):
//      java FunctionalInterfacesDemo.java
//  In IntelliJ: put it in src/main/java, add your package line at the top
//  (for example: package com.ganesh.practice;) and run main().
//
//  Every demo method stands on its own. Comment out calls in main() to run
//  only the part you want to revise.
//
//  Lines marked "DOES NOT COMPILE" are kept as comments on purpose: remove
//  the // to see the compiler error yourself.
//
//  The grid (two questions: how many inputs? what comes back?):
//
//                        gives back nothing   gives back a value    gives back yes/no
//      takes nothing     Runnable             Supplier<T>
//      takes one value   Consumer<T>          Function<T, R>        Predicate<T>
//      takes two values  BiConsumer<T, U>     BiFunction<T, U, R>   BiPredicate<T, U>
//
//  Book: Java Reference Claude, sections 5.9 to 5.19.
// ============================================================================

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FunctionalInterfacesDemo {

    // ------------------------------------------------------------------------
    // Dummy data: a small Order class and three orders used everywhere below.
    //   1001  Müller   100  NEW
    //   1002  Schmidt   50  NEW
    //   1003  Weber     20  CANCELLED
    // ------------------------------------------------------------------------
    static class Order {
        private final int id;
        private final String customer;
        private final int amount;
        private String status;

        Order(int id, String customer, int amount, String status) {
            this.id = id;
            this.customer = customer;
            this.amount = amount;
            this.status = status;
        }

        int getId()          { return id; }
        String getCustomer() { return customer; }
        int getAmount()      { return amount; }
        String getStatus()   { return status; }
        void markArchived()  { status = "ARCHIVED"; }

        // Full details of one order, e.g. "1003 (Weber, 20, CANCELLED)"
        String details() { return id + " (" + customer + ", " + amount + ", " + status + ")"; }

        // Lists of orders print as [1001, 1002, ...]
        @Override
        public String toString() { return String.valueOf(id); }
    }

    // Prints the orders a demo works with as a table, so the results are easy to follow.
    // String.format (Java 5): %-8s = text, left-aligned in 8 characters;
    //                          %6d  = number, right-aligned in 6 characters.
    static void printOrders(List<Order> orders) {
        String line = "+------+----------+--------+-----------+";
        System.out.println("Orders:");
        System.out.println(line);
        System.out.println("| Id   | Customer | Amount | Status    |");
        System.out.println(line);
        for (Order o : orders) {
            System.out.println(String.format("| %-4d | %-8s | %6d | %-9s |",
                    o.getId(), o.getCustomer(), o.getAmount(), o.getStatus()));
        }
        System.out.println(line);
        System.out.println();
    }

    static List<Order> sampleOrders() {
        List<Order> orders = new ArrayList<>();
        orders.add(new Order(1001, "Müller", 100, "NEW"));
        orders.add(new Order(1002, "Schmidt", 50, "NEW"));
        orders.add(new Order(1003, "Weber", 20, "CANCELLED"));
        return orders;
    }

    // A fake slow database call. dbCalls counts how often it really runs.
    static int dbCalls = 0;

    static String loadHeaderFromDatabase() {
        dbCalls++;
        System.out.println("    (database call #" + dbCalls + ")");
        return "=== End-of-day report ===";
    }

    static String loadAddressFromDatabase(String customer) {
        dbCalls++;
        System.out.println("    (database call #" + dbCalls + " for " + customer + ")");
        return customer + "-Strasse 1, Dortmund";
    }

    // Prints the demo's heading, its method(s), then "Why:" (the need it answers).
    static void title(String text, String method, String... why) {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println(text);
        System.out.println("------------------------------------------------------------");
        System.out.println("Method: " + method);
        for (int i = 0; i < why.length; i++) {
            System.out.println((i == 0 ? "Why: " : "     ") + why[i]);
        }
        System.out.println();
    }

    // ========================================================================
    // 1. Predicate<T>: takes one T, answers yes/no.   boolean test(T t)
    //    Book 6.1 to 6.4
    // ========================================================================
    static void demoPredicate() {
        title("1. Predicate<T>: one input, yes/no   [demoPredicate()]",
                "boolean test(T t)   | defaults: and, or, negate | static: Predicate.not (Java 11)",
                "Before Java 8, every filter needed its own method or its own interface",
                "(OrderFilter, CancelledFilter, ...). Predicate is one shared yes/no type:",
                "one filter method works for any condition, and conditions combine with and/or/negate.");
        List<Order> orders = sampleOrders();
        printOrders(orders);

        // Scenario: "is this order cancelled?"
        Predicate<Order> isCancelled = o -> o.getStatus().equals("CANCELLED");
        Predicate<Order> isBig = o -> o.getAmount() >= 50;

        System.out.println(orders.get(2).details() + "  cancelled?   " + isCancelled.test(orders.get(2)));   // true
        System.out.println(orders.get(1).details() + "  big (>= 50)? " + isBig.test(orders.get(1)));         // true
        System.out.println();

        // Scenario: one filter method, the condition is passed in (Strategy idea)
        System.out.println("big orders:            " + filter(orders, isBig));              // [1001, 1002]

        // Scenario: combining with the default methods and / or / negate
        System.out.println("big AND not cancelled: " + filter(orders, isBig.and(isCancelled.negate())));  // [1001, 1002]
        System.out.println("big OR cancelled:      " + filter(orders, isBig.or(isCancelled)));             // [1001, 1002, 1003]

        // Scenario: Predicate.not (Java 11), handy when passing a ready-made predicate
        System.out.println("not cancelled:         " + filter(orders, Predicate.not(isCancelled)));         // [1001, 1002]

        // Scenario: removeIf (Java 8, default method on Collection) takes a Predicate
        orders.removeIf(isCancelled);
        System.out.println("after removeIf:        " + orders);                                            // [1001, 1002]
    }

    // One filter method for every condition: the loop is written once.
    static List<Order> filter(List<Order> orders, Predicate<Order> condition) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (condition.test(o)) {
                result.add(o);
            }
        }
        return result;
    }

    // ========================================================================
    // 2. Function<T, R>: T goes in, R comes out.   R apply(T t)
    //    Book 5.10 and 1.6 (generic methods)
    // ========================================================================
    static void demoFunction() {
        title("2. Function<T, R>: one input, gives back a value   [demoFunction()]",
                "R apply(T t)   | defaults: andThen, compose | static: Function.identity (Part 3.3)",
                "Turning each element into something else (names, amounts, ids) needed one loop per job,",
                "and every library had its own converter (Guava Function, Spring Converter).",
                "Function is the one shared 'T in, R out' type, so one mapAll serves every job.");
        List<Order> orders = sampleOrders();
        printOrders(orders);

        // Read Function<Order, String> as "from Order to String". Result type last.
        Function<Order, String> toCustomer = o -> o.getCustomer();
        Function<Order, Integer> toAmount = o -> o.getAmount();     // int is boxed to Integer
        Function<Order, Integer> toId = o -> o.getId();

        System.out.println("toCustomer(" + orders.get(0).details() + ") -> " + toCustomer.apply(orders.get(0)));   // Müller
        System.out.println();

        // Scenario: one mapAll method for every job (T and R are filled in per call)
        List<String> names = mapAll(orders, toCustomer);
        List<Integer> amounts = mapAll(orders, toAmount);
        List<Integer> ids = mapAll(orders, toId);
        System.out.println("names:                 " + names);     // [Müller, Schmidt, Weber]
        System.out.println("amounts:               " + amounts);   // [100, 50, 20]
        System.out.println("ids:                   " + ids);       // [1001, 1002, 1003]
        System.out.println("amount * 2:            " + mapAll(orders, o -> o.getAmount() * 2));   // [200, 100, 40]

        // Scenario: mapAll never filters. A yes/no lambda gives one Boolean per order.
        // Here o -> o.getId() > 1001 is a Function<Order, Boolean>;
        // passed to removeIf, the same text would be a Predicate<Order>.
        System.out.println("id > 1001:             " + mapAll(orders, o -> o.getId() > 1001));   // [false, true, true]

        // TRAPS (DOES NOT COMPILE):
        // Function<Order, String> f1 = o -> o.getAmount();
        //     -> int cannot be converted to String (the Function promises a String)
        // Function<Order, String> f2 = o -> System.out.println(o);
        //     -> bad return type: println gives back nothing (that would be a Consumer)
    }

    // <T, R> before the return type DECLARES the placeholders for this one method.
    // Without it: "cannot find symbol: class T". The compiler fills T and R in at each call.
    static <T, R> List<R> mapAll(List<T> items, Function<T, R> f) {
        List<R> result = new ArrayList<>();
        for (T item : items) {
            result.add(f.apply(item));    // one result per item
        }
        return result;
    }

    // ========================================================================
    // 3. Supplier<T>: takes nothing, gives a T, only when get() is called.   T get()
    //    Book 5.11
    // ========================================================================
    static void demoSupplier() {
        title("3. Supplier<T>: no input, gives back a value on demand   [demoSupplier()]",
                "T get()",
                "Java evaluates every argument before the method runs, so an expensive value",
                "(a 2-second database call) was computed even when it was never used.",
                "A Supplier passes the recipe instead: the work runs only when get() is called.");

        // Scenario: the header is expensive; only load it if there are orders.
        // Creating the Supplier does NOT call the database. It stores the code.
        Supplier<String> header = () -> loadHeaderFromDatabase();

        dbCalls = 0;
        System.out.println("Empty day:");
        printReport(new ArrayList<>(), header);
        System.out.println("  database calls: " + dbCalls);    // 0

        dbCalls = 0;
        System.out.println("Normal day:");
        printReport(sampleOrders(), header);
        System.out.println("  database calls: " + dbCalls);    // 1

        // TRAP 2: work done BEFORE the lambda is already done.
        dbCalls = 0;
        System.out.println("Trap 2 (computed first, empty day):");
        String h = loadHeaderFromDatabase();                   // runs right here
        printReport(new ArrayList<>(), () -> h);
        System.out.println("  database calls: " + dbCalls);    // 1, wasted

        // Scenario: a recipe, not a cake. Every get() runs the code again -> a NEW list.
        Supplier<List<Order>> newList = () -> new ArrayList<>();
        List<Order> a = newList.get();
        List<Order> b = newList.get();
        a.add(sampleOrders().get(0));
        System.out.println("a == b: " + (a == b) + ", a.size() = " + a.size() + ", b.size() = " + b.size());   // false, 1, 0

        // Style: interface type + diamond inside the lambda
        Supplier<Map<String, Integer>> newMap = () -> new HashMap<>();
        System.out.println("newMap.get(): " + newMap.get());    // {}

        // TRAP (DOES NOT COMPILE):
        // Supplier<String> s = o -> o.getCustomer();
        //     -> incompatible parameter types in lambda expression: get() takes 0 parameters
        // printReport(orders, loadHeaderFromDatabase());
        //     -> a String is not a Supplier<String>
    }

    static void printReport(List<Order> orders, Supplier<String> header) {
        if (orders.isEmpty()) {
            return;                         // get() never called on empty days
        }
        String h = header.get();            // call get() ONCE, after the check (Trap 1)
        System.out.println("  " + h);
        for (Order o : orders) {
            System.out.println("  " + o.getId());
        }
        // TRAP 1: calling header.get() again here, or inside the loop, would repeat the database call.
    }

    // ========================================================================
    // 4. Consumer<T>: takes one T, gives back nothing.   void accept(T t)
    //    Book 5.12. List.forEach (default method on Iterable) takes a Consumer.
    // ========================================================================
    static void demoConsumer() {
        title("4. Consumer<T>: one input, gives back nothing   [demoConsumer()]",
                "void accept(T t)   | default: andThen   | used by: List.forEach (Iterable)",
                "The same loop was rewritten for every action (print, notify, archive), and each team",
                "wrote its own action interface. Consumer is the shared 'do something with it' type,",
                "and forEach writes the loop once.");
        List<Order> orders = sampleOrders();
        printOrders(orders);

        Consumer<Order> printId = o -> System.out.println("  " + o.details());
        printId.accept(orders.get(0));                          // 1001 (Müller, 100, NEW)

        // Scenario: forEach is the loop, the Consumer is what happens inside
        System.out.println("forEach:");
        orders.forEach(o -> System.out.println("  " + o.details()));

        // Scenario: three jobs in ONE pass (three forEach calls would be three passes)
        System.out.println("one pass, three jobs:");
        orders.forEach(o -> {
            System.out.println("  report " + o.getId());
            System.out.println("  notify " + o.getCustomer());
            o.markArchived();
        });
        System.out.println("status of 1001 now: " + orders.get(0).getStatus());   // ARCHIVED

        // TRAP 1 (DOES NOT COMPILE):
        // int total = 0;
        // orders.forEach(o -> total += o.getAmount());
        //     -> local variables referenced from a lambda must be final or effectively final
        // Use a plain loop for adding up:
        int total = 0;
        for (Order o : orders) {
            total += o.getAmount();
        }
        System.out.println("total with a loop: " + total);       // 170

        // TRAP 2: removing inside forEach throws ConcurrentModificationException
        try {
            orders.forEach(o -> {
                if (o.getAmount() < 30) {
                    orders.remove(o);
                }
            });
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("Trap 2: ConcurrentModificationException -> use removeIf instead");
        }

        // Void-compatible rule: a one-line body must be able to stand alone as a statement.
        Consumer<Order> ok = o -> o.getCustomer();      // compiles: method call, result thrown away
        // Consumer<Order> bad = o -> o.getAmount() * 2;   // DOES NOT COMPILE: plain calculation
    }

    // ========================================================================
    // 5. Runnable: takes nothing, gives back nothing.   void run()   (Java 1.0)
    //    Book 5.8 and 5.13
    // ========================================================================
    static void demoRunnable() throws InterruptedException {
        title("5. Runnable: no input, gives back nothing   [demoRunnable()]",
                "void run()   | used by: new Thread(runnable, name)",
                "The oldest one (Java 1.0): a job with no input and no result, such as the work",
                "for a thread. With lambdas it became one line instead of an anonymous class.");

        Runnable job = () -> System.out.println("  running on thread " + Thread.currentThread().getName());
        job.run();                                    // runs on the current thread (main)

        Thread worker = new Thread(job, "order-worker");
        worker.start();                               // start() runs it on the new thread
        worker.join();                                // join() waits for that thread to finish
    }

    // ========================================================================
    // 6. BiFunction<T, U, R>: T and U go in, R comes out.   R apply(T t, U u)
    //    Book 5.14
    // ========================================================================
    static void demoBiFunction() {
        title("6. BiFunction<T, U, R>: two inputs, gives back a value   [demoBiFunction()]",
                "R apply(T t, U u)   | default: andThen   | used by: Map.merge, Map.compute",
                "Some results need two inputs: the order AND that customer's discount.",
                "Function takes one; capturing a fixed value only works when it is the same for all.",
                "BiFunction takes both, so the second value can change per order.");
        List<Order> orders = sampleOrders();
        printOrders(orders);

        // Two parameters always need brackets. Result type is LAST.
        BiFunction<Order, Integer, Integer> discounted =
                (o, percent) -> o.getAmount() * (100 - percent) / 100;

        System.out.println(orders.get(0).details() + " at 10% -> " + discounted.apply(orders.get(0), 10));   // 90
        System.out.println(orders.get(1).details() + " at 50% -> " + discounted.apply(orders.get(1), 50));   // 25
        System.out.println();

        // Scenario: the second input changes per order (looked up per customer)
        Map<String, Integer> discountByCustomer = new HashMap<>();
        discountByCustomer.put("Müller", 10);
        discountByCustomer.put("Schmidt", 20);
        System.out.println("prices:               " + priceAll(orders, discountByCustomer, discounted));   // [90, 40, 20]

        discountByCustomer.put("Weber", 50);
        System.out.println("prices, Weber 50%:    " + priceAll(orders, discountByCustomer, discounted));   // [90, 40, 10]

        BiFunction<String, Integer, String> label = (s, i) -> s + ": " + i;
        System.out.println("label:                " + label.apply("Müller", 100));   // Müller: 100




        // TRAPS (DOES NOT COMPILE):
        // BiFunction<Order, Integer, Integer> f = o, percent -> 0;   -> brackets missing
        // BiFunction<Order, Integer> g = (o, p) -> 0;                -> needs 3 type arguments
        // mapAll(orders, discounted);                                -> a BiFunction is not a Function
    }

    static List<Integer> priceAll(List<Order> orders,
                                  Map<String, Integer> discountByCustomer,
                                  BiFunction<Order, Integer, Integer> rule) {
        List<Integer> result = new ArrayList<>();
        for (Order o : orders) {
            int percent = discountByCustomer.getOrDefault(o.getCustomer(), 0);   // 0 if none
            result.add(rule.apply(o, percent));
        }
        return result;
    }

    // ========================================================================
    // 7. BiConsumer<T, U>: two inputs, gives back nothing.   void accept(T t, U u)
    //    Book 5.18. Map.forEach takes a BiConsumer (key, value).
    // ========================================================================
    static void demoBiConsumer() {
        title("7. BiConsumer<T, U>: two inputs, gives back nothing   [demoBiConsumer()]",
                "void accept(T t, U u)   | default: andThen   | used by: Map.forEach",
                "A Map is not Iterable, so looping it needed entrySet(), Map.Entry, getKey() and getValue().",
                "Map.forEach with a BiConsumer hands you each key and value directly.");

        // totals per customer, as built with merge in section 9
        Map<String, Integer> totals = new HashMap<>();
        totals.put("Müller", 120);
        totals.put("Schmidt", 50);
        System.out.println("totals: " + totals);

        // Map is not Iterable; Map.forEach hands every key and value to the lambda.
        totals.forEach((customer, total) -> System.out.println("  " + customer + ": " + total));

        // Stored and reused
        BiConsumer<String, Integer> print = (c, t) -> System.out.println("  " + c + " -> " + t);
        print.accept("Müller", 120);

        // Order: HashMap has none guaranteed; TreeMap sorts by key.
        Map<String, Integer> sorted = new TreeMap<>();
        sorted.put("Weber", 30);
        sorted.put("Müller", 120);
        sorted.put("Schmidt", 50);
        System.out.println("TreeMap order:");
        sorted.forEach(print);                    // Müller, Schmidt, Weber

        // Remove entries with removeIf on entrySet(), never inside forEach
        sorted.entrySet().removeIf(e -> e.getValue() < 100);
        System.out.println("after removeIf on entrySet: " + sorted);   // {Müller=120}

        // TRAPS (DOES NOT COMPILE):
        // int sum = 0; totals.forEach((c, t) -> sum += t);       -> sum is not effectively final
        // BiConsumer<String, Integer> f = (c, t) -> c + ": " + t;
        //     -> lambda body is not compatible with a void functional interface
    }

    // ========================================================================
    // 8. BiPredicate<T, U>: two inputs, yes/no.   boolean test(T t, U u)
    //    Book 5.19
    // ========================================================================
    static void demoBiPredicate() {
        title("8. BiPredicate<T, U>: two inputs, yes/no   [demoBiPredicate()]",
                "boolean test(T t, U u)   | defaults: and, or, negate",
                "Some yes/no questions need two values: the order AND that customer's credit limit.",
                "Predicate takes one; BiPredicate takes both and still has and/or/negate.");
        List<Order> orders = sampleOrders();
        printOrders(orders);

        Map<String, Integer> limits = new HashMap<>();
        limits.put("Müller", 80);
        limits.put("Schmidt", 200);
        // Weber has no limit set -> 0 -> every order needs approval

        BiPredicate<Order, Integer> overLimit = (o, limit) -> o.getAmount() > limit;
        System.out.println("Limits: " + limits + " (Weber: none -> 0)");
        System.out.println(orders.get(0).details() + " over 80? " + overLimit.test(orders.get(0), 80));    // true
        System.out.println();

        System.out.println("needs approval:         " + needsApproval(orders, limits, overLimit));   // [1001, 1003]

        // Combining: and / or / negate need a BiPredicate with the SAME two inputs.
        // _ (Java 22) names the input this check does not need.
        BiPredicate<Order, Integer> notCancelled = (o, _) -> !o.getStatus().equals("CANCELLED");
        System.out.println("over limit, not cancel: " + needsApproval(orders, limits, overLimit.and(notCancelled)));  // [1001]
        System.out.println("within limit:           " + needsApproval(orders, limits, overLimit.negate()));       // [1002]

        BiPredicate<String, Integer> isMuellerAndBig = (s, i) -> "Müller".equals(s) && i >= 100;
        System.out.println("Müller and >= 100?      " + isMuellerAndBig.test("Müller", 100));    // true

        // TRAP (DOES NOT COMPILE): orders.removeIf(overLimit);
        //     -> removeIf passes ONE value; wrap it in a Predicate that supplies the second:
        orders.removeIf(o -> overLimit.test(o, limits.getOrDefault(o.getCustomer(), 0)));
        System.out.println("after wrapped removeIf: " + orders);    // [1002]
    }

    static List<Order> needsApproval(List<Order> orders,
                                     Map<String, Integer> limits,
                                     BiPredicate<Order, Integer> rule) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            int limit = limits.getOrDefault(o.getCustomer(), 0);
            if (rule.test(o, limit)) {
                result.add(o);
            }
        }
        return result;
    }

    // ========================================================================
    // 9. Map.merge(key, value, (old, new) -> ...)   takes a BiFunction
    //    Book 5.15
    //    key absent (or null) -> put(value), function NOT called
    //    key present          -> put(function.apply(old, value))
    //    function returns null -> key removed
    // ========================================================================
    static void demoMerge() {
        title("9. Map.merge: put if new, combine if present   [demoMerge()]",
                "V merge(K key, V value, BiFunction<V, V, V> remapping)   (Map default, Java 8)",
                "Totals or counts per key needed get, a null check and put each time;",
                "forgetting the null check crashed with NullPointerException.",
                "merge does 'put if new, combine with the old value if present' in one call.");
        List<Order> orders = sampleOrders();
        orders.add(new Order(1004, "Müller", 20, "NEW"));       // Müller now has two orders
        printOrders(orders);

        Map<String, Integer> totals = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        Map<String, Integer> largest = new HashMap<>();
        Map<String, String> ids = new HashMap<>();

        for (Order o : orders) {
            totals.merge(o.getCustomer(), o.getAmount(), (a, b) -> a + b);
            counts.merge(o.getCustomer(), 1, (a, b) -> a + b);
            largest.merge(o.getCustomer(), o.getAmount(), (a, b) -> a > b ? a : b);
            ids.merge(o.getCustomer(), String.valueOf(o.getId()), (a, b) -> a + ", " + b);   // old first
        }
        System.out.println("totals:  " + totals);    // Müller=120, Schmidt=50, Weber=20
        System.out.println("counts:  " + counts);    // Müller=2, Schmidt=1, Weber=1
        System.out.println("largest: " + largest);   // Müller=100, Schmidt=50, Weber=20
        System.out.println("ids:     " + ids);       // Müller="1001, 1004", ...

        // Parameter order matters for text: (old, new)
        Map<String, String> reversed = new HashMap<>();
        reversed.merge("Müller", "1001", (a, b) -> b + " | " + a);
        reversed.merge("Müller", "1003", (a, b) -> b + " | " + a);
        System.out.println("new first: " + reversed);   // {Müller=1003 | 1001}

        // TRAP: merge(key, null, ...) throws NullPointerException (the value must not be null).
    }

    // ========================================================================
    // 10. Map.computeIfAbsent(key, k -> ...)   takes a Function
    //     Book 5.16
    //     key present (non-null) -> returns it, function NOT called
    //     key absent (or null)   -> calls the function, puts and returns the result
    //     It returns the CURRENT value, so .add(o) can be chained.
    // ========================================================================
    static void demoComputeIfAbsent() {
        title("10. Map.computeIfAbsent: create once, then reuse   [demoComputeIfAbsent()]",
                "V computeIfAbsent(K key, Function<K, V> mapping)   (Map default, Java 8)",
                "Grouping needed get, a null check, a new list and a put; forgetting the put",
                "silently lost orders. computeIfAbsent creates the value only when the key is missing",
                "and returns it, so you can fill it straight away. It also works as a cache.");
        List<Order> orders = sampleOrders();
        orders.add(new Order(1004, "Müller", 20, "NEW"));
        printOrders(orders);

        // Scenario: group orders per customer
        Map<String, List<Order>> byCustomer = new HashMap<>();
        for (Order o : orders) {
            byCustomer.computeIfAbsent(o.getCustomer(), _ -> new ArrayList<>()).add(o);
        }
        System.out.println("grouped: " + byCustomer);   // Müller=[1001, 1004], Schmidt=[1002], Weber=[1003]

        // Scenario: a cache. The slow call runs once per key.
        dbCalls = 0;
        Map<String, String> addresses = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            addresses.computeIfAbsent("Weber", name -> loadAddressFromDatabase(name));
        }
        System.out.println("database calls for 3 lookups: " + dbCalls);   // 1

        // TRAP (DOES NOT COMPILE): the .add(o) inside the lambda returns boolean, not a List
        // byCustomer.computeIfAbsent(c, k -> new ArrayList<>().add(o));
    }

    // ========================================================================
    // 11. Map.putIfAbsent(key, value)   (ConcurrentMap Java 5, every Map Java 8)
    //     Book 5.17
    //     key absent (or null) -> puts value, returns null
    //     key present          -> no change, returns the existing value
    //     It returns the OLD value. The value argument is ALWAYS created first.
    // ========================================================================
    static void demoPutIfAbsent() {
        title("11. Map.putIfAbsent: first one wins, returns the old value   [demoPutIfAbsent()]",
                "V putIfAbsent(K key, V value)   (ConcurrentMap Java 5, every Map Java 8)",
                "For 'first one wins': store a value only if nothing is there yet, and learn from",
                "the return value whether you were first (a duplicate check).",
                "Not for getting a container: it returns the OLD value, null for a new key.");

        // Scenario: status updates. putIfAbsent never overwrites; put always does.
        Map<Integer, String> withPutIfAbsent = new HashMap<>();
        Map<Integer, String> withPut = new HashMap<>();
        String[] statuses = {"DRAFT", "INPROGRESS", "DONE"};
        for (String s : statuses) {
            String r1 = withPutIfAbsent.putIfAbsent(1001, s);
            String r2 = withPut.put(1001, s);
            System.out.println("pass " + s + ": putIfAbsent returns " + r1 + " " + withPutIfAbsent
                    + " | put returns " + r2 + " " + withPut);
        }
        // putIfAbsent: null, DRAFT, DRAFT -> map stays DRAFT
        // put:         null, DRAFT, INPROGRESS -> map ends DONE

        // Scenario: duplicate check (its original purpose)
        Map<Integer, String> processed = new HashMap<>();
        System.out.println("first 1002:  " + (processed.putIfAbsent(1002, "DONE") == null ? "process" : "skip"));
        System.out.println("second 1002: " + (processed.putIfAbsent(1002, "DONE") == null ? "process" : "skip"));

        // TRAP 1: chaining .add on putIfAbsent crashes for a NEW key (it returns null)
        Map<String, List<Order>> byCustomer = new HashMap<>();
        try {
            byCustomer.putIfAbsent("Müller", new ArrayList<>()).add(sampleOrders().get(0));   // order 1001
        } catch (NullPointerException e) {
            System.out.println("Trap 1: NullPointerException, putIfAbsent returned null for a new key");
        }

        // TRAP 2: the argument is evaluated on EVERY call
        dbCalls = 0;
        Map<String, String> addresses = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            addresses.putIfAbsent("Weber", loadAddressFromDatabase("Weber"));
        }
        System.out.println("Trap 2: database calls for 3 putIfAbsent: " + dbCalls);   // 3 (computeIfAbsent: 1)

        // Edge case: a key mapped to null counts as absent (also for computeIfAbsent and merge)
        Map<Integer, String> withNull = new HashMap<>();
        withNull.put(1001, null);
        System.out.println("null value, putIfAbsent returns " + withNull.putIfAbsent(1001, "DRAFT")
                + " -> " + withNull);   // null -> {1001=DRAFT}
    }

    // ========================================================================
    public static void main(String[] args) throws InterruptedException {
        demoPredicate();
        demoFunction();
        demoSupplier();
        demoConsumer();
        demoRunnable();
        demoBiFunction();
        demoBiConsumer();
        demoBiPredicate();
        demoMerge();
        demoComputeIfAbsent();
        demoPutIfAbsent();
    }
}