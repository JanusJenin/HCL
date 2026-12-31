# Day01 – Project Review

## Task
Platform information and JVM runtime properties

## Implementation summary
Reads Java version, operating system, processor count and JVM heap-memory metrics.

## Review notes
**Implementation:** Reads JVM and operating-system properties using `System.getProperty` and `Runtime`.

**Concepts:** Runtime APIs, processor count and heap metrics.

**Review:** Printed values are machine/JVM-specific.

## Supporting files
Source files are in `code/`; a representative run is in `output/output.txt`.
