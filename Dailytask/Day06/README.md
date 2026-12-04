# Day06 – Exception handling, custom exceptions and order processing

**Main class:** `Dailytask.Day6.app.OrderProcessingApp`

## Run in Windows PowerShell

Open PowerShell in this day folder and run:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out Dailytask.Day6.app.OrderProcessingApp
```

The source files are under `src/main/java` and their folder paths match their Java package declarations. The `out` folder contains compiled classes and should not be committed.
