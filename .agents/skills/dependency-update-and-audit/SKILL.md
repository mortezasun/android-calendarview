---
name: dependency-update-and-audit
description: >-
  End-to-end, stack-agnostic workflow to update all project dependencies,
  build all targets, run all tests, audit official and cached package
  changelogs for breaking changes or deprecations, cross-reference real
  codebase usage, apply only necessary adaptations, and produce a structured
  report. Use when the user asks to update packages/dependencies across any
  language or framework, validate the upgrade with build and tests, and check
  release notes or changelogs for required code changes.
---

# Dependency Update and Audit

Execute a repeatable, safe, stack-agnostic upgrade cycle: **discover → check
versions → update → build → test → audit changelogs → adapt used APIs →
report**.

For ecosystem-specific commands, manifest files, local cache locations, and
suppression patterns, consult [references/ecosystem-adapters.md](./references/ecosystem-adapters.md).

## Core Principles

1. **Respect release channels:** Update stable packages only to the latest
   stable release. Update packages already pinned to a prerelease only to a
   newer prerelease (or GA once published). Never silently jump a stable
   package to alpha/beta/preview/RC; list those separately as optional.
2. **Update lockstep families together:** Packages published from the same
   versioned suite (e.g., compiler, framework, ORM, telemetry, or test runner
   families) must stay aligned on compatible versions.
3. **Fail-fast reporting gates:** Report build errors *before* attempting
   tests. Report test failures clearly without modifying or weakening tests to
   make them pass.
4. **Verify resolution, not just manifests:** After updating and restoring,
   confirm resolved lockfiles or asset graphs contain zero stale references to
   the previous versions.
5. **Cross-check changelogs with local metadata:** Web search summaries can
   confuse version numbers or miss patch notes. Always verify against both
   upstream release notes/repositories and locally cached package metadata
   (e.g., `.nuspec`, `CHANGELOG.md`, `METADATA`, `package.json`).
6. **Adapt only what is actually used:** Never churn code for unused APIs.
   Never mask deprecations or breaking changes with warning suppressions.
7. **Keep the workspace clean:** Store temporary test logs/artifacts outside
   the repository. Never commit automatically unless explicitly requested, and
   honor any repository rules (such as roadmap or changelog sync before
   committing).

## Workflow

### Phase 1: Discover Project & Ecosystem(s)

1. Inspect the repository root to identify all ecosystems present (polyglot
   monorepos may have more than one).
2. Locate the single source of truth for dependency versions (central version
   catalog, manifest, or workspace config) plus lockfiles and solution/workspace
   descriptors.
3. Record installed SDK/runtime/toolchain versions, configured registries, and
   existing test runners (unit, integration, E2E).

### Phase 2: Check Latest Versions

1. Query the authoritative package registry API or native outdated-check CLI
   for every declared dependency.
2. Group results into three buckets:
   - **Applicable updates:** Newer version in the same release channel.
   - **Already current:** Includes prerelease-pinned packages with no newer
     version.
   - **Skipped (prerelease-only):** Stable packages whose only newer version
     is a prerelease.

### Phase 3: Update Dependencies

1. Apply all applicable updates to the central manifest/version file(s) only
   (avoid hardcoded duplicates in sub-projects).
2. Keep lockstep package families on matching versions.
3. Do not edit application code during this phase.

### Phase 4: Restore, Build & Verify Resolution

1. Restore/install dependencies and build **all** projects, packages, or
   targets in the workspace (not just the primary app).
2. Scan resolved lockfiles / asset manifests to confirm **0 stale references**
   to any replaced version.
3. **Gate:** If restore or build fails:
   - Stop before running tests.
   - Report the exact errors grouped by package/project and likely cause
     (restore conflict, dropped target framework, renamed/removed API,
     missing symbol).
   - Proceed to fixing only if the user explicitly requested automatic fixes.

### Phase 5: Run Full Test Suite

