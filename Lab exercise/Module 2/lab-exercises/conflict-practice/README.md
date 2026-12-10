# Exercise 2 — Merge Conflict Practice

## Objective
Create a merge conflict by changing the same line on two branches, then resolve it safely.

## 1. Create a practice repository

Run in Git Bash:

```bash
mkdir git-conflict-practice
cd git-conflict-practice
git init
git branch -M main
echo "Student status: Registered" > student.txt
git add student.txt
git commit -m "Add initial student status"
```

## 2. Change the line on a feature branch

```bash
git switch -c feature/approved
echo "Student status: Approved" > student.txt
git add student.txt
git commit -m "Set student status to approved"
```

## 3. Change the same line on main

```bash
git switch main
echo "Student status: Pending" > student.txt
git add student.txt
git commit -m "Set student status to pending"
```

## 4. Merge and resolve

```bash
git merge feature/approved
```

Git should report a conflict. Open `student.txt` in VS Code. It will contain conflict markers similar to:

```text
<<<<<<< HEAD
Student status: Pending
=======
Student status: Approved
>>>>>>> feature/approved
```

For this exercise, choose the approved status. Replace the entire conflicted section with:

```text
Student status: Approved
```

Save the file. Ensure all conflict markers are removed. Then run:

```bash
git add student.txt
git commit -m "Resolve student status merge conflict"
git status
git log --oneline --graph --all
cat student.txt
```

Expected final file content:

```text
Student status: Approved
```

The exact conflict output and merge-commit behaviour may vary with Git configuration. The goal is to resolve the conflict, keep the intended final content, and finish with a clean working tree.
