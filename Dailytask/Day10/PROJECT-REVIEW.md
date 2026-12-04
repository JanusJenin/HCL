# Day10 – Project Review

## Task
JVM memory management and String performance

## Implementation summary
Displays heap metrics, Integer cache identity and compares String concatenation with StringBuilder.

## Review notes
**Implementation:** Shows heap metrics, creates a 100,000-element list and compares String with StringBuilder.

**Concepts:** Heap, references, GC, Integer cache and string immutability.

**Review:** Heap and timing figures vary. Setting a reference to null does not force immediate garbage collection.

## Supporting files
Source files are in `code/`; a representative run is in `output/output.txt`.
