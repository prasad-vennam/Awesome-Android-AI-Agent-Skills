#!/usr/bin/env python3
import os

def generate_skills_catalog():
    skills_dir = 'skills'
    output_file = 'SKILLS.md'
    
    content = "# 📚 Android Agent Skills Catalog\n\nThis is a complete catalog of all specialized Android Agent skills in this repository. AI Agents can use these references to adhere to specific architectures, patterns, and quality standards for Android Development.\n\n"
    
    content += "| Skill Name | Description | Category |\n"
    content += "|---|---|---|\n"
    
    for skill in sorted(os.listdir(skills_dir)):
        skill_path = os.path.join(skills_dir, skill)
        if not os.path.isdir(skill_path): continue
        if skill == "TEMPLATE": continue
            
        skill_doc = os.path.join(skill_path, 'SKILL.md')
        if os.path.isfile(skill_doc):
            desc = ""
            category = ""
            with open(skill_doc, 'r') as f:
                for line in f:
                    if line.startswith('description:'):
                        desc = line.split('description:', 1)[1].strip().strip('\'"')
                    elif line.startswith('category:'):
                        category = line.split('category:', 1)[1].strip().strip('\'"')
            
            content += f"| [{skill}](./skills/{skill}/SKILL.md) | {desc} | {category} |\n"
            
    with open(output_file, 'w') as f:
        f.write(content)
        
    print(f"✅ Generated {output_file} successfully!")

if __name__ == '__main__':
    generate_skills_catalog()
