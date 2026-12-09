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

#### Frontmatter Fields
- **`name`**: must match the folder name exactly (for example, `android-bluetooth-expert`). Android skills start with `android-`. Agent-engineering skills start with `agent-`.
- **`description`**: say when the agent should use the skill. Start with "Use when" so agents can match the skill by trigger.
- **`category`**: one of the values listed under Categories below.
- **`risk`**: `low`, `medium`, or `high`. Use `high` for skills that touch security, data loss, or billing.
- **`source`**: `community` for contributed skills.
- **`date_added`**: the date you add the skill, in quotes as `"YYYY-MM-DD"`.
- **`metadata.triggers`**: keywords and `@` handles that help the agent find the skill.

## 🏷️ Categories

Use one of these values for `category`:

`accessibility`, `ai-native`, `architecture`, `core-android`, `cross-platform`, `development`, `devops`, `hardware-form-factors`, `integrations`, `operations`, `performance`, `quality`, `security`, `testing`, `ui-ux`

Use `ai-native` for agent-engineering skills about how an AI agent works on code, such as planning, context, verification, and regression analysis. Name those skills with the `agent-` prefix. Skills about on-device AI features in an Android app, such as Gemini Nano or local RAG, also use `ai-native`, and keep the `android-` prefix.

If your skill does not fit any of them, open an issue to discuss a new category before you submit the pull request.


1. **Check for duplicates**: Browse the [Skill Catalog](./SKILLS.md) to ensure your idea hasn't already been covered.
2. **Copy the template**: Duplicate the `TEMPLATE.md` file from `skills/TEMPLATE.md`.
3. **Create a new folder**: Inside `skills/`, make a new folder named appropriately (e.g., `android-bluetooth-expert`).
4. **Write the `SKILL.md` file**: Place your template into the folder and rename it to `SKILL.md`. Fill it out with high-quality instructions. Make sure to:
   * **Be Specific**: Vague instructions confuse agents. Instead of "Write clean code", say "Use a distinct StateFlow for the UI state and separate SharedFlow for one-off events".
   * **Add Guardrails**: Use explicit headers like "CRITICAL ANTI-HALLUCINATION GUARD" if the AI tends to make up APIs in this specific domain.
5. **Add visuals (Optional but loved)**: Add a `docs/` folder in your skill directory to include architecture diagrams or mockups. 
6. **Submit a Pull Request**: Submit your PR with a brief description of what the skill adds and why the patterns you've provided are standard. The PR template includes a checklist; fill it in.

## ✅ Before You Open a Pull Request

Run these from the repository root:

```bash
python3 scripts/validate_skills.py          # checks every SKILL.md: frontmatter, folder name, categories, description, triggers, and links
python3 scripts/generate_skills_catalog.py  # regenerates SKILLS.md from the skill front matter
python3 scripts/generate_copilot_rules.py   # regenerates .github/copilot-instructions.md
python3 scripts/generate_readme_matrix.py   # regenerates the skill count badge and the matrix in README.md, and re-renders the social preview if the count changed
npm test                                    # runs the CLI tests in test/cli.test.js
```

- The validator parses each `SKILL.md` frontmatter and fails on missing or mistyped fields, a `name` that differs from the folder name, a `category` or `risk` outside the allowed values, a `description` that does not start with "Use when", duplicate or padded triggers, and relative links to files that do not exist. It warns when two skills share a trigger. It also fails when the README badge, the README matrix heading, or the social preview (`assets/social-preview.png`) shows a skill count that does not match the `skills/` folders.
- The social preview is rendered by `scripts/generate_social_preview.py` and needs Pillow (`pip install pillow`) only when it re-renders. Its count is stored in the PNG, so the validator can check it without Pillow.
- Commit the regenerated `SKILLS.md`, `.github/copilot-instructions.md`, `README.md`, and `assets/social-preview.png` with your skill. The `skill_validation.yml` workflow runs the validator on every pull request to `main`.
- The matrix uses the first sentence of your `description`, so write that sentence to say when to use the skill.

## 🧰 For Maintainers

- Use [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) entries in `CHANGELOG.md` under `Unreleased` for every merged pull request that changes a skill, a script, or the repository layout.
- Report security problems and conduct issues through the processes in [SECURITY.md](./SECURITY.md) and [CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md).

## 🤝 Code of Conduct
This project follows the [Code of Conduct](./CODE_OF_CONDUCT.md). Please be respectful and constructive in issues and reviews. Our goal is to build an inclusive community for Android and AI enthusiasts.

