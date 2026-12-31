package Dailytask.Day16;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

record Price(String supplier, double amount) {
}

public class PriceAggregator {

    private static Price fetchPrice(
            String supplier,
            long delay,
            boolean shouldFail
    ) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted", exception);
        }

        if (shouldFail) {
            throw new IllegalStateException(supplier + " is unavailable");
        }

        return new Price(supplier, 1000 + delay);
    }

    public static void main(String[] args) throws Exception {

        List<String> suppliers = List.of(
                "Supplier-A",
                "Supplier-B",
                "Supplier-C"
        );

        // 1. Fetch prices one by one
        long startTime = System.nanoTime();

        for (String supplier : suppliers) {
            System.out.println(fetchPrice(supplier, 700, false));
        }

        long sequentialTime = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            // 2. Fetch prices using ExecutorService and Future
            startTime = System.nanoTime();

            List<Future<Price>> tasks = suppliers.stream()
                    .map(supplier -> executor.submit(
                            () -> fetchPrice(supplier, 700, false)
                    ))
                    .toList();

            for (Future<Price> task : tasks) {
                System.out.println("Future: " + task.get());
            }

            long executorTime = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime
            );

            // 3. Fetch prices using CompletableFuture
            startTime = System.nanoTime();

            CompletableFuture<Price> supplierA =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier-A", 700, false)
                    );

            CompletableFuture<Price> supplierB =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier-B", 900, false)
                    );

            CompletableFuture<Price> supplierC =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice("Supplier-C", 800, true)
                    ).exceptionally(error -> {
                        System.out.println("Handled: " + error.getMessage());
                        return new Price("Supplier-C fallback", 0);
                    });

            CompletableFuture.allOf(
                    supplierA,
                    supplierB,
                    supplierC
            ).join();

            System.out.println(
                    "CompletableFuture: "
                            + List.of(
                                    supplierA.join(),
                                    supplierB.join(),
                                    supplierC.join()
                            )
            );

            long completableFutureTime = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime
            );

            // Display the execution time of each approach
            System.out.println("Sequential: " + sequentialTime + " ms");
            System.out.println("ExecutorService: " + executorTime + " ms");
            System.out.println(
                    "CompletableFuture: " + completableFutureTime + " ms"
            );

        } finally {
            executor.shutdown();
        }
    }
}
