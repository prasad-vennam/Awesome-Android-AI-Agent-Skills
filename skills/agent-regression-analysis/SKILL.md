---
name: agent-regression-analysis
description: "Use when an agent must identify what a code change could break, by finding its callers, public API changes, shared state, and the tests that cover the affected behavior, either before or after the change."
category: ai-native
risk: medium
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@regression-analysis"
    - "impact-analysis"
    - "blast-radius"
    - "git-bisect"
    - "characterization-test"
---

# Agent Regression Analysis 🔬

Before or after a change, find everything it could affect. Impact is a list of concrete callers and behaviors, not a feeling that the change is small.

## ⚡ When to Use

- Changing a function, class, route, or schema that several places use.
- Reviewing a change for side effects.
- A bug appeared after a change, and you need to find the change that caused it.

## 🏗️ Core Rules

### 1. Classify the Change

- **Internal**: behavior inside one function, with the same signature.
- **Public**: a signature, return type, route, schema, or serialized format changed.
- **Shared state**: a singleton, cache, preference key, or database table changed.

### 2. Enumerate the Callers

- Search for every reference to the changed symbol, including tests. Use the method in [Agent Codebase Navigation](../agent-codebase-navigation/SKILL.md).
- Also look for references that a symbol search misses: string-based routes, reflection, and serialized names.

### 3. Check Shared State and Persistence

- A changed serialized field, preference key, or database column can break data that already exists on users' devices. Plan a migration or a fallback.

### 4. Map Coverage

- For each affected behavior, name the test that covers it. Mark the ones with no test.
- Before changing behavior that has no test, write a characterization test that captures the current behavior.

### 5. Find the Introducing Change

- For a regression, identify the last good state and the first bad state.
- For a large range, use `git bisect`. Give it a reproducible check, for example `git bisect run <command>`, where exit code 0 means good.

### 6. Report by Risk

- List each impact with what changes, who calls it, its risk (low, medium, or high), and the check that covers it.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Judging impact by the size of the diff. A one-line change to a shared default can affect every caller.
- **Trap**: Missing string-based and reflection-based references.
- **Trap**: Changing a serialized name or a database column without a migration plan.
- **Trap**: Naming the last change as the cause without bisecting or reproducing it.

## 🧪 Verification

- [ ] Every caller of a changed public symbol is listed, or the search that was run is stated.
- [ ] Serialized and persisted changes have a migration or fallback.
- [ ] Each high-risk impact has a covering test, or the gap is stated.
- [ ] The cause of a regression is confirmed with a reproduction, not only by reading the diff.

## 🔗 Related Resources

- [Agent Codebase Navigation](../agent-codebase-navigation/SKILL.md)
- [Agent Verification Gates](../agent-verification-gates/SKILL.md)
- [Android Modernization](../android-modernization/SKILL.md)
