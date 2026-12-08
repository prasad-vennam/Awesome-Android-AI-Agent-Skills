# Security Policy

## Scope

This repository contains Markdown skill files and small Python and shell utilities. It has no runtime service and no stored user data.

Security reports are still useful for:

- A skill that recommends an insecure pattern (for example, storing secrets in plain text, disabling certificate validation, or exporting components without a permission).
- A script in `scripts/` or a workflow in `.github/` that could run unsafe commands or leak secrets.
- A skill that tells an AI agent to do something harmful or to skip security checks.

## Reporting a Vulnerability

Please **do not** open a public issue for a security problem.

Report it privately through GitHub's private vulnerability reporting:

1. Go to the repository's **Security** tab.
2. Choose **Report a vulnerability**.
3. Describe the problem, the file or skill affected, and steps to reproduce it.

If that option is not available, open a regular issue that says only "Security report: please contact me" and leave out the details.

## What to Expect

- Maintainers review reports on a best-effort basis.
- We will confirm whether the issue is valid, fix it or explain why no change is needed, and credit you in the changelog if you want.

## Supported Versions

Only the latest version on `main` is maintained.
