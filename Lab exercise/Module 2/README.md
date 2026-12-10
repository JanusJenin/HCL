# Module 2 — Version Control with Git

## Learning outcome
Track source-code changes, collaborate safely, and maintain a recoverable project history.

## 1. Core lecture notes

- A **repository** stores project files and their version history. `git init` creates a local repository; `git clone <repository-url>` copies an existing repository.
- The **working tree** contains the current project files and edits. The **staging area** contains selected changes prepared for the next commit. A **commit** records a snapshot in history.
- `git add <file>` stages changes; `git commit -m "message"` records them; `git push` sends local commits to a remote; `git pull` fetches and integrates remote changes.
- A `.gitignore` file excludes generated files, build folders, IDE settings, and local secrets from version control. It does not automatically untrack files already committed.
- **Branches** let work proceed independently. **Merge** combines histories; **rebase** replays commits on a new base and creates new commit identities.
- A **merge conflict** occurs when Git cannot automatically reconcile changes. Inspect conflict markers, choose the intended result, test it, stage the resolution, and complete the merge.
- SSH authentication uses a key pair. Keep the private key private and add only the public key to the hosting service. Never commit passwords, tokens, or private keys.

## 2. Common Git commands

| Command | Purpose |
|---|---|
| `git status` | Show working-tree and staging-area status. |
| `git add .` | Stage changes in the current directory and its subdirectories. |
| `git commit -m "message"` | Save staged changes in local history. |
| `git pull` | Fetch and integrate remote changes. |
| `git push` | Send local commits to a remote. |
| `git log --oneline --graph` | Display a compact commit history graph. |

## 3. Instructor demonstration — create and merge a feature branch

Run in Git Bash or a terminal with Git installed:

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

Replace `<repository-url>` with your own remote repository URL. If your default branch is named `master`, rename it before pushing with `git branch -M main`.

## 4. Student lab exercises

### Exercise 1 — .gitignore for Java Maven
Use [the Maven .gitignore file](lab-exercises/maven-project/.gitignore). Copy it to the root of a Java Maven project. It excludes `target/`, compiled `*.class` files, common IDE settings, logs, and local environment files. Run `git status` and confirm generated build files are ignored.

### Exercise 2 — Create and resolve a merge conflict
Follow [the conflict-practice instructions](lab-exercises/conflict-practice/README.md). Two branches change the same line. Merge one branch, inspect the conflict markers, choose the correct final content, remove the markers, test, stage, and commit the resolution.

### Exercise 3 — Inspect Git history
Follow [the history-practice instructions](lab-exercises/history-practice/README.md). Run:

```bash
git log --oneline --graph
git log --oneline --graph --all --decorate
```

Identify commit messages, branch labels, and how the graph represents the history.

## 5. Quick knowledge check — answers

**1. What is the difference between the working tree and staging area?**  
The working tree contains the current files and edits. The staging area contains the changes selected for the next commit.

**2. When would you use a branch?**  
Use a branch to develop a feature, fix a bug, or test an idea separately without directly changing the main branch.

**3. How does merge differ from rebase?**  
Merge combines branch histories and may create a merge commit. Rebase replays commits on a new base and creates new commit identities.

**4. Why must secrets never be committed?**  
Secrets such as passwords, tokens, and keys can be exposed and copied. Deleting them in a later commit does not erase them from earlier history. Revoke or rotate an exposed credential immediately.

## 6. Useful safety checks

Before committing, review changes:

```bash
git status
git diff
git diff --staged
```

Before pushing, check recent history and status:

```bash
git log --oneline -5
git status
```

If a secret is accidentally committed, revoke or rotate it immediately and follow your hosting provider's instructions for removing sensitive data from repository history.

## 7. Completion checklist

- [ ] Understand repository, working tree, staging area, and commits.
- [ ] Practise add, commit, pull, and push.
- [ ] Create and merge a feature branch.
- [ ] Add a Maven `.gitignore`.
- [ ] Resolve a merge conflict.
- [ ] Inspect history with `git log --oneline --graph`.
- [ ] Keep private keys and other secrets out of Git.
