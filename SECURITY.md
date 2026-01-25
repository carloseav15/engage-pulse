# Security Policy

## Reporting a Vulnerability
If you discover a security issue, please report it privately.

- Email: security@example.com
- Please include a clear description, steps to reproduce, and any relevant logs.

We will acknowledge receipt within 5 business days and provide a remediation plan or timeline.

## Do Not Commit Secrets
Do not commit secrets or credentials to this repository. This includes API keys,
service account files, signing keys, and tokens.

### Where secrets should live
- Local development: `local.properties` or `~/.gradle/gradle.properties`
- CI: encrypted secrets in your CI provider
- Environment variables: preferred for ephemeral credentials

If you accidentally commit a secret, rotate it immediately and remove it from git history.
