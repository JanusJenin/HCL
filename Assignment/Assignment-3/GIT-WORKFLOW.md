# Git Workflow – Assignment 3

These commands are intended to be run from the root of the HCL repository. The assignment files are under `Assignment/Assignment-3`.

## 1. Check the repository and create a feature branch

```powershell
git status
git switch main
git pull origin main
git switch -c feature/student-record-search
```

Implement or improve the student search feature in:

`Assignment/Assignment-3/code/StudentRecordApp.java`

Then stage and commit the change:

```powershell
git add Assignment/Assignment-3/code/StudentRecordApp.java
git commit -m "Add student search feature"
```

## 2. Merge the feature branch

```powershell
git switch main
git pull origin main
git merge --no-ff feature/student-record-search
git log --oneline --graph --decorate -10
```

## 3. Create a deliberate merge conflict

Start both branches from the same main branch:

```powershell
git switch main
git switch -c conflict/student-name-a
```

Edit the same heading line in `Assignment/Assignment-3/README.md` to:

`# Assignment 3 – Student Record Application (Branch A)`

Commit it:

```powershell
git add Assignment/Assignment-3/README.md
git commit -m "Update assignment title from branch A"
```

Create the second branch from the original main branch, not from Branch A:

```powershell
git switch main
git switch -c conflict/student-name-b
```

Change that same heading line to:

`# Assignment 3 – Student Records (Branch B)`

Commit it:

```powershell
git add Assignment/Assignment-3/README.md
git commit -m "Update assignment title from branch B"
```

## 4. Resolve the conflict

Merge Branch A into Branch B:

```powershell
git merge conflict/student-name-a
```

Git will report a conflict in `Assignment/Assignment-3/README.md`. Open the file and look for conflict markers:

```text
<<<<<<< HEAD
# Assignment 3 – Student Records (Branch B)
=======
# Assignment 3 – Student Record Application (Branch A)
>>>>>>> conflict/student-name-a
```

Choose the final heading you want to keep and remove all three conflict-marker lines. For example:

```markdown
# Assignment 3 – Student Record Application
```

Save the file, then complete the merge:

```powershell
git add Assignment/Assignment-3/README.md
git commit -m "Resolve README merge conflict"
git log --oneline --graph --decorate -10
```

Merge the resolved branch into main:

```powershell
git switch main
git merge --no-ff conflict/student-name-b
```

## 5. Push and pull with the remote repository

Check that the remote is configured:

```powershell
git remote -v
```

If no remote named `origin` is listed, add your repository URL:

```powershell
git remote add origin https://github.com/JanusJenin/HCL.git
```

Push the merged work:

```powershell
git push origin main
```

Pull the latest changes:

```powershell
git pull origin main
```

## 6. Evidence to submit

Run the following and save the real terminal output or screenshots in this folder's `output` directory:

```powershell
git branch --all
git log --oneline --graph --decorate -15
git remote -v
git status
```

Also capture the merge-conflict message before resolving it and the successful merge commit afterwards.

**Important:** The commands above are a reproducible workflow guide. Run them in your local clone to create the actual branch history and terminal evidence required by the assignment.
