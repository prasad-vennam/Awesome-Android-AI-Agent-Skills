---
name: agent-verification-gates
description: "Use when an agent is about to report a change as complete, fixed, or passing, so that the claim is backed by named checks that were actually run and whose results are reported as they came out."
category: ai-native
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@verification-gates"
    - "definition-of-done"
    - "evidence-based-completion"
    - "check-results"
    - "no-unverified-claims"
---

# Agent Verification Gates ✅

Don't claim completion without evidence. Define the checks before the work, run them after the final change, and report what passed, what failed, and what did not run.

## ⚡ When to Use

- Before saying a task is done, fixed, or passing.
- Before opening a pull request or merging one.
- When a check was skipped or can't run in the current environment.

## 🏗️ Core Rules

### 1. Name the Gates Up Front

- Choose the checks that prove the change: a build, unit tests, lint, a reproduction that now passes, or a specific manual check.
- Write them into the plan before you edit anything.

### 2. Run the Gates After the Last Change

- A result from before the final edit doesn't count. Rerun the gates after any change.
- Run the exact command, not a similar one.

### 3. Report Results Verbatim

- Quote the pass or fail line, and the names of any failing tests.
- If a gate failed, the task isn't done. Say so first.

### 4. Separate Verified From Unverified

- Keep three lists: verified by running, verified by reading, and not verified. Give the reason for anything that wasn't run.

### 5. Never Hide a Failure

- Don't disable a test, suppress a lint rule, or weaken an assertion to reach green. If you must, say so and give the reason.

## 📋 Report Format

```text
Verified (ran):  <command> → <result line>
Verified (read): <claim> — <file:line>
Not verified:    <item> — <reason>
```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: "This should work." Run the check, or say it wasn't run.
- **Trap**: Reporting a pass from an earlier run, after more edits.
- **Trap**: Reporting a passing result while tests were skipped or excluded, without mentioning it.
- **Trap**: Suppressing a failing check to reach green.
- **Trap**: Calling a bug fixed when only the symptom went away. Confirm the original reproduction no longer fails.

## 🧪 Verification

- [ ] Gates were named before the change.
- [ ] Each result comes from a run after the final edit.
- [ ] Every failed or skipped gate is stated in the report.

## 🔗 Related Resources

- [Agent Task Planning](../agent-task-planning/SKILL.md)
- [Agent Regression Analysis](../agent-regression-analysis/SKILL.md)
- [Android Build Verification](../android-build-verification/SKILL.md)
- [Android Debugging Expert](../android-debugging-expert/SKILL.md)
