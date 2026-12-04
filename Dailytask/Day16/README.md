# Day 16 – Concurrency Essentials

**Topics:** ExecutorService, Callable/Future, CompletableFuture.supplyAsync(), allOf(), exceptionally() and timing comparisons.

**Run**
```bash
cd src/main/java
javac PriceAggregator.java
java PriceAggregator
```

Simulated I/O calls should generally finish faster when run concurrently. Timings vary by machine. One supplier intentionally fails and is handled with a fallback result.