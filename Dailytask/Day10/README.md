# Day 10 – Memory Management

**Topics:** Stack frames vs heap objects, reachability and garbage collection, memory pitfalls, StringBuilder, and Integer caching.

**Run**
```bash
cd src/main/java
javac MemoryManagementLab.java
java MemoryManagementLab
java -Xlog:gc MemoryManagementLab
```

Compare the two string-building timings. Wrapper identity is not numeric equality; use equals() or primitive values.

Optional trainer experiments may use -Xss256k for StackOverflowError and -Xmx64m for OutOfMemoryError. Run deliberate failure experiments separately because they terminate the process.