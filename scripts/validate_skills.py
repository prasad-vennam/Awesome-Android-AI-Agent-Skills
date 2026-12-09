#!/usr/bin/env python3
# Validates every skills/<name>/SKILL.md. Standard library only, so it runs in CI without installing anything.
import datetime
import os
import re
import sys

from generate_social_preview import read_skill_count

CATEGORIES = {
    'accessibility', 'ai-native', 'architecture', 'core-android', 'cross-platform', 'development', 'devops',
    'hardware-form-factors', 'integrations', 'operations', 'performance', 'quality', 'security', 'testing', 'ui-ux',
}
RISKS = {'low', 'medium', 'high'}
REQUIRED_KEYS = ['name', 'description', 'category', 'risk', 'source', 'date_added', 'metadata']
NAME_PATTERN = re.compile(r'^[a-z0-9]+(-[a-z0-9]+)*$')
DESCRIPTION_MIN = 20
DESCRIPTION_MAX = 400
LINK_PATTERN = re.compile(r'\]\(([^)\s]*)\)')


def parse_scalar(text):
    if len(text) >= 2 and text[0] == text[-1] and text[0] in '"\'':
        return text[1:-1]
    return text


def parse_node(entries, pos, indent):
    # Parses the block that starts at entries[pos]. Each entry is (line number, indent, text).
    if entries[pos][2].startswith('- '):
        items = []
        while pos < len(entries) and entries[pos][1] == indent and entries[pos][2].startswith('- '):
            items.append(parse_scalar(entries[pos][2][2:].strip()))
            pos += 1
        return items, pos

    mapping = {}
    while pos < len(entries) and entries[pos][1] == indent:
        number, _, text = entries[pos]
        key, separator, value = text.partition(':')
        if not separator:
            raise ValueError(f"line {number}: expected 'key: value'")
        pos += 1
        if value.strip():
            mapping[key.strip()] = parse_scalar(value.strip())
        elif pos < len(entries) and entries[pos][1] > indent:
            mapping[key.strip()], pos = parse_node(entries, pos, entries[pos][1])
        else:
            mapping[key.strip()] = None
    return mapping, pos


def parse_front_matter(content):
    lines = content.splitlines()
    if not lines or lines[0].strip() != '---':
        raise ValueError('must start with YAML frontmatter (---)')
    try:
        end = lines.index('---', 1)
    except ValueError:
        raise ValueError('frontmatter is not closed with ---') from None

    entries = []
    for number, line in enumerate(lines[1:end], start=2):
        stripped = line.strip()
        if stripped and not stripped.startswith('#'):
            entries.append((number, len(line) - len(line.lstrip(' ')), stripped))
    if not entries:
        return {}
    fields, pos = parse_node(entries, 0, entries[0][1])
    if pos != len(entries):
        raise ValueError(f"line {entries[pos][0]}: unexpected indentation")
    return fields


def check_fields(folder, fields, errors):
    for key in REQUIRED_KEYS:
        if key not in fields:
            errors.append(f"missing '{key}'")

    name = fields.get('name')
    if name is not None:
        if not isinstance(name, str):
            errors.append("'name' must be a string")
        elif name != folder:
            errors.append(f"'name' is '{name}' but the folder is '{folder}'")
        elif not NAME_PATTERN.match(name):
            errors.append(f"'name' must be kebab-case, got '{name}'")

    description = fields.get('description')
    if description is not None:
        if not isinstance(description, str) or not description.strip():
            errors.append("'description' must be a non-empty string")
        else:
            if not description.startswith('Use when '):
                errors.append("'description' must start with 'Use when '")
            if not description.endswith('.'):
                errors.append("'description' must end with a period")
            if not DESCRIPTION_MIN <= len(description) <= DESCRIPTION_MAX:
                errors.append(
                    f"'description' must be {DESCRIPTION_MIN}-{DESCRIPTION_MAX} characters, got {len(description)}"
                )

    category = fields.get('category')
    if category is not None and category not in CATEGORIES:
        errors.append(f"'category' must be one of the values in CONTRIBUTING.md, got '{category}'")

    risk = fields.get('risk')
    if risk is not None and risk not in RISKS:
        errors.append(f"'risk' must be low, medium, or high, got '{risk}'")

    source = fields.get('source')
    if source is not None and source != 'community':
        errors.append(f"'source' must be 'community', got '{source}'")

    date_added = fields.get('date_added')
    if date_added is not None:
        try:
            if not re.match(r'^\d{4}-\d{2}-\d{2}$', str(date_added)):
                raise ValueError
            datetime.date.fromisoformat(date_added)
        except ValueError:
            errors.append(f"'date_added' must be a valid YYYY-MM-DD date, got '{date_added}'")

    metadata = fields.get('metadata')
    if metadata is not None and not isinstance(metadata, dict):
        errors.append("'metadata' must be a mapping")
        return
    triggers = (metadata or {}).get('triggers')
    if triggers is None:
        errors.append("missing 'metadata.triggers'")
    elif not isinstance(triggers, list) or not triggers:
        errors.append("'metadata.triggers' must be a non-empty list")
    else:
        seen = set()
        for trigger in triggers:
            if not isinstance(trigger, str) or not trigger.strip():
                errors.append("'metadata.triggers' entries must be non-empty strings")
            elif trigger != trigger.strip():
                errors.append(f"trigger '{trigger}' has leading or trailing whitespace")
            elif trigger in seen:
                errors.append(f"trigger '{trigger}' is listed twice")
            seen.add(trigger)