1. Run **all** test projects (unit, integration, and E2E). Use headless/CI
   settings for browser tests and sequential execution when tests may compete
   for fixed ports, files, or databases. Write logs/results (e.g., TRX, JUnit,
   JSON) to a temporary directory outside the repo.
2. **Distinguish toolchain gaps from code regressions:**
   - If E2E or runner tests fail solely because a bumped tool requires updated
     runtime assets (e.g., Playwright browser binaries, native drivers), note
     the exact missing asset, install the matching official version when safe,
     and re-run the affected suite.
3. **Gate:** Report every failing test with its exact error message, stack
   context, and classification (code regression vs. environment/toolchain).
   Never weaken or delete tests to make the suite pass.

### Phase 6: Collect & Audit Changelogs

Group updated packages into logical families (e.g., `OpenTelemetry.*`,
`Microsoft.CodeAnalysis.*`) and inspect each family for the exact version range
`<old> → <new>` (including inherited breaking changes when crossing minor/major
boundaries or checking the base minor release of a patch bump):

1. **Upstream sources:** Official release notes, GitHub Releases, or
   `CHANGELOG.md` / `RELEASENOTES.md` for every updated package family.
2. **Local package cache metadata:** Inspect downloaded package metadata on
   disk (`releaseNotes`, repository URL, commit SHA, bundled changelogs) to
   validate web findings and fill in missing details.
3. Extract and categorize:
   - **Breaking changes** (removed/renamed APIs, behavior changes, dropped
     target frameworks/runtimes, raised minimum transitive dependencies)
   - **Deprecations / obsolete APIs**
   - **Semantic/protocol/config changes** (e.g., telemetry attribute renames,
     query-string formatting, header handling, default timeouts/security rules)
   - **Security fixes & notable bug fixes**
   - **Maintainer migration notes** (informational long-term guidance)

If a package publishes no public changelog, explicitly state that and record
the repository URL / commit hash from its metadata—never fabricate release
notes.

### Phase 7: Cross-Reference Usage & Apply Adaptations

1. Map every updated package family to the exact sub-projects/modules that
   reference it.
2. Search source files and build configs for:
   - Symbols, APIs, config keys, headers, or attributes mentioned in Phase 6
   - Warning suppressions masking obsolete/deprecated APIs (see
     [references/ecosystem-adapters.md](./references/ecosystem-adapters.md))
3. Classify each changelog item:
   - **Not affected:** Feature or API is unused in the codebase.
   - **Action required:** Active code, config, or test relies on a changed,
     removed, or deprecated behavior/API.
   - **Informational:** No code change required (e.g., external dashboard
     query impact, security hardening, or long-term migration recommendation).
4. Apply **minimal, idiomatic adaptations** only for **Action required** items.
5. If any code or config file changed:
   - Re-run Phase 4 (build) and Phase 5 (full or affected test suites) to
     verify zero regressions and zero new deprecation warnings.

### Phase 8: Final Report

Present a concise, structured report containing:

1. **Updated packages table:** `Package | Old | New`
2. **Unchanged / skipped summary:** Count of already-current packages (note
   prerelease-pinned ones) and list of stable packages skipped because only
   prereleases are newer.
3. **Build & resolution result:** Targets built, warnings/errors count, and
   stale-version verification result.
4. **Test results table:** `Suite / Project | Total | Passed | Failed | Skipped | Duration`,
   plus any toolchain asset updates performed during the run.
5. **Changelog & impact matrix:** `Package Family | Update | Key Changelog Points (with links) | Impact on Project`
6. **Adaptations made:** Exact files updated (or explicitly state *"No code
   changes required"*).
7. **VCS status:** Output summary of changed files and note whether a commit
   was made (default: no commit).

## Guardrails

- Do **not** upgrade stable packages to prerelease versions unless requested.
- Do **not** suppress deprecation/obsolete warnings to silence issues.
- Do **not** edit or relax failing tests to hide regressions.
- Do **not** fabricate changelog notes when none are published.
- Do **not** leave temporary test output or scripts inside the repository.
- Do **not** commit changes automatically unless explicitly instructed.
