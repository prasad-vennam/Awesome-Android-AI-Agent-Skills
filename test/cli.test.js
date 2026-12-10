'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

const { listSkills, run } = require('../cli');

test('CLI entrypoint is executable on POSIX systems', { skip: process.platform === 'win32' }, () => {
  assert.doesNotThrow(() => {
    fs.accessSync(path.join(__dirname, '..', 'cli', 'index.js'), fs.constants.X_OK);
  });
});

function withTempDir(fn) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'skills-test-'));
  try {
    fn(dir);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
}

function withTempProject(fn) {
  const previous = process.cwd();
  withTempDir((dir) => {
    process.chdir(dir);
    try {
      fn();
    } finally {
      process.chdir(previous);
    }
  });
}

test('lists skill folders that contain a SKILL.md and skips the template', () => {
  const skills = listSkills();
  assert.ok(skills.includes('android-coroutines-expert'));
  assert.ok(!skills.includes('TEMPLATE.md'));
  assert.deepEqual(skills, [...skills].sort());
});

test('installs a selected skill into the target directory', () => {
  withTempDir((target) => {
    assert.equal(run(['install', '--dir', target, '--skill', 'android-coroutines-expert']), 0);
    assert.ok(fs.existsSync(path.join(target, 'android-coroutines-expert', 'SKILL.md')));
  });
});

test('skips existing skills unless --force is given', () => {
  withTempDir((target) => {
    const marker = path.join(target, 'android-coroutines-expert', 'SKILL.md');
    run(['install', '--dir', target, '--skill', 'android-coroutines-expert']);
    fs.writeFileSync(marker, 'local edit');

    assert.equal(run(['install', '--dir', target, '--skill', 'android-coroutines-expert']), 0);
    assert.equal(fs.readFileSync(marker, 'utf8'), 'local edit');

    assert.equal(run(['install', '--dir', target, '--skill', 'android-coroutines-expert', '--force']), 0);
    assert.notEqual(fs.readFileSync(marker, 'utf8'), 'local edit');
  });
});

test('rejects an unknown skill name', () => {
  withTempDir((target) => {
    assert.equal(run(['install', '--dir', target, '--skill', 'android-does-not-exist']), 1);
    assert.deepEqual(fs.readdirSync(target), []);
  });
});

test('installs into .claude/skills by default', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--skill', 'android-coroutines-expert']), 0);
    assert.ok(fs.existsSync(path.join('.claude', 'skills', 'android-coroutines-expert', 'SKILL.md')));
    assert.ok(!fs.existsSync('.github'));
  });
});

test('copilot install writes skills to .github/skills and an index that lists them', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--agent', 'copilot', '--skill', 'android-coroutines-expert']), 0);
    assert.ok(fs.existsSync(path.join('.github', 'skills', 'android-coroutines-expert', 'SKILL.md')));

    const index = fs.readFileSync(path.join('.github', 'copilot-instructions.md'), 'utf8');
    assert.match(index, /<!-- awesome-android-ai-agent-skills:start -->/);
    assert.match(index, /### android-coroutines-expert/);
    assert.match(index, /\*\*File Path\*\*: `\.github\/skills\/android-coroutines-expert\/SKILL\.md`/);
  });
});

test('copilot index keeps user text and a single managed block across installs', () => {
  withTempProject(() => {
    fs.mkdirSync('.github');
    fs.writeFileSync(path.join('.github', 'copilot-instructions.md'), '# Project rules\n\nUse Kotlin.\n');

    run(['install', '--agent', 'copilot', '--skill', 'android-coroutines-expert']);
    run(['install', '--agent', 'copilot', '--skill', 'android-sensors']);

    const index = fs.readFileSync(path.join('.github', 'copilot-instructions.md'), 'utf8');
    assert.ok(index.startsWith('# Project rules\n\nUse Kotlin.\n\n<!-- awesome-android-ai-agent-skills:start -->'));
    assert.equal(index.split('<!-- awesome-android-ai-agent-skills:start -->').length - 1, 1);
    assert.match(index, /### android-coroutines-expert/);
    assert.match(index, /### android-sensors/);
  });
});

test('cursor install writes skills to .cursor/skills and a rule file that indexes them', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--agent', 'cursor', '--skill', 'android-sensors']), 0);
    assert.ok(fs.existsSync(path.join('.cursor', 'skills', 'android-sensors', 'SKILL.md')));

    const rule = fs.readFileSync(path.join('.cursor', 'rules', 'android-skills.mdc'), 'utf8');
    assert.ok(rule.startsWith('---\ndescription:'));
    assert.match(rule, /### android-sensors/);
  });
});

test('antigravity install copies skills to .agents/skills without writing an index', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--agent', 'antigravity', '--skill', 'android-sensors']), 0);
    assert.ok(fs.existsSync(path.join('.agents', 'skills', 'android-sensors', 'SKILL.md')));
    assert.ok(!fs.existsSync('AGENTS.md'));
  });
});

test('other install copies skills to .agents/skills and writes an AGENTS.md index', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--agent', 'other', '--skill', 'android-sensors']), 0);
    assert.ok(fs.existsSync(path.join('.agents', 'skills', 'android-sensors', 'SKILL.md')));

    const index = fs.readFileSync('AGENTS.md', 'utf8');
    assert.match(index, /<!-- awesome-android-ai-agent-skills:start -->/);
    assert.match(index, /### android-sensors/);
  });
});

test('rejects an unknown agent without writing anything', () => {
  withTempProject(() => {
    assert.equal(run(['install', '--agent', 'vim']), 1);
    assert.equal(run(['install', '--agent', 'constructor']), 1);
    assert.deepEqual(fs.readdirSync('.'), []);
  });
});

test('rejects an unknown command', () => {
  assert.equal(run(['frobnicate']), 1);
});
