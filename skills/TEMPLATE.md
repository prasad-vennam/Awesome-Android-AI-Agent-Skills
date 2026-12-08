---
name: android-short-name
description: "Briefly explain when the AI agent should use this skill (e.g., 'Use when setting up Bluetooth scanning...')"
category: "one-of-the-categories-in-CONTRIBUTING.md"
risk: low
source: community
date_added: "YYYY-MM-DD"
metadata:
  triggers:
    - "@trigger-name"
    - "keyword1"
    - "keyword2"
---

# Android [Skill Name] Excellence 🏗️

A brief overview of what this skill is meant to enforce or provide guidance on. This gives the AI context on the end-goal.

## ⚡ When to Use

- **Scenario 1**: When the user is scaffolding a...
- **Scenario 2**: When encountering an issue with...

## 🏗️ Core Rules / Pillars

### 1. [Specific Concept 1]

- **Pattern**: Describe the core architectural or implementation pattern for this concept.
- **Anti-Pattern**: Explicitly state what the AI should *not* do. (e.g., "NEVER use FlowCollector here...")
- **Implementation**:
  ```kotlin
  // Provide a short, explicit code snippet showing the CORRECT way.
  ```

### 2. [Specific Concept 2]

- **Dependency**: If the user needs specific libraries to pull this off, list them explicitly.
  - `androidx.some.library:library:1.0.0`
- **Guiderail**: "Always ensure that X is closed in `onCleared()`."

## 🚧 Critical Anti-Hallucination Guards

AI models sometimes invent APIs that don't exist. List the common traps.
- **Trap**: `SomeLibrary.doMagic()` doesn't exist. You MUST use `<this other verbose method>` instead.

## 🔗 Related Resources

- [Official Documentation link]()
- [Another relevant skill link](../android-another-skill/SKILL.md)
