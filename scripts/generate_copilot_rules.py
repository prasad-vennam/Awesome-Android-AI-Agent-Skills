import os

def generate_copilot_rules():
    skills_dir = 'skills'
    output_file = '.github/copilot-instructions.md'
    
    os.makedirs(os.path.dirname(output_file), exist_ok=True)
    
    content = "# Android AI Agent Skills\n\nYou are an expert Android developer. When the user asks you to implement a specific feature or pattern, you MUST refer to the local `skills/` directory for exact architectural guidelines and guardrails. Below is an index of locally available knowledge:\n\n"
    
    for skill in sorted(os.listdir(skills_dir)):
        skill_path = os.path.join(skills_dir, skill)
        if not os.path.isdir(skill_path): continue
        if skill == "TEMPLATE": continue
            
        skill_doc = os.path.join(skill_path, 'SKILL.md')
        if os.path.isfile(skill_doc):
            # Parse description from frontmatter
            desc = ""
            with open(skill_doc, 'r') as f:
                for line in f:
                    if line.startswith('description:'):
                        desc = line.split('description:', 1)[1].strip().strip('\'"')
                        break
            content += f"## {skill}\n- **Scope**: {desc}\n- **File Path**: `{skill_doc}`\n\n"
            
    content += "---\nAlways use `cat` or read the contents of these specific `SKILL.md` files BEFORE providing implementation details for related topics to ensure you adhere to our project's strict standards.\n"
    
    with open(output_file, 'w') as f:
        f.write(content)
        
    print(f"✅ Generated {output_file} successfully!")

if __name__ == '__main__':
    generate_copilot_rules()
