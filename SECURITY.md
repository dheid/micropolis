# Security Policy

## Supported Versions

Only the latest released version of this project is supported with security updates.

## Reporting a Vulnerability

If you discover a security vulnerability, please **do not open a public issue**.
Instead, report it privately with
[GitHub private vulnerability reporting](https://github.com/dheid/micropolis/security/advisories/new) or by emailing
[mail@daniel-heid.de](mailto:mail@daniel-heid.de), with a description of the issue and steps to reproduce it.

You can expect an initial response within 14 days. If the vulnerability is
confirmed, a fix will be released as soon as possible and you will be credited
in the release notes, unless you prefer to remain anonymous.

## Verifying a download

`SHA256SUMS` on the release page lists the checksum of every file. Releases after 2.2.0 also carry a
[Sigstore](https://www.sigstore.dev) signature per file (`<file>.sigstore.json`) and SLSA build provenance
(`multiple.intoto.jsonl`), which show that the file was built by this repository's release workflow.

Check the signature with [cosign](https://docs.sigstore.dev/cosign/system_config/installation/) 3 or newer, with
the file and its `.sigstore.json` in the current directory:

```bash
cosign verify-blob --bundle <file>.sigstore.json \
  --certificate-identity https://github.com/dheid/micropolis/.github/workflows/package.yml@refs/heads/main \
  --certificate-oidc-issuer https://token.actions.githubusercontent.com \
  <file>
```

Or check the provenance with the [GitHub CLI](https://cli.github.com):

```bash
gh attestation verify <file> --repo dheid/micropolis
```

## Software bill of materials

Each release has a [CycloneDX](https://cyclonedx.org) SBOM attached (`micropolis-<version>.cdx.json`) that lists the
libraries shipped in the JAR; build and test tools are not part of it. The native installers and portable archives
additionally bundle a Java runtime (the JDK release used by the release build), which the SBOM does not list.

## Automated security checks

- **Fuzzing** of the city file loader and of the playtest report folders with Jazzer (seeds replayed on every build)
- **CodeQL** code scanning (Java and GitHub Actions) on pushes and weekly, and on pull requests that change the
  analyzed sources or their build
- **Dependency review** blocks pull requests that add dependencies with known vulnerabilities
- **OSV-Scanner** weekly scan of the Gradle dependencies (the `gradle.lockfile`s) for known vulnerabilities
- **Dependabot** security and version updates, **secret scanning** with push protection
- **OpenSSF Scorecard** weekly supply-chain assessment

