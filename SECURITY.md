# Security Policy

## Supported Versions

Only the latest released version of this project is supported with security updates.

## Reporting a Vulnerability

If you discover a security vulnerability, please **do not open a public issue**.
Instead, report it privately by emailing [mail@daniel-heid.de](mailto:mail@daniel-heid.de)
with a description of the issue and steps to reproduce it.

You should expect an initial response within a few days. If the vulnerability is
confirmed, a fix will be released as soon as possible and you will be credited
in the release notes, unless you prefer to remain anonymous.

## Software bill of materials

Each release has a [CycloneDX](https://cyclonedx.org) SBOM attached (`micropolis-<version>.cdx.json`) that lists the
libraries shipped in the JAR; build and test tools are not part of it. The native installers and portable archives
additionally bundle a Java runtime (the JDK release used by the release build), which the SBOM does not list.

## Automated security checks

- **Fuzzing** of the city file loader with Jazzer (seed cities replayed on every build)
- **CodeQL** code scanning (Java and GitHub Actions) on pushes and weekly, and on pull requests that change the
  analyzed sources or their build
- **Dependency review** blocks pull requests that add dependencies with known vulnerabilities
- **OSV-Scanner** weekly scan of the Maven dependencies for known vulnerabilities
- **Dependabot** security and version updates, **secret scanning** with push protection
- **OpenSSF Scorecard** weekly supply-chain assessment

