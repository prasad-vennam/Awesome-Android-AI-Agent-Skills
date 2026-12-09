---
name: agent-context-engineering
description: "Use when an agent must work in a large codebase or a long session and should retrieve only the context the current step needs, instead of loading every file or relying on memory of earlier reads."
category: ai-native
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@context-engineering"
    - "context-budget"
    - "retrieval"
    - "working-notes"
    - "stale-context"
---

# Agent Context Engineering 🧠

Load what the current step needs, keep notes on what you learned, and re-read the source before you act on it. Context is limited, so spend it on evidence rather than volume.

## ⚡ When to Use

- The repository is too large to read in full.
- A session has run long, and earlier reads may be stale.
- Several subtasks compete for the same context budget.

## 🏗️ Core Rules

### 1. Start From the Task, Not the Tree

- Pull the symbols, error messages, routes, and file names out of the task. Search for them first.
- Use search (`rg`, file-name globs) before opening files. Read line ranges around the matches, not whole files, unless the file is small.

### 2. Keep a Working Note

- Record each fact as you find it: the file, the line, what it does, and what it depends on.
- Keep the note in a scratch file or in the plan, so it survives a context reset.
- Mark each entry as read from code or inferred from a name.

### 3. Re-read Before Editing

- Re-read the exact lines before an edit. Earlier reads go stale after other edits, merges, or generated-code changes.
- After an edit, confirm it by reading the lines again or by running the build.

### 4. Keep Command Output Short

- Use `head`, `grep`, or targeted queries, and keep only the lines that matter.
- For a large search, hand it to a sub-task and keep only the conclusion.

### 5. Prefer Authoritative Sources

- Trust the code and the build output over documentation or memory. When docs and code disagree, report the difference.
- For external APIs, check the current docs or the package version, not a recalled signature.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Reading the whole repository "to be safe." It fills the context with code that doesn't matter.
- **Trap**: Relying on a summary of a file that changed after it was summarized.
- **Trap**: Treating an inferred relationship as verified. Label it as inferred.
- **Trap**: Pasting large command output into the working context when a few lines answer the question.

## 🧪 Verification

- [ ] Every fact in the working note cites a file and line, or a command.
- [ ] Each file was re-read before it was edited.
- [ ] Inferred facts are marked as inferred.

## 🔗 Related Resources

- [Agent Codebase Navigation](../agent-codebase-navigation/SKILL.md)
- [Agent Task Planning](../agent-task-planning/SKILL.md)
- [Android Repository Exploration](../android-repo-exploration/SKILL.md)
