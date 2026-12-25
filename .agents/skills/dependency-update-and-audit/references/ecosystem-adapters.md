# Ecosystem Adapters Reference

Use this reference during Phases 1, 2, 4, 5, 6, and 7 of
[SKILL.md](../SKILL.md) to select the right files, commands, cache paths, and
warning-suppression patterns for the target project's stack.

## Registry, Manifest, Build & Test Matrix

| Ecosystem | Manifest / Version Source | Outdated / Latest Check | Restore & Build | Test Command | Local Package Metadata Cache |
| --- | --- | --- | --- | --- | --- |
| **.NET / NuGet** | `Directory.Packages.props`, `*.csproj`, `*.slnx` / `*.sln` | Query `https://api.nuget.org/v3-flatcontainer/<id>/index.json` or `dotnet list <sln> package --outdated` | `dotnet build <sln> -v:minimal --nologo` (verify `obj/project.assets.json`) | `dotnet test <sln> --no-build -m:1 --results-directory <tmp> --logger trx` (`HEADED=0` for Playwright) | `~/.nuget/packages/<id>/<ver>/<id>.nuspec` |
| **Node.js / TypeScript** | `package.json` + `package-lock.json` / `pnpm-lock.yaml` / `yarn.lock` | `npm outdated` / `pnpm outdated` / `yarn outdated` | `npm install` + `npm run build` (or `pnpm`/`yarn` equivalents) | `npm test` / `pnpm test` / `npx playwright test` | `node_modules/<pkg>/package.json`, `CHANGELOG.md` |
| **Python** | `pyproject.toml`, `requirements*.txt`, `uv.lock` / `poetry.lock` | `pip list --outdated`, `uv lock --upgrade`, or PyPI JSON API | `uv sync` / `pip install -e .` + type/lint checks (`mypy`, `ruff`) | `pytest` (add `--junitxml=<tmp>/results.xml`) | `<venv>/lib/python*/site-packages/<pkg>-<ver>.dist-info/METADATA` |
| **Rust / Cargo** | `Cargo.toml`, `Cargo.lock` | `cargo outdated` or `crates.io` API | `cargo update` + `cargo build --workspace --all-targets` | `cargo test --workspace` | `$CARGO_HOME/registry/src/*/<crate>-<ver>/` (`Cargo.toml`, `CHANGELOG.md`) |
| **Go** | `go.mod`, `go.sum` | `go list -u -m all` | `go get -u ./...` (or targeted) + `go mod tidy` + `go build ./...` | `go test ./...` | `$(go env GOMODCACHE)/<module>@<ver>/` |
| **Java / Kotlin (Maven)** | `pom.xml` | `mvn versions:display-dependency-updates` | `mvn test-compile` / `mvn verify -DskipTests` | `mvn test` | `~/.m2/repository/<group>/<artifact>/<ver>/<artifact>-<ver>.pom` |
| **Java / Kotlin (Gradle)** | `build.gradle(.kts)`, `gradle/libs.versions.toml` | Gradle versions plugin / Maven Central API | `./gradlew assemble` (verify lockfiles if enabled) | `./gradlew test` | `~/.gradle/caches/modules-2/files-2.1/<group>/<artifact>/<ver>/` |

## Common E2E / Toolchain Asset Checks (Phase 5)

| Tool / Runner | Symptom of Version Bump | Official Update Command |
| --- | --- | --- |
| **Playwright (.NET)** | `Executable doesn't exist at .../ms-playwright/...` | `playwright.ps1 install chromium` (or `pwsh .../playwright.ps1 install`) |
| **Playwright (Node.js)** | Missing browser revision error | `npx playwright install` |
| **Playwright (Python)** | Missing browser revision error | `playwright install` |
| **Cypress** | Binary version mismatch | `npx cypress install` |
| **Selenium / WebDriver** | Driver/browser mismatch | Update driver manager or browser version matching the SDK |

## Cross-Stack Deprecation / Warning Suppression Patterns (Phase 7)

Search for these patterns to verify that obsolete/deprecated API warnings are
not silently hidden:

| Stack | Search Patterns |
| --- | --- |
| **.NET / C#** | `CS0618`, `CS0612`, `SYSLIB`, `[Obsolete`, `<NoWarn>` |
| **TypeScript / JS** | `@deprecated`, `eslint-disable`, `@ts-ignore`, `@ts-expect-error` |
| **Python** | `DeprecationWarning`, `PendingDeprecationWarning`, `warnings.filterwarnings`, `# noqa`, `type: ignore` |
| **Rust** | `#[allow(deprecated)]`, `#![allow(deprecated)]`, `#[deprecated` |
| **Go** | `Deprecated:`, `SA1019` (staticcheck) |
| **Java / Kotlin** | `@SuppressWarnings("deprecation")`, `@Deprecated`, `-Xlint:-deprecation` |

## Notes for Polyglot Monorepos

- Run Phases 2–5 per ecosystem independently, while keeping a single combined
  Phase 8 report grouped by ecosystem.
- Respect dependency pins driven by external constraints (e.g., runtime EOL,
  container base image, CI runner version, or peer-dependency ranges). Record
  any constrained packages in the **Unchanged / skipped** section of the final
  report with the reason they were held back.
