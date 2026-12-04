# Assignment 3 – Git Fundamentals and Collaboration

## Aim
Create a student record application and document the Git repository, branch, merge, conflict-resolution and remote workflow.

## Application
The source code is in `code/StudentRecordApp.java`. It uses a Java record to store student details, an `ArrayList` to maintain records, and `Optional` to handle a student search safely.

## Git tasks
The step-by-step commands for creating a feature branch, committing a feature, merging branches, producing and resolving a merge conflict, and pushing/pulling from GitHub are in [GIT-WORKFLOW.md](GIT-WORKFLOW.md).

## Java run commands
Run these commands from the `Assignment-3` folder using JDK 17 or later:

```powershell
javac -d out code/StudentRecordApp.java
java -cp out assignment3.StudentRecordApp
```

## Files
- `code/StudentRecordApp.java` – Java source code
- `output/sample-output.txt` – expected program output
- `.gitignore` – Java/Maven ignore rules
- `GIT-WORKFLOW.md` – Git workflow and conflict-resolution guide

## Submission evidence
After running the commands in `GIT-WORKFLOW.md`, save your actual terminal output or screenshots in the output folder. The included sample output is for the Java program; it is not a substitute for actual Git terminal evidence.
