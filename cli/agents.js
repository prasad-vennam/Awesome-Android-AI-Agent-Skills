'use strict';

const fs = require('node:fs');
const path = require('node:path');

const INDEX_START = '<!-- awesome-android-ai-agent-skills:start -->';
const INDEX_END = '<!-- awesome-android-ai-agent-skills:end -->';

function listSkillFolders(dir) {
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, { withFileTypes: true })
    .filter((entry) => entry.isDirectory() && fs.existsSync(path.join(dir, entry.name, 'SKILL.md')))
    .map((entry) => entry.name)
    .sort();
}

function readDescription(skillFile) {
  const line = fs.readFileSync(skillFile, 'utf8').split('\n').find((text) => text.startsWith('description:'));
  return line ? line.slice('description:'.length).trim().replace(/^["']|["']$/g, '') : '';
}

// Replaces the managed block when one exists. Otherwise appends it, so text the user wrote stays in place.
function upsertBlock(existing, block) {
  const start = existing.indexOf(INDEX_START);
  const end = existing.indexOf(INDEX_END);
  if (start !== -1 && end > start) {
    return existing.slice(0, start) + block + existing.slice(end + INDEX_END.length);
  }
  if (existing.trim() === '') return `${block}\n`;
  return `${existing.trimEnd()}\n\n${block}\n`;
}

// Indexes every skill in skillsDir, not only the ones from this run, so a later --skill install keeps earlier skills listed.
function writeSkillIndex(cwd, skillsDir, { file, header = '' }) {
  const entries = listSkillFolders(skillsDir).map((name) => {
    const file = path.join(skillsDir, name, 'SKILL.md');
    const link = path.relative(cwd, file).split(path.sep).join('/');
    return `### ${name}\n- **Scope**: ${readDescription(file)}\n- **File Path**: \`${link}\``;
  });
  const block = [
    INDEX_START,
    '## Android AI Agent Skills',
    '',
    'Before you implement a feature that matches a skill below, read its `SKILL.md` and follow its rules.',
    '',
    entries.join('\n\n'),
    INDEX_END,
  ].join('\n');

  const indexFile = path.join(cwd, file);
  const existing = fs.existsSync(indexFile) ? fs.readFileSync(indexFile, 'utf8') : '';
  fs.mkdirSync(path.dirname(indexFile), { recursive: true });
  const content = upsertBlock(existing, block);
  fs.writeFileSync(indexFile, existing.trim() === '' ? header + content : content);
  return file;
}

// Each adapter says where its skill folders go. index, when present, also tells the agent about them.
const AGENTS = {
  claude: {
    defaultDir: path.join('.claude', 'skills'),
  },
  copilot: {
    defaultDir: path.join('.github', 'skills'),
    index: { file: path.join('.github', 'copilot-instructions.md') },
  },
  cursor: {
    defaultDir: path.join('.cursor', 'skills'),
    index: {
      file: path.join('.cursor', 'rules', 'android-skills.mdc'),
      header: '---\ndescription: Android AI agent skills. Find the SKILL.md that matches the task before implementing it.\nalwaysApply: false\n---\n\n',
    },
  },
  antigravity: {
    defaultDir: path.join('.agents', 'skills'),
  },
  other: {
    defaultDir: path.join('.agents', 'skills'),
    index: { file: 'AGENTS.md' },
  },
};

module.exports = { AGENTS, listSkillFolders, writeSkillIndex };
