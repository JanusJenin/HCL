package Dailytask.Day16;

import java.util.*;

import java.util.concurrent.*;

record Price(String supplier, double amount) {

}

public class PriceAggregator {

    private static Price fetch(String supplier, long delay, boolean fail) {

        try {
            Thread.sleep(delay);
        }
        catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted", e);
        }

        if(fail)throw new IllegalStateException(supplier+" is unavailable");

        return new Price(supplier, 1000+delay);

    }

    public static void main(String[] args)throws Exception {

        List<String> suppliers=List.of("Supplier-A", "Supplier-B", "Supplier-C");

        long start=System.nanoTime();

        for(String s:suppliers)System.out.println(fetch(s, 700, false));

        long sequential=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);

        ExecutorService pool=Executors.newFixedThreadPool(3);

        try {

            start=System.nanoTime();

            List<Future<Price>> tasks=suppliers.stream().map(s->pool.submit(()->fetch(s, 700, false))).toList();

            for(Future<Price> task:tasks)System.out.println("Future: "+task.get());

            long executor=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);

            start=System.nanoTime();

            CompletableFuture<Price> a=CompletableFuture.supplyAsync(()->fetch("Supplier-A", 700, false));

            CompletableFuture<Price> b=CompletableFuture.supplyAsync(()->fetch("Supplier-B", 900, false));

            CompletableFuture<Price> c=CompletableFuture.supplyAsync(()->fetch("Supplier-C", 800, true)).exceptionally(error-> {
                System.out.println("Handled: "+error.getMessage());return new Price("Supplier-C fallback", 0);
            }
            );

            CompletableFuture.allOf(a, b, c).join();

            System.out.println("CompletableFuture: "+List.of(a.join(), b.join(), c.join()));

            long async=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);

            System.out.println("Sequential: "+sequential+" ms");

            System.out.println("ExecutorService: "+executor+" ms");

            System.out.println("CompletableFuture: "+async+" ms");

        }
        finally {
            pool.shutdown();
        }

    }

}
