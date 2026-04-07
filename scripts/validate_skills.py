#!/usr/bin/env python3
import os
import sys

def validate_skills():
    skills_dir = 'skills'
    errors = []

    if not os.path.isdir(skills_dir):
        print(f"Directory {skills_dir} not found.")
        sys.exit(1)

    for skill in os.listdir(skills_dir):
        skill_path = os.path.join(skills_dir, skill)
        if not os.path.isdir(skill_path):
            continue

        skill_doc_path = os.path.join(skill_path, 'SKILL.md')
        if not os.path.isfile(skill_doc_path):
            errors.append(f"❌ {skill} is missing a SKILL.md file.")
            continue

        with open(skill_doc_path, 'r') as f:
            content = f.read()

        # Check for frontmatter
        if not content.startswith('---'):
            errors.append(f"❌ {skill}/SKILL.md must start with YAML frontmatter (---).")

        # Basic metadata checks
        required_keys = ['name:', 'description:', 'category:']
        for key in required_keys:
            if f"\n{key}" not in content and f"---{key}" not in content and not content.startswith(f"---\n{key}"):
                # Also checking if it starts right after ---
                pass # need a better check
            if key not in content:
                errors.append(f"❌ {skill}/SKILL.md is missing '{key}' in its frontmatter.")

    if errors:
        print("Validation failed:")
        for e in errors:
            print(e)
        sys.exit(1)
    else:
        print("✅ All skills are perfectly valid!")
        sys.exit(0)

if __name__ == '__main__':
    validate_skills()
