# Day16 – Concurrency with ExecutorService and CompletableFuture

## Overview
Compares sequential, Future and CompletableFuture execution and handles a failed supplier with a fallback.

## Contents
- `code/` – Java source files (package names match their directory paths).
- `output/output.txt` – representative console output for the main program.
- `PROJECT-REVIEW.md` – implementation summary and review notes.

## Requirements
- JDK 21 or later
- Windows PowerShell

## Compile and run
Open PowerShell in this day folder and run:

```powershell
javac -d build (Get-ChildItem .\code -Recurse -Filter *.java | ForEach-Object FullName)
java -cp build Dailytask.Day16.PriceAggregator
```

Day 3 accepts interactive input. For runtime-dependent values (memory, dates, timings), see the notes in the output file.
