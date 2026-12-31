# Module 2 — Version Control with Git

## Learning outcome
Track code changes, collaborate safely, and maintain project history.

## Core notes
- A **repository** stores project files and version history. `git init` creates one; `git clone` copies an existing repository.
- The **working tree** contains your current files and edits. The **staging area** contains changes selected for the next commit.
- `git add` stages changes, `git commit` saves them, `git push` uploads commits, and `git pull` fetches and integrates remote changes.
- A **.gitignore** file excludes generated files, build folders, IDE settings, and local secrets.
- **Branches** let you work independently. **Merge** combines branch histories; **rebase** replays commits on a new base and changes commit identities.
- A **merge conflict** occurs when Git cannot combine changes automatically. Edit the file, remove conflict markers, test, stage, and commit the resolution.
- SSH uses a key pair. Keep the private key secret; add only the public key to GitHub. Never commit passwords, tokens, or keys.

## Instructor practical — create and merge a branch

```bash
git init student-app
cd student-app
echo "# Student App" > README.md
git add README.md
git commit -m "Add project README"
git switch -c feature/profile
echo "Student profile feature" > profile.txt
git add profile.txt
git commit -m "Add profile feature"
git switch main
git merge feature/profile
git remote add origin <repository-url>
git push -u origin main
```

Replace `<repository-url>` with your repository URL. If needed, rename the default branch with `git branch -M main`.

## Student lab exercises

### 1. Maven .gitignore
Use the `.gitignore` file in this folder. It excludes Maven build output, compiled Java files, IDE settings, logs, and local environment files.

### 2. Resolve a merge conflict
Create a repository and commit a file containing `Student status: Registered`. Create branch `feature/approved` and change the line to `Student status: Approved`; commit it. Switch to `main`, change the same line to `Student status: Pending`, and commit. Run:

```bash
git merge feature/approved
```

Open the conflicted file. Choose the final line `Student status: Approved`, remove all conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`), save, then run:

```bash
git add student.txt
git commit -m "Resolve merge conflict"
git status
```

### 3. View Git history

```bash
git log --oneline --graph
```

To include all branches:

```bash
git log --oneline --graph --all --decorate
```

Observe commit messages, branch labels, and how the graph connects commits.

## Knowledge check — answers

1. **Working tree vs staging area:** The working tree contains current edits; the staging area contains changes selected for the next commit.
2. **When use a branch?** To develop a feature, fix a bug, or experiment without directly changing the main branch.
3. **Merge vs rebase:** Merge combines histories and may create a merge commit. Rebase replays commits on a new base and creates new commit identities.
4. **Why never commit secrets?** Credentials can be exposed and copied. Deleting them later does not erase them from history. Revoke or rotate an exposed secret immediately.

## Useful checks

```bash
git status
git diff
git diff --staged
git log --oneline --graph
```
