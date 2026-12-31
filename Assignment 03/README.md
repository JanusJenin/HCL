# Assignment 3 – Git Fundamentals and Collaboration

## Aim

Create and maintain a student record application in a Git repository. Practise feature branches, commits, merges, conflict resolution, ignore rules and remote operations.

## Java application

`code/StudentRecordApp.java` stores student ID, name and marks in a Java record. It keeps records in an ArrayList, displays the records and uses Optional to handle a student search safely.

Run from this folder with JDK 17 or later:

```powershell
javac -d out code/StudentRecordApp.java
java -cp out assignment3.StudentRecordApp
```

The expected output is saved in [output/sample-output.txt](output/sample-output.txt).

## Git tasks

The complete command sequence is in [GIT-WORKFLOW.md](GIT-WORKFLOW.md). It covers:

1. Creating a feature branch and committing a feature.
2. Merging the feature branch into main.
3. Creating two branches that edit the same README heading.
4. Triggering a merge conflict and resolving it.
5. Checking the remote, pushing and pulling changes.

## Java/Maven ignore rules

The `.gitignore` file excludes compiled Java files, build folders, IDE settings, logs and temporary files.

## Submission evidence

Save your actual terminal output or screenshots in the `output` folder. Use the checklist in `output/git-evidence-checklist.txt` to confirm the required evidence. Do not treat the sample Java output as proof of the Git workflow.
