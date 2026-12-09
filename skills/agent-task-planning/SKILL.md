---
name: agent-task-planning
description: "Use when breaking a requirement into ordered milestones before implementing it, so that each milestone has an exit condition that can be verified."
category: ai-native
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@task-planning"
    - "milestones"
    - "exit-criteria"
    - "work-breakdown"
    - "plan-tracking"
---

# Agent Task Planning 🧭

Turn a requirement into a sequence of small milestones. Each milestone ends in a state you can verify, so progress is measured by evidence rather than by how much code was written.

## ⚡ When to Use

- A task spans several files, modules, or steps.
- The requirement has unknowns that must be checked before coding.
- A long task may be interrupted, handed off, or resumed later.

## 🏗️ Core Rules

### 1. Restate the Goal

- Write the goal in one or two sentences, and write the done condition in observable terms. For example: "the export button writes a CSV that opens in a spreadsheet."
- List what is out of scope.

### 2. Split Into Milestones

- Each milestone has three parts: the change, the exit condition, and the check that proves it (a command, a test, or an observation).
- Order milestones by dependency. Put the riskiest unknown first, so a wrong assumption fails early.
- Keep each milestone small enough to finish and review alone. If one milestone touches many files, split it.

### 3. Resolve Unknowns Before Coding

- If a question changes the design, put it to the user. Keep working on the parts that don't depend on the answer.
- Record each assumption explicitly, so it can be checked later.

### 4. Track and Update the Plan

- Mark a milestone done only after its check has run and passed.
- When reality differs from the plan, update the plan and say why. Don't change scope silently.
- Keep the plan in a file or the task tracker, so a later session can resume it.

### 5. Stop at the Right Points

- Pause when a milestone shows the plan is wrong, when a change alters public behavior, or when a destructive action is needed.

## 📋 Plan Format

```markdown
## Goal
## Out of scope
## Milestones
1. [ ] Name: change — exit condition — check command
## Assumptions
## Open questions
```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Milestones with no exit condition, such as "refactor the module." They can't be finished or checked.
- **Trap**: Doing the easy parts first when the risky unknown could invalidate them.
- **Trap**: Marking a milestone done before its check has run.
- **Trap**: Expanding scope mid-task without recording the change.

## 🧪 Verification

- [ ] Each milestone has an exit condition and a check.
- [ ] The riskiest unknown is addressed in the first milestones.
- [ ] Open questions are listed, not silently assumed.
- [ ] Each completed milestone is backed by the output of its check.

## 🔗 Related Resources

- [Agent Verification Gates](../agent-verification-gates/SKILL.md)
- [Agent Context Engineering](../agent-context-engineering/SKILL.md)
- [Android Feature Implementation](../android-feature-implementation/SKILL.md)
