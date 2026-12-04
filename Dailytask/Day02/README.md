# Day02 – Arrays, loops, calculations and two-dimensional arrays

## Overview
Calculates monthly usage totals, average, minimum, maximum and grade, then prints a three-house matrix.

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
java -cp build Dailytask.Day2.MonthlyUsageAnalyser
```

Day 3 accepts interactive input. For runtime-dependent values (memory, dates, timings), see the notes in the output file.
