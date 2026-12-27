# Security policy

This repository holds test code only and is not deployed anywhere.

- **Reporting:** if you find a secret, a vulnerable dependency or anything unsafe, please use GitHub's "Report a vulnerability" (Security tab) instead of a public issue.
- **Credentials:** the only logins in the repo are the practice-site login and the default admin login that the public nopCommerce demo prints on its own login page. Never commit real credentials; pass them as environment variables (see `io.github.logeshlodi.hybrid.config.Config`).
- **Test data:** Excel and other data files are public once committed. Use made-up values.
- **Dependencies:** Dependabot checks Maven and GitHub Actions weekly. CI runs with read-only repository permissions.
- **Supported version:** only the latest `master`.
