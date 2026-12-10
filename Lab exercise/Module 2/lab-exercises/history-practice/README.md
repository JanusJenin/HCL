# Exercise 3 — Inspect Git History

## Objective
Read the commit history and understand how branches and commits are connected.

## Commands

Display a compact commit graph:

```bash
git log --oneline --graph
```

Display all branches and their labels:

```bash
git log --oneline --graph --all --decorate
```

Display the latest five commits:

```bash
git log --oneline -5
```

## What to observe

- Each line represents a commit.
- The short text after the commit ID is its commit message.
- Graph characters show how commit histories split or connect.
- Branch labels identify branch names pointing to commits.
- A merge commit can connect two lines of development.

## Practice task

1. Run these commands in your own Git repository.
2. Identify the latest commit and its message.
3. Find a feature branch label, if one exists.
4. Observe the graph after merging a branch.
5. Record your observations in your lab notes.

If your repository has only one commit or one branch, create a few practice commits and a feature branch first so the graph is easier to understand.
