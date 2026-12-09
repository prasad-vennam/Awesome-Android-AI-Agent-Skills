#!/usr/bin/env python3
# Regenerates the "Available Skill Matrix" section of README.md from each skill's front matter.
import os
import re
import sys

from generate_social_preview import read_skill_count, render

TITLES = {
    'accessibility': 'Accessibility',
    'ai-native': 'AI-Native',
    'architecture': 'Architecture',
    'core-android': 'Core Android',
    'cross-platform': 'Cross-Platform',
    'development': 'Development',
    'devops': 'DevOps',
    'hardware-form-factors': 'Hardware & Form Factors',
    'integrations': 'Integrations',
    'operations': 'Operations',
    'performance': 'Performance',
    'quality': 'Quality',
    'security': 'Security',
    'testing': 'Testing',
    'ui-ux': 'UI & UX',
}

MAX_DESCRIPTION = 150


def short_description(description):
    sentence = re.split(r'(?<=[.!])\s', description, maxsplit=1)[0]
    if len(sentence) <= MAX_DESCRIPTION:
        return sentence
    return sentence[:MAX_DESCRIPTION].rsplit(' ', 1)[0].rstrip(',;:') + '…'


def read_front_matter(path):
    text = open(path, encoding='utf-8').read()
    match = re.match(r'---\n(.*?)\n---\n', text, re.S)
    fields = {}
    for line in match.group(1).splitlines():
        if ':' in line and not line.startswith(' '):
            key, value = line.split(':', 1)
            fields[key.strip()] = value.strip().strip('"\'')
    return fields


def main(root):
    readme_path = os.path.join(root, 'README.md')
    skills_dir = os.path.join(root, 'skills')

    by_category = {}
    count = 0
    for name in sorted(os.listdir(skills_dir)):
        doc = os.path.join(skills_dir, name, 'SKILL.md')
        if not os.path.isfile(doc):
            continue
        fields = read_front_matter(doc)
        category = fields['category']
        if category not in TITLES:
            sys.exit(f'Unmapped category {category!r} in {name}')
        summary = short_description(fields['description'])
        by_category.setdefault(category, []).append((name, summary.replace('|', '\\|')))
        count += 1

    section = f'## 🛠️ Available Skill Matrix\n\nWe have **{count} specialized skills** categorized by their role in the development lifecycle:\n\n'
    for category in TITLES:
        if category not in by_category:
            continue
        skills = by_category[category]
        section += f'<details>\n<summary><b>{TITLES[category]}</b> ({len(skills)})</summary>\n\n| Skill | Description |\n| :--- | :--- |\n'
        for name, desc in skills:
            section += f'| [{name}](skills/{name}/SKILL.md) | {desc} |\n'
        section += '\n</details>\n\n'
    section += '---\n\n'

    readme = open(readme_path, encoding='utf-8').read()
    start = readme.index('## 🛠️ Available Skill Matrix')
    end = readme.index('## 🤝 How to use with your AI Agent')
    readme = readme[:start] + section + readme[end:]
    readme = re.sub(r'Skills-\d+-brightgreen', f'Skills-{count}-brightgreen', readme)
    open(readme_path, 'w', encoding='utf-8').write(readme)
    print(f'Wrote {count} skills across {len(by_category)} categories')

    # Re-render the social preview only when its recorded count is stale, so Pillow is needed only then.
    if read_skill_count(os.path.join(root, 'assets', 'social-preview.png')) != count:
        render(root, count)
        print(f'Re-rendered assets/social-preview.png for {count} skills')


if __name__ == '__main__':
    main('.')
