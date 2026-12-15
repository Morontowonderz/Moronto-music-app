# Security policy

## Supported versions

Mornica is in internal testing. Security fixes are made on the `main` branch; there are no store releases yet.

## Reporting a vulnerability

Please **do not** open a public issue for a security problem.

Use GitHub's private reporting: open the repository's **Security** tab, choose **Report a vulnerability**, and describe the problem. Include the affected area, steps to reproduce, and the build or commit you tested.

We will acknowledge the report, investigate, and tell you the outcome. Please give us a reasonable time to fix the issue before you disclose it publicly.

## Scope notes

- The Android app is local-only: the release build must not request the `INTERNET` permission (CI enforces this).
- Never include real secrets, keys or personal data in a report or an issue.
