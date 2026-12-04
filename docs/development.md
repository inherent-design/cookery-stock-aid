# Development

## Build

Install JDK 21, Python 3.11 or newer, and Git. The checked-in Wrapper uses Gradle 9.2.1 and verifies its distribution checksum. NeoForge ModDevGradle sets up the game toolchain. Dependencies download on the first build; use existing Gradle caches rather than copying another checkout or instance.

The public re:form input resolves from its scoped GitHub release repository; Cookery and Diegesis resolve from their scoped Modrinth repositories. `verifyIntegrationArtifacts` checks the exact binary digests before compilation. No private repository property or Maven Local installation is needed for the current source. Build pins and runtime attempt policy have separate owners in [integration](integration.md).

```sh
./gradlew --no-daemon check build
python3 tools/check_project.py
python3 -m unittest discover -s tools/tests -v
```

On Windows use `gradlew.bat --no-daemon check build` from PowerShell. The integration contract is compiled during `check`, and coarse admission cases execute through Maven's actual version-range parser, alongside provider-aware runtime/refusal checks. Those probe classes must not enter the mod JAR. Artifacts are `build/libs/cookery-stock-aid-<version>.jar` and the corresponding `-sources.jar`.

For native development use `./gradlew runClient` or `./gradlew runServer`. The first server run requires the usual deliberate EULA acceptance before hosting. Runs use ignored `runs/client` and `runs/server`; never point them at personal instances or worlds. Compilation is not native book acceptance. `runGameTestServer` uses an owned generated test world and a separate excluded test mod. Its fake connection exercises actual server transfer/state code but does not prove real network or graphical input. `runNativeClient` is a bounded test-only journey using that same owned world through QuickPlay after moving it into `saves/world` and explicitly configuring the owned fixture's first-run options. Supply a fresh `-PstockAidNativeReport=<ignored-report-directory>`; the observer refuses an existing report. The default writer deliberately prepares its own test inventory, and `-PstockAidNativeReader=true` instead inspects the saved book without recreating it; it has an explicit stop marker and requires fresh desktop admission. Never select this observer for a personal world. The verification-only `-PstockAidNativeScenario=settingsWriter` route exercises the actual settings controls; `settingsReader` inspects those saved preferences in a fresh process. Those routes reuse the owned fixture and still require a unique report directory and desktop admission.

## Tools

The verification-only `-PstockAidNativeScenario=memory` journey selects a different recipe through the native screen and closes/reopens the held book. `memoryOff` runs the same control with remembered selection disabled; prepare that preference explicitly in the owned fixture before launch. These checks observe Diegesis's session-local selection memory, not persistence of that selection across game restarts. They require the same fresh report directory, bounded wrapper, and desktop admission as the other native journeys.

The `keyboard` scenario uses the original book screen to check initial Shift+Tab, Settings activation/return, both wrap directions, action bounds and retained focus after actual GUI-scale reflow, and Escape/reopen without item edits. The native drawer consumes the first Escape while pinned; the next Escape closes the book. It requires the same owned fixture, fresh report directory, and desktop admission, and does not certify audio or every keyboard/search interaction.

The `order` scenario compares the actual native recipe rows with the published ranking, then transfers the fixture's eggs into the tray through original inventory and scene controls and compares again. It exercises the automatic source switch and the resulting row order; it does not replace the native renderer or establish every search, pointer, or filter combination.

The `search` scenario clicks the original book's search tab, types and edits a query through the screen, checks matching and no-match rows, clears the query, uses Home/End paging, and closes/reopens through native input. It verifies unchanged serialized book/tray data, inventory components/counts, and an empty cursor. It uses read-only reflection to observe the pinned upstream implementation, not to set search state. This is a representative search journey, not an OS keyboard, clipboard, IME, audio, or full accessibility certification.

`runNativeRemoteServer` and `runNativeRemoteClient` are excluded loopback fixtures for the same cookbook journey over real client/server transport. They use only `runs/remote-server` and `runs/remote-client`. Prepare an owned flat world, a deliberately accepted server EULA, `server-ip=127.0.0.1`, an unused local port, and an offline test profile; never expose this fixture to a public interface. The server observer accepts only `StockAidNet`, prepares its first inventory once, and retains player data for the reader. A first writer requires fresh owned player data, not a previous run's modified inventory. Keep earlier reports and accepted world data before selecting a new fixture; do not reset a personal world to satisfy the test.

Supply fresh `-PstockAidRemoteReport=<server-report>` and `-PstockAidNativeReport=<client-report>` directories, and `-PstockAidRemotePort=<port>` when using a port other than 25687. Run the server with its own `--project-cache-dir` so its long-running Gradle invocation does not hold the client's project cache. After the writer has normally disconnected, use a fresh client report with `-PstockAidNativeReader=true`; this second process must reconnect without server reseeding. Each client requires fresh desktop admission. An exact `stop-request` file in the server report requests normal shutdown; its observer also has a four-minute deadline. Retire both wrappers and native PIDs and verify the test port is closed. A connected fixture is distinct from a modpack or installed-JAR playtest.

The excluded `retention` scenario closes/reopens one owned book eight times and uses original paging keys after the actual open animation completes. It checks stable memory-key counts, bounded current publications, unchanged book/inventory data, and weak references to retired sources. An explicit GC request provides an observation of collection, not a universal guarantee. The server suite separately checks favorite capacity and stale/oversized-reference refusals. These tests do not mutate upstream caches or set a product GC policy.

