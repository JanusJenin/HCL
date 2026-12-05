# Day16 – Project Review

## Task
Concurrency with ExecutorService and CompletableFuture

## Implementation summary
Compares sequential, Future and CompletableFuture execution and handles a failed supplier with a fallback.

## Review notes
**Implementation:** Compares sequential, ExecutorService and CompletableFuture supplier requests.

**Concepts:** ExecutorService, Future, CompletableFuture, allOf, join and exceptionally.

**Review:** Supplier C intentionally fails in the async example and uses a fallback. Timings vary by machine and scheduling.

## Supporting files
Source files are in `code/`; a representative run is in `output/output.txt`.
