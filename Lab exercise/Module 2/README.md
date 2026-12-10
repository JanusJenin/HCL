# Module 2 — Version Control with Git

## Knowledge Test

**Instructions:** Answer the questions on your own without checking notes. Write your answers in your lab record. Run the practical tasks in a separate practice repository.

### Part A — Short-answer questions

1. What is Git, and why is it used?
2. Differentiate the working tree and the staging area.
3. What is the purpose of the `.gitignore` file?
4. What is a Git branch, and when would you create one?
5. Differentiate `git merge` and `git rebase`.

### Part B — Git commands

6. Write the Git commands to:
   - Initialize a repository named `student-app`.
   - Stage the `README.md` file.
   - Commit it with the message `Add README`.

7. Write the commands to create a branch named `feature/profile`, switch to it, and return to the `main` branch.

8. Which command would you use to view the commit history as a graph?

### Part C — Practical assessment

9. Create a Java Maven `.gitignore` file. Include entries to ignore the Maven `target/` folder, Java `*.class` files, IDE settings, and local secret files.

10. **Merge conflict task:** Create a repository with a file containing `Student status: Registered`. Create two branches and change that same line to different values. Merge the branches, resolve the conflict, and commit the final result. Write down the steps you followed.

### Part D — Situation-based questions

11. You edited a file but have not run `git add`. Which Git area contains your changes?

12. You accidentally committed an API key to a remote repository. Is deleting the key in a later commit enough? What should you do immediately?

13. Your teammate pushed new commits to the remote repository. Which command should you use to bring those changes into your local branch?

---

**Submission checklist**

- [ ] Answered all short-answer questions.
- [ ] Wrote the required Git commands.
- [ ] Created a Maven `.gitignore` file.
- [ ] Practised and resolved a merge conflict.
- [ ] Inspected the commit graph using Git log.
- [ ] Reviewed all answers before submission.

**Note:** This is a self-assessment. Try every question first; check your notes only after completing the test.
