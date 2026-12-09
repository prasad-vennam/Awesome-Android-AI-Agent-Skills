---
name: agent-technical-documentation
description: "Use when an agent must write architecture or implementation documentation for a codebase, grounded in the code it has read, with file citations, explicit open questions, and no claims that the code does not support."
category: ai-native
risk: low
source: community
date_added: "2026-12-09"
metadata:
  triggers:
    - "@technical-documentation"
    - "architecture-doc"
    - "implementation-doc"
    - "design-note"
    - "doc-with-citations"
---

# Agent Technical Documentation 📚

Document what the code does, cite a source for each claim, and list what you could not confirm. Describe the system as it is, not as it was planned.

## ⚡ When to Use

- Writing an architecture overview for a new contributor.
- Documenting an implementation after it is built.
- Writing a design note for a change before review.

## 🏗️ Core Rules

### 1. Read Before Writing

- Read the entry points, the build files, and the code for each component you describe.
- Treat existing docs as leads. Where the docs and the code disagree, report the disagreement.

### 2. Cite Every Behavior Claim

- Put a file path, and a line or symbol, next to each claim about behavior.
- Don't describe a component you have not opened.

### 3. Use a Fixed Structure

1. Purpose and scope.
2. Components and their responsibilities.
3. Data flow for one representative path.
4. Decisions and their reasons, where they were recorded.
5. How to build, run, and test.
6. Open questions.

### 4. Draw Only Verified Dependencies

- A diagram shows only the dependencies you verified in the code or build files. Label the diagram with the commit or date it reflects.

### 5. Separate Current Behavior From Plans

- Put planned work in its own section, marked as planned and with its source.

### 6. Keep the Document Next to the Code

- Store the document in the repository, near the code it describes.
- State the commit or date it reflects, so readers can tell when it may be out of date.

## 📋 Output Template

```markdown
# <Component>: Technical Overview
Reflects: <commit or date>

## Purpose
## Components
| Component | Path | Responsibility |
## Data flow
## Decisions
## Build, run, and test
## Open questions
```

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: Describing a feature from its name. Read the code first.
- **Trap**: Documenting planned behavior as current behavior.
- **Trap**: Inventing performance, security, or uptime numbers. Report only measured values, and name the command that produced them.
- **Trap**: Leaving out open questions to make the document look finished.

## 🧪 Verification

- [ ] Each behavior claim has a file citation.
- [ ] Planned and current behavior are kept apart.
- [ ] Open questions are listed.
- [ ] The document states the commit or date it reflects.

## 🔗 Related Resources

- [Agent Codebase Navigation](../agent-codebase-navigation/SKILL.md)
- [Agent Context Engineering](../agent-context-engineering/SKILL.md)
- [Android Repository Exploration](../android-repo-exploration/SKILL.md)
