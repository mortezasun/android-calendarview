# Maven Central

Maven Central is **not configured**. JitPack is the active distribution channel and GitHub Releases
carry the runnable artifacts. This page records what enabling Central requires, so the work can
start without guessing.

## Why it is not a configuration toggle

The published coordinates use the `com.github.mortezasun` group:

```text
com.github.mortezasun.android-calendarview:library:3.1.1
```

Central verifies group ownership through a domain or a source-control namespace. A `com.github.*`
group is not a group a maintainer can verify for Central. Enabling Central therefore needs a
**new group** such as `io.github.mortezasun` (verified through the GitHub account) and a deliberate
migration; changing the group in place would break every existing consumer.

## Prerequisites

1. **Namespace verification.** Create/claim the `io.github.mortezasun` namespace in the Sonatype
   Central Portal (or the current Central publishing service) with the GitHub account that owns
   `mortezasun`.
2. **Signing key.** Generate a GPG key for release signing, publish the public key, and store the
   private key and passphrase only in repository secrets or the release environment. Never commit
   them or paste them into an issue.
3. **Portal credentials.** Store the Central Portal username/token (or the equivalent publishing
   token) in secrets. The publish job must be a separately approved workflow, not part of the
   pull-request verification.
4. **Publication metadata.** The root build already sets the POM name, description, URL, Apache-2.0
   license, developer and SCM. Central additionally validates the sources and javadoc/Kotlin docs
   artifacts and the checksums; the existing Dokka and sources tasks can supply them.
5. **Coordinate migration.** Publish the new group alongside JitPack for at least one minor release,
   announce the new coordinates, and keep the old ones resolving. Do not rename the modules or
   change the package names; only the Maven group changes.
6. **Verification.** Resolve the BOM and every module from a clean Maven/Gradle repository with no
   JitPack or `mavenLocal()` entry, then build the isolated consumers in `tools/consumer-check`
   against Central. Record the run; a successful upload is not a successful consumption test.

## What is intentionally absent

- No signing plugin, credentials, `mavenCentral()` publishing repository or release workflow step is
  committed. Adding them without keys would make local publication fail and would create a
  half-configured release path.
- The `Release` workflow publishes GitHub Release binaries only. It does not upload to JitPack or
  Central; JitPack builds tags on its own and Central would need its own approved job.
- The fallback, if namespace verification or signing keys cannot be obtained, is signed GitHub
  Release artifacts plus `SHA256SUMS` (which the release workflow already produces), not GitHub
  Packages. GitHub Packages requires authentication for consumers and adds friction for an
  open-source library.

The decision record is
[ADR 0003](decisions/0003-phase-3-distribution-and-hijri-method.md); this page narrows it to the
concrete external steps.
