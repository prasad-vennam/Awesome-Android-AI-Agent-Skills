#!/usr/bin/env node
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const { AGENTS, listSkillFolders, writeSkillIndex } = require('./agents');

const PACKAGE_ROOT = path.join(__dirname, '..');
const SKILLS_DIR = path.join(PACKAGE_ROOT, 'skills');
const AGENT_NAMES = Object.keys(AGENTS).join(', ');

const USAGE = `Usage:
  awesome-android-ai-agent-skills list
  awesome-android-ai-agent-skills install [--agent <name>] [--dir <path>] [--skill <name>]... [--force]
  awesome-android-ai-agent-skills --version

Options:
  --agent <name>  AI agent to install for: ${AGENT_NAMES} (default: claude)
  --dir <path>    Where to install skills (default: the agent's folder, e.g. .claude/skills for claude)
  --skill <name>  Install only this skill. Repeat the flag to install several.
  --force         Overwrite skills that already exist in the target directory`;

function listSkills() {
  return listSkillFolders(SKILLS_DIR);
}

function readValue(args, index, flag) {
  const value = args[index];
  if (value === undefined || value.startsWith('--')) {
    throw new Error(`${flag} needs a value`);
  }
  return value;
}

function parseArgs(args) {
  const options = { command: 'help', agent: 'claude', dir: null, skills: [], force: false, help: false, version: false };
  const positional = [];
  for (let i = 0; i < args.length; i++) {
    const arg = args[i];
    if (arg === '--agent') options.agent = readValue(args, ++i, arg);
    else if (arg === '--dir') options.dir = readValue(args, ++i, arg);
    else if (arg === '--skill') options.skills.push(readValue(args, ++i, arg));
    else if (arg === '--force') options.force = true;
    else if (arg === '--version' || arg === '-v') options.version = true;
    else if (arg === '--help' || arg === '-h') options.help = true;
    else positional.push(arg);
  }
  if (options.version) {
    options.command = 'version';
  } else if (!options.help && positional.length > 0) {
    options.command = positional[0];
  }
  return options;
}

function install(options) {
  if (!Object.hasOwn(AGENTS, options.agent)) {
    console.error(`Unknown agent: ${options.agent}. Supported agents: ${AGENT_NAMES}.`);
    return 1;
  }
  const agent = AGENTS[options.agent];

  const available = listSkills();
  const selected = options.skills.length > 0 ? options.skills : available;
  const unknown = selected.filter((name) => !available.includes(name));
  if (unknown.length > 0) {
    console.error(`Unknown skill: ${unknown.join(', ')}. Run "list" to see the available skills.`);
    return 1;
  }

  const target = path.resolve(process.cwd(), options.dir ?? agent.defaultDir);
  let installed = 0;
  for (const name of selected) {
    const dest = path.join(target, name);
    if (fs.existsSync(dest) && !options.force) {
      console.log(`Skipped ${name}: already installed (use --force to overwrite)`);
      continue;
    }
    fs.cpSync(path.join(SKILLS_DIR, name), dest, { recursive: true, force: true });
    installed++;
  }
  console.log(`Installed ${installed} of ${selected.length} skill(s) into ${target}`);
  if (agent.index) {
    console.log(`Updated ${writeSkillIndex(process.cwd(), target, agent.index)}`);
  }
  return 0;
}

function run(args) {
  const options = parseArgs(args);
  switch (options.command) {
    case 'list':
      console.log(listSkills().join('\n'));
      return 0;
    case 'install':
      return install(options);
    case 'version':
      console.log(require(path.join(PACKAGE_ROOT, 'package.json')).version);
      return 0;
    case 'help':
      console.log(USAGE);
      return 0;
    default:
      console.error(`Unknown command: ${options.command}\n\n${USAGE}`);
      return 1;
  }
}

if (require.main === module) {
  try {
    process.exitCode = run(process.argv.slice(2));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}

module.exports = { listSkills, run };
