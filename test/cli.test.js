'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

const { listSkills, run } = require('../cli');

function withTempDir(fn) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'skills-test-'));
  try {
    fn(dir);
  } finally {
    fs.rmSync(dir, { recursive: true, force: true });
  }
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

test('rejects an unknown command', () => {
  assert.equal(run(['frobnicate']), 1);
});
