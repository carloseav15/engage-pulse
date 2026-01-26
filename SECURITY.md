# Security Policy

## Responsible disclosure
If you discover a security issue, please report it privately and do not open a public issue.

## Security contact
- Email: security@example.com
- Include: description, steps to reproduce, affected versions, and any relevant logs

We will acknowledge receipt within 5 business days and provide a remediation plan or timeline.

## No secrets policy
Do not commit secrets or credentials to this repository. This includes API keys,
service account files, signing keys, and tokens.

### Where secrets should live
- Local development: `local.properties` or `~/.gradle/gradle.properties`
- CI: encrypted secrets in your CI provider
- Environment variables: preferred for ephemeral credentials

If you accidentally commit a secret, rotate it immediately and remove it from git history.