The `reload` scenario temporarily enables a tiny filter pack in the exact owned fixture world to remove one reviewed Cookery recipe. It invokes the original server reload, observes synchronized unavailable-favorite behavior, removes that favorite through the native control, restores the original pack selection, and removes its disabled temporary pack. It refuses another world path. Preserve a failed run's source/report before investigating any incomplete pack restoration; this is not a command for personal worlds.

The `unavailable` scenario expects deliberately malformed preferences plus a retained valid `repair-input.json` in its fresh report directory. It seeds five eggs in an unopened fixture book through the public held-state API, then exercises keyboard item recovery, Settings, failed Retry, explicit fixture-file repair, and Retry again. The original scenario exposed an unavailable-workflow recovery gap in the retained provider input. The current corrected provider must pass this same scenario, including the absence of obsolete error narration after recovery. `unavailableOutcome` is a separate focused control for item recovery and its feedback, stopping before Retry; it does not qualify recovery. Preserve malformed and valid bytes, and restore only the owned fixture after all native processes are terminal. Never prepare these inputs in a personal or pack review instance.

`mise.toml` pins dprint, actionlint, Trivy, and git-cliff. Install them with `mise install` if you use mise, or run matching standalone tools. No login-shell startup or global tool replacement is part of the project commands.

```sh
mise run check:docs
mise run check:ci
mise run check:security
```

Markdown formatting is `dprint fmt`; prose stays unwrapped. Keep Java consistent with the surrounding four-space style. CI runs build/package checks on Linux, Windows, and macOS. Local success does not establish those hosted results. The public dependency inputs and promotion gates are described in [publishing](publishing.md).

## Dependency inventory and storage

`./gradlew securityDependencies --write-locks` resolves runtime and integration-contract graphs into ignored `build/security/gradle.lockfile`, which Trivy can inspect. This is a fresh inventory, not a committed lock claiming all future graph updates are fixed. After changing a pin, refresh this ignored inventory before interpreting a runtime-classpath lock refusal as an API failure. Use Gradle’s `--update-locks group:module` for the selected dependency or deliberately regenerate the inventory with `--write-locks`; retain the previous inventory with the failed diagnostic when investigating a stale lock. Public integration binaries are independently digest-pinned. Build plugins and the Wrapper have exact versions; review their updates separately.

Keep generated caches, downloads, reports, and fixtures in ignored build/run directories. Reuse warm tooling and small inputs. Preserve source, accepted evidence, active operations, and personal data. A directory being ignored does not make it disposable while another reader still needs it.

The existing GameTest suite includes an observational catalog-cost diagnostic. It indexes actual loaded Cookery recipes, builds a legal 36-slot stock sample from a loaded recipe, and records matching time for limits zero through three. It changes no player inventory and sets no universal timing threshold. Read the profile and host conditions with the measurements; this is neither a client-cache benchmark nor proof of performance for a different pack.

The excluded native `cache` scenario observes the original loaded client cache. For each missing-type limit, it measures a changed refresh, verifies that 64 unchanged refreshes retain the same page/match publication and recipe index, and reads the published pages 1,024 times. It restores the original live limit and checks that book/tray data is unchanged. Use the same owned fixture, fresh report, bounded wrapper, and desktop admission as other native scenarios. Timings include reflective observer overhead; they do not establish frame rate, remote-network cost, a universal budget, or larger-pack performance.

## Documentation and commits

Follow [Contributing](../CONTRIBUTING.md). Keep current guides independent of personal task stores. Record actual commands and tested revisions in verification, with source/build/native/visual limits. Generate release notes with git-cliff from Conventional Commits rather than maintaining a second hand-written history.

## Provider updates

Keep the current qualified provider tuple while another enhancement is in development. Reviewed action artwork can be copied into the owned resource namespace with its license, notice, and exact provenance without an API or dependency change. Use [interface fallback](interface.md#icons-and-fallback) and continue the independent work selected in [design](design.md#remaining-qualification). A preview symbol does not establish an available runtime API. Once a useful immutable provider handoff exists, inspect its exact API/artifact/metadata contract, select a new Stock-Aid coordinate before changing product bytes, and check the affected consumer behavior. Reuse unchanged evidence honestly rather than rerunning every fixture. Never overwrite the preceding candidate or update a running instance merely because a new provider exists.

## Admission maintenance

Use `./gradlew verifyDependencyRanges verifyRuntimeAdmission` for coarse ranges and provider-aware decisions. Generated runtime contracts and loader metadata share the manifest in [integration](integration.md). Keep compile baselines and runtime minima separate, preserve every provider's raw version/scheme, and retain prior artifact coordinates. Stable matching versions are attempts until the affected real consumer is exercised; synthetic metadata tests establish admission only.

The optional developer command `./gradlew runAdmissionData` loads the selected native tuple through NeoForge's headless data entry point in `runs/admission-data`, with generated data under `build/admission-data`. It is a startup check, not book/gameplay, client rendering, a world, or broad server acceptance. Use it only as a selected check with bounded resources. Relevant command outcomes and limitations belong in verification.

The verification-only `menus` scenario is an alias for the updated `toolbar` journey described below. Historical menu, icon decode, and vessel/base canvas checks remain scoped evidence in [verification](verification.md); changing the toolbar does not establish a new base/vessel renderer check.

The verification-only `toolbar` scenario covers the direct icon actions, filter slider endpoints and keyboard input, pointer capture using explicitly injected platform button state, resize bounds, and config-only tilt. It starts from the old four-field preference file, checks the new 42-degree default without resetting other values, rejects an invalid draft, and saves/reopens at 0, 90, and 42 degrees through the original workflow. It checks unchanged server book state and tray placement. Pointer-state injection is not an OS-input or full accessibility claim. Use the same owned fixture, fresh report directory, bounded wrapper, and desktop admission as the other journeys.