def check_links(skill_dir, content, errors):
    for target in LINK_PATTERN.findall(content):
        if re.match(r'^[a-z]+:', target) or target.startswith('#'):
            continue
        path = os.path.normpath(os.path.join(skill_dir, target.split('#', 1)[0]))
        if not target.split('#', 1)[0]:
            errors.append(f"empty link target '({target})'")
        elif not os.path.exists(path):
            errors.append(f"broken link to '{target}'")


def check_skill_count(checked, errors):
    # The README badge, the README matrix heading, and the social preview all state the count, so each must match the folders.
    with open('README.md', 'r', encoding='utf-8') as f:
        readme = f.read()
    counts = {
        'README badge': re.search(r'Skills-(\d+)-brightgreen', readme),
        'README matrix heading': re.search(r'We have \*\*(\d+) specialized skills', readme),
    }
    for label, match in counts.items():
        if match is None:
            errors.append(f"❌ {label} is missing from README.md.")
        elif int(match.group(1)) != checked:
            errors.append(f"❌ {label} says {match.group(1)} skills but there are {checked}. Run python3 scripts/generate_readme_matrix.py.")

    preview_count = read_skill_count(os.path.join('assets', 'social-preview.png'))
    if preview_count != checked:
        errors.append(f"❌ assets/social-preview.png shows {preview_count} skills but there are {checked}. Run python3 scripts/generate_readme_matrix.py.")


def validate_skills():
    skills_dir = 'skills'
    errors = []
    warnings = []
    trigger_owners = {}
    checked = 0

    if not os.path.isdir(skills_dir):
        print(f"Directory {skills_dir} not found.")
        sys.exit(1)

    for skill in sorted(os.listdir(skills_dir)):
        skill_path = os.path.join(skills_dir, skill)
        if not os.path.isdir(skill_path):
            continue

        skill_doc_path = os.path.join(skill_path, 'SKILL.md')
        if not os.path.isfile(skill_doc_path):
            errors.append(f"❌ {skill} is missing a SKILL.md file.")
            continue

        checked += 1
        with open(skill_doc_path, 'r', encoding='utf-8') as f:
            content = f.read()

        try:
            fields = parse_front_matter(content)
        except ValueError as error:
            errors.append(f"❌ {skill}/SKILL.md: {error}.")
            continue

        skill_errors = []
        check_fields(skill, fields, skill_errors)
        check_links(skill_path, content, skill_errors)
        errors.extend(f"❌ {skill}/SKILL.md: {message}." for message in skill_errors)

        triggers = (fields.get('metadata') or {}).get('triggers')
        if isinstance(triggers, list):
            for trigger in triggers:
                owner = trigger_owners.setdefault(trigger, skill)
                if owner != skill:
                    warnings.append(f"⚠️ trigger '{trigger}' in {skill}/SKILL.md is also used by {owner}/SKILL.md.")

    check_skill_count(checked, errors)

    for warning in warnings:
        print(warning)

    if errors:
        print("Validation failed:")
        for e in errors:
            print(e)
        sys.exit(1)
    else:
        print(f"✅ All {checked} skills are perfectly valid!")
        sys.exit(0)

if __name__ == '__main__':
    validate_skills()
