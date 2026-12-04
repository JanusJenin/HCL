# Day16 – ExecutorService, Future and CompletableFuture

**Main class:** `Dailytask.Day16.PriceAggregator`

## Run in Windows PowerShell

Open PowerShell in this day folder and run:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out Dailytask.Day16.PriceAggregator
```

The source files are under `src/main/java` and their folder paths match their Java package declarations. The `out` folder contains compiled classes and should not be committed.
