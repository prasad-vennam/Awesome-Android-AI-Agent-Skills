# Contributing to Awesome Android AI Agent Skills

First off, thanks for taking the time to contribute! 🎉 

The goal of this repository is to build a massive, community-driven collection of specialized Android development instructions that any AI agent can use. By contributing a skill, you are helping thousands of developers and AI agents build better Android apps faster.

## 🧠 Anatomy of a Skill
Every skill is stored in its own folder inside the `/skills` directory and **must** contain an instruction file named `SKILL.md`.

A high-quality skill answers the question: *What distinct set of rules or patterns does an AI need when performing a specific task?*

### The `SKILL.md` File
The `SKILL.md` file has two parts:
1. **The YAML Frontmatter**: This is read by the AI IDE (like Cursor or Windsurf) and helps it index and trigger the skill.
2. **The Markdown Body**: The specific instructions the agent will follow.

#### Example Frontmatter
```yaml
---
name: android-skill-name
description: "Use when doing X."
category: architecture
risk: low
source: community
date_added: "2024-01-01"
metadata:
  triggers:
    - "@skill-name"
    - "specific-topic"
---
```

## 🛠️ Step-by-Step Contribution Guide

1. **Check for duplicates**: Browse the [Skill Catalog](./SKILLS.md) to ensure your idea hasn't already been covered.
2. **Copy the template**: Duplicate the `TEMPLATE.md` file from `skills/TEMPLATE.md`.
3. **Create a new folder**: Inside `skills/`, make a new folder named appropriately (e.g., `android-bluetooth-expert`).
4. **Write the `SKILL.md` file**: Place your template into the folder and rename it to `SKILL.md`. Fill it out with high-quality instructions. Make sure to:
   * **Be Specific**: Vague instructions confuse agents. Instead of "Write clean code", say "Use a distinct StateFlow for the UI state and separate SharedFlow for one-off events".
   * **Add Guardrails**: Use explicit headers like "CRITICAL ANTI-HALLUCINATION GUARD" if the AI tends to make up APIs in this specific domain.
5. **Add visuals (Optional but loved)**: Add a `docs/` folder in your skill directory to include architecture diagrams or mockups. 
6. **Submit a Pull Request**: Submit your PR with a brief description of what the skill adds and why the patterns you've provided are standard.

## 🤝 Code of Conduct
Please be respectful and constructive in issues and reviews. Our goal is to build an inclusive community for Android and AI enthusiasts.
