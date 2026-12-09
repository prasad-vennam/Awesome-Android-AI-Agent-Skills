---
name: agent-codebase-navigation
description: "Use when an agent must find the files relevant to a change and trace how a symbol, route, or data flow connects across modules, including its definitions, callers, dependencies, and tests."
category: ai-native
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@codebase-navigation"
    - "symbol-trace"
    - "call-graph"
    - "dependency-trace"
    - "find-tests"
---

# Agent Codebase Navigation 🔎

Find the code that matters by following references, not by guessing from names. Every hop in a trace should come from a search result or from a file you opened.

## ⚡ When to Use

- Locating where a behavior is implemented before changing it.
- Tracing a request or user action from its entry point to storage.
- Finding the tests that cover a file.

## 🏗️ Core Rules

### 1. Start at a Definition or an Entry Point

- Search for the exact name of the class, function, route, string resource, or error message.
- Anchor the search to the definition, for example `rg -n "class UserRepository\b"`, so it doesn't match every usage.

### 2. Follow References in Both Directions

- **Callers**: search for usages, for example `rg -n "UserRepository\b"`.
- **Callees**: open the definitions that the code under study calls.
- Stop when you reach the boundary of the question, such as a database write or an external service.

### 3. Trust the Build Graph for Dependencies

- Module dependencies come from build files, not from import names.
- Check the module list and each module's dependencies before you state that one layer depends on another.

### 4. Find the Tests

- Search for the class name in the test source sets of the same module.
- A file with no tests is a finding to report. It isn't a reason to skip the file.

### 5. Skip What Isn't Source

- Ignore build outputs, generated code, vendored dependencies, and lock files unless the task is about them.

### 6. Record the Trace

- Write the trace as a list: entry point, then each hop with its file and line, then the end point. Mark any hop you inferred from a name.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Choosing a file from its name alone. Confirm it by reading the definition.
- **Trap**: Stopping at the first match. Overloads, extension functions, and same-named symbols in other modules are common.
- **Trap**: Tracing through generated code as if a person wrote it.
- **Trap**: Reporting a dependency between modules without checking the build files.

## 🧪 Verification

- [ ] Each hop in the trace cites a file and line.
- [ ] Both callers and definitions were searched.
- [ ] Covering tests were found, or their absence is reported.

## 🔗 Related Resources

- [Agent Context Engineering](../agent-context-engineering/SKILL.md)
- [Agent Regression Analysis](../agent-regression-analysis/SKILL.md)
- [Android Repository Exploration](../android-repo-exploration/SKILL.md)
