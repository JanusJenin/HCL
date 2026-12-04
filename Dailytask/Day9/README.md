# Day 9 – Generics

**Topics:** Generic Pair, bounded Box, bounded generic method, wildcards/PECS, and reusable CrudRepository<T,ID> with an InMemoryRepository.

- `? extends Number`: read values as Number.
- `? super Integer`: safely add Integer values.
- Optional is used for a lookup that may not find a record.

**Run**
```bash
cd src/main/java
javac GenericToolkit.java
java GenericToolkit
```

For CSV input, use try-with-resources (for example, Files.newBufferedReader) so the reader closes automatically. This construct also works with AutoCloseable.