# Day10 – Stack, heap, garbage collection and memory management

**Main class:** `Dailytask.Day10.MemoryManagementLab`

## Run in Windows PowerShell

Open PowerShell in this day folder and run:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out Dailytask.Day10.MemoryManagementLab
```

The source files are under `src/main/java` and their folder paths match their Java package declarations. The `out` folder contains compiled classes and should not be committed.
