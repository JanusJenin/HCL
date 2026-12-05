# Git Workflow – Assignment 3

The commands below are designed for PowerShell. Run them from the root of your local HCL repository.

## 1. Check the remote and update main

```powershell
git status
git remote -v
git switch main
git pull origin main
```

If the remote is not configured, add it:

```powershell
git remote add origin https://github.com/JanusJenin/HCL.git
```

## 2. Create a feature branch and commit a feature

```powershell
git switch -c feature/student-record-search
```

Open `Assignment/Assignment 3/code/StudentRecordApp.java` and add or improve a small feature. For example, add a method to display only students who passed.

```powershell
git add "Assignment/Assignment 3/code/StudentRecordApp.java"
git commit -m "Add passed student filter"
```

## 3. Merge the feature branch

```powershell
git switch main
git pull origin main
git merge --no-ff feature/student-record-search
git log --oneline --graph --decorate -10
```

## 4. Create a deliberate merge conflict

Start two branches from the same main commit:

```powershell
git switch main
git switch -c conflict/assignment-title-a
```

In `Assignment/Assignment 3/README.md`, change the first heading to:

```markdown
# Assignment 3 – Student Record Application (Branch A)
```

Commit the change:

```powershell
git add "Assignment/Assignment 3/README.md"
git commit -m "Change assignment heading on branch A"
```

Now create the second branch from the original main branch:

```powershell
git switch main
git switch -c conflict/assignment-title-b
```

Change the same first heading to:

```markdown
# Assignment 3 – Student Records (Branch B)
```

Commit it:

```powershell
git add "Assignment/Assignment 3/README.md"
git commit -m "Change assignment heading on branch B"
```

## 5. Resolve the merge conflict

Merge Branch A into Branch B:

```powershell
git merge conflict/assignment-title-a
```

Git will report a conflict because both branches changed the same heading. Open the README and look for markers similar to these:

```text
<<<<<<< HEAD
# Assignment 3 – Student Records (Branch B)
=======
# Assignment 3 – Student Record Application (Branch A)
>>>>>>> conflict/assignment-title-a
```

Choose the final heading and remove every conflict marker. For example:

```markdown
# Assignment 3 – Git Fundamentals and Collaboration
```

Save the file and finish the merge:

```powershell
git add "Assignment/Assignment 3/README.md"
git commit -m "Resolve assignment README merge conflict"
git log --oneline --graph --decorate -10
```

Merge the resolved branch into main:

```powershell
git switch main
git merge --no-ff conflict/assignment-title-b
```

## 6. Push and pull

```powershell
git push origin main
git pull origin main
```

## 7. Capture evidence

Run these commands and save the actual terminal output or screenshots in the output folder:

```powershell
git branch --all
git log --oneline --graph --decorate -15
git remote -v
git status
```

Also capture the conflict message before resolving it and the successful merge commit afterwards.

**Note:** This guide explains the workflow. The branch, merge-conflict and terminal screenshots must come from running the commands in your local Git clone. A written example is not evidence that those local commands have been executed.
