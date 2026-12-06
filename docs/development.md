# Develop Stock-Aid

## Build from source

Install JDK 21, Python 3.11 or newer, and Git. Run commands from the repository root. The checked-in Wrapper pins Gradle and verifies its distribution checksum; ModDevGradle prepares the game toolchain.

```sh
./gradlew --no-daemon check build
python3 tools/check_project.py --artifacts
python3 -m unittest discover -s tools/tests -v
```

On Windows use `gradlew.bat --no-daemon check build` from PowerShell. Python commands remain the same. The first build downloads dependencies; later offline work can reuse the existing caches. Do not copy another checkout or personal instance to obtain a build environment.

Outputs are `build/libs/cookery-stock-aid-<version>.jar` and its `-sources.jar`. The version comes from [gradle.properties](../gradle.properties). The runtime JAR is installable; the source JAR is for source inspection, not a second mod or API runtime.

Public re:form resolves from its scoped GitHub release repository, and Cookery/Diegesis from scoped Modrinth repositories. `verifyIntegrationArtifacts` checks exact input digests before compilation. No private repository or Maven Local installation is required for the current source. [Integration](integration.md) owns pins, admitted versions, and update policy.

## Run an ordinary development game

Use `./gradlew runClient` or `./gradlew runServer`. They write to ignored `runs/client` and `runs/server`. A first server run needs deliberate EULA acceptance before hosting. Keep development worlds separate from personal saves.

The automated book observers are different tasks that can replace a test player's inventory and modify an owned fixture. Use [testing](testing.md) for their setup, scenarios, stop conditions, and results. Do not point them at a personal or pack-review world.

For a deliberately selected hands-on review, `./gradlew runBookReview` opens the existing `runs/game-tests/saves/world` without inventory preparation, an observer, or a shutdown timer. A one-shot launcher opens the already held cookbook. After launch, that world and process are user inputs: do not run inventory-seeding scenarios over it or stop it as a fixture. This command is not a substitute for native qualification and does not install a pack candidate.

## Find the code to change

Start with [architecture](architecture.md) for ownership, then the [developer reference](developer-api.md) for matching, allocation, book state, and action contracts. Player behavior belongs in [usage](usage.md); [design](design.md) records rationale and future choices. UI changes follow [interface writing](interface.md).

Keep server inventory authority separate from client preferences and presentation. Render the current recipe publication rather than enumerating recipes during drawing. Do not introduce another draft, serializer, transport, or held-stack writer to simplify an integration.

## Check a change

`check` includes coarse Maven-range, runtime-admission, and ingredient-allocation probes. Packaging checks verify metadata, reviewed assets, licenses, CRCs, and exclusion of probes/test classes. A successful build does not prove graphical or item-lifecycle behavior; choose relevant [runtime checks](testing.md) when that behavior changes.

The optional tools in [mise.toml](../mise.toml) pin dprint, actionlint, Trivy, and git-cliff. Install them with `mise install`, or use matching standalone tools:

```sh
mise run check:docs
mise run check:ci
mise run check:security
```

Use `dprint fmt` for Markdown and keep prose unwrapped. `check:docs` checks formatting and project/path consistency; `check:ci` validates workflow syntax. `check:security` resolves the dependency inventory, reviews vulnerability findings, and scans source secrets. Keep Java consistent with the surrounding four-space style. Book adaptation work follows the isolated [bridge boundary](architecture.md#optional-native-book-adaptation); do not broaden its exact implementation guard to bypass a changed upstream class.

For documentation-only changes, check links/anchors, claims, examples, and the final diff. Do not run an unrelated game/build matrix merely to validate prose. CI separately checks build/package behavior on Linux, Windows, and macOS, plus docs and security; local checks are not those hosted results.

## Edit artwork

Editable logo, header, and cookbook item sources live in [`assets/`](../assets/README.md), outside packaged resources. The artwork guide owns canvas sizes, Aseprite preview/export commands, and adoption targets. The files begin as transparent templates; keep the current runtime placeholder until replacement artwork is selected. Aseprite is an optional authoring tool, not a Gradle prerequisite. The open Diegesis scene and the inventory/held-item texture are separate render paths.

## Maintain dependency inputs

Use `./gradlew verifyDependencyRanges verifyRuntimeAdmission` for parser and guard decisions. These use synthetic versions; actual changed binaries and consumers need their own relevant checks before compatibility claims.

`./gradlew securityDependencies --write-locks` resolves runtime and integration-contract inventories into ignored `build/security/gradle.lockfile`. After a pin change, refresh that inventory before attributing an old lock refusal to an API failure. Use `--update-locks group:module` for a selected change or deliberately regenerate with `--write-locks`, preserving the failed diagnostic and preceding inventory. This lock is scanner input, not a promise to freeze every future graph update.

Keep generated outputs in ignored `build`, `runs`, and cache locations. Reuse warm inputs, but retain evidence and anything another reader still needs. Ignored does not mean disposable. Use a unique artifact version for changed product bytes and preserve prior inputs. [Publishing](publishing.md) owns promotion and delivery; [Contributing](../CONTRIBUTING.md) owns review expectations.

## Private provider inputs

This conditional path is for a deliberately reviewed development branch, not ordinary installation. If `reform_version` contains a hyphen, the build requires `-PstockAidReformRepository=/path/to/reviewed/repository`. It checks the manifest's candidate files and hashes under that repository's `design/inherent/reform-neoforge-1.21.1/<version>/` layout. The manifest and runtime qualifier exception must both describe the actual selected candidate. Do not substitute a public artifact or widen every prerelease to bypass a missing input.

Reserve a new Stock-Aid coordinate before changing product bytes. Once a provider is available, inspect the exact APIs, metadata, and effects it changes; reuse unchanged evidence rather than repeating every observer. An upstream update or an optional glyph is not permission to repin, install, or restart a running instance.
