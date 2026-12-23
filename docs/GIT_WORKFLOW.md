# Git workflow

- `main`: stable code
- `develop`: active development
- `feature/<name>`: one feature each, merged into `develop`

Commit messages start with a type, for example `feat: add device compatibility checker`. Types used: `feat`, `fix`, `test`, `docs`, `chore`.

Do not force-push or overwrite existing work without the owner's approval.

## Never commit

This repository is public, so anything pushed can be seen and copied by anyone, even if it is deleted later.

- Keystore files, passwords, API secrets or access tokens
- `local.properties` or other machine-specific configuration
- Team members' personal details
