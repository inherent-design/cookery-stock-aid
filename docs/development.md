# Development

## Build

Install JDK 21, Python 3.11 or newer, and Git. The checked-in Wrapper uses Gradle 9.2.1 and verifies its distribution checksum. NeoForge ModDevGradle sets up the game toolchain. Dependencies download on the first build; use existing Gradle caches rather than copying another checkout or instance.

```sh
./gradlew --no-daemon check build
python3 tools/check_project.py
python3 -m unittest discover -s tools/tests -v
```

On Windows use `gradlew.bat --no-daemon check build` from PowerShell. The integration contract is compiled during `check`, and coarse admission cases execute through Maven's actual version-range parser, alongside provider-aware runtime/refusal checks. Those probe classes must not enter the mod JAR. Artifacts are `build/libs/cookery-stock-aid-<version>.jar` and the corresponding `-sources.jar`.

For native development use `./gradlew runClient` or `./gradlew runServer`. The first server run requires the usual deliberate EULA acceptance before hosting. Runs use ignored `runs/client` and `runs/server`; never point them at personal instances or worlds. The baseline adds no usable book, so opening a client is not required to establish this bootstrap's compile and packaging checks.

## Tools

`mise.toml` pins dprint, actionlint, Trivy, and git-cliff. Install them with `mise install` if you use mise, or run matching standalone tools. No login-shell startup or global tool replacement is part of the project commands.

```sh
mise run check:docs
mise run check:ci
mise run check:security
```

Markdown formatting is `dprint fmt`; prose stays unwrapped. Keep Java consistent with the surrounding four-space style. CI runs build/package checks on Linux, Windows, and macOS. Local success does not establish those hosted results.

## Dependency inventory and storage

`./gradlew securityDependencies --write-locks` resolves runtime and integration-contract graphs into ignored `build/security/gradle.lockfile`, which Trivy can inspect. This is a fresh inventory, not a committed lock claiming all future graph updates are fixed. Public integration binaries are independently digest-pinned. Build plugins and the Wrapper have exact versions; review their updates separately.

Keep generated caches, downloads, reports, and fixtures in ignored build/run directories. Reuse warm tooling and small inputs. Preserve source, accepted evidence, active operations, and personal data. A directory being ignored does not make it disposable while another reader still needs it.

## Documentation and commits

Follow [Contributing](../CONTRIBUTING.md). Keep current guides independent of personal task stores. Record actual commands and tested revisions in verification, with source/build/native/visual limits. Generate release notes with git-cliff from Conventional Commits rather than maintaining a second hand-written history.

## Admission maintenance

Use `./gradlew verifyDependencyRanges verifyRuntimeAdmission` for coarse ranges and provider-aware decisions. Generated runtime contracts and loader metadata share the manifest in [integration](integration.md). Keep compile baselines and runtime minima separate, preserve every provider's raw version/scheme, and retain prior artifact coordinates. Stable matching versions are attempts until the affected real consumer is exercised; synthetic metadata tests establish admission only.

The optional developer command `./gradlew runAdmissionData` loads the selected native tuple through NeoForge's headless data entry point in `runs/admission-data`, with generated data under `build/admission-data`. It is a startup check, not book/gameplay, client rendering, a world, or broad server acceptance. Use it only as a selected check with bounded resources. Relevant command outcomes and limitations belong in verification.
