# Integration

## Development pins and runtime admission

| Dependency           | Exact build input                         | Runtime attempt contract                        | Meaning                                                                                              |
| -------------------- | ----------------------------------------- | ----------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| Minecraft            | 1.21.1                                    | `[1.21.1]`                                      | The selected game patch only.                                                                        |
| NeoForge             | 21.1.265                                  | `[21.1.265,21.2)`                               | Stable patches in the same game family.                                                              |
| FML                  | 4.0.45, supplied by NeoForge              | `[4.0.45,5)`                                    | Stable releases from the checked startup API floor.                                                  |
| Kaleidoscope Cookery | `COtTVhOl`: 1.7.0-neoforge+mc1.21.1       | `[1.7.0,1.8)`                                   | Stable 1.7 patches with the recognized version scheme.                                               |
| Diegesis             | `BmVVo8me`: 1.0.0-beta.21+1.21.1-neoforge | `[1.0.0-beta.21,1.0.0)` plus numeric-beta guard | Beta.21 and later numeric betas in the same 1.0.0 series are attempts; the tested pin stays beta.21. |
| re:form              | 0.6.0                                     | `[0.6.0,0.7)` plus stable-version guard         | Stable 0.6 patches are attempts; private/prerelease versions are not admitted.                       |

These are NeoForge/Maven-style intervals, not caret ranges. Admission expresses policy; it does not prove all admitted future builds work. The exact compiled tuple and observed coverage belong in [verification](verification.md). A matching raw version is labelled a baseline-version match, not proof that installed bytes or behavior were tested. Diegesis itself requires at least NeoForge 21.1.253; the project declares the independently checked runtime minimum above. `neo_version` is the compile pin; `neo_minimum` is the required floor. Likewise, `fml_baseline` and `fml_minimum` are separate: this new startup adapter has been checked against FML 4.0.45, so it makes no older-FML API claim. Do not move that floor merely because the compile pin advances. Raising a floor or widening a family needs a contract review.

The game and loader build pins and independent NeoForge/FML minima live in `gradle.properties`. Exact Modrinth IDs also live there; `gradle/integrations.json` owns public binary provenance, SHA-256, mandatory provider IDs, runtime families, schemes, and exception reasons. `verifyIntegrationArtifacts` verifies the resolved inputs before compilation. Required dependency declarations are expanded into `neoforge.mods.toml`. Dependencies are resolved from scoped repositories, not bundled into the JAR. Gradle generates the shipped `META-INF/stock-aid-dependencies.properties` from those same contracts. `RuntimeAdmission` reads native loaded-mod metadata and applies the qualifier rules before any owned content or book registration. It does not initialize foreign API classes to make this decision.

## Cookery

Read the released [Cookery source and recipe data](https://github.com/KaleidoscopeMods/KaleidoscopeCookery/tree/1.21.1-neoforge) corresponding to the [pinned release](https://modrinth.com/mod/kaleidoscope-cookery/version/COtTVhOl). Its public package is `com.github.ysbbbbbb.kaleidoscopecookery`.

`ModRecipes` exposes `POT_RECIPE`, `FLEX_POT_RECIPE`, `STOCKPOT_RECIPE`, and `FLEX_STOCKPOT_RECIPE`. `BaseRecipe.RECIPES_SIZE` is nine input positions, including repeats or padded empty entries. It is not nine unique ingredient types. Normal recipes match quantities; flex matching deduplicates by item identity. Native normal lookup precedes flex lookup. Preserve tag predicates, components where meaningful, soup bases, vessels, and native quality behavior.

For soup-base presentation, `SoupBaseManager.getSoupBase(id)` exposes the registered `ISoupBase`, whose `getDisplayStack()` supplies its actual item icon. Stock-Aid copies these displays when rebuilding the recipe index. Unknown or iconless bases retain their ID as text, and serving vessels use their real ingredient alternatives. Neither display establishes a nearby station's contents or changes the recipe's requirements.

The stockpot Pre match event is not a reliable hard override: the inspected implementation continues native lookup afterward. No Cookery match override is implemented here. Prefer read-only recipe discovery before selecting any intervention in native cooking.

## Diegesis

Use the public `com.pockyl.diegesis.api` surface from the [pinned release](https://modrinth.com/mod/diegesis-api/version/BmVVo8me), not its implementation or mixins. [Upstream source](https://github.com/Pocky-l/diegesis) explains the station and book contracts; check the actual target JAR when common sources differ between game versions.

`Diegesis.station(id).heldItem(supplier)` and `Diegesis.openHeld(player, hand)` provide the held route. The unstackable book declares nine kept station slots, server logic, and revision-checked client actions. `Book` and `BookSource` provide book presentation through a registered station behavior. `BookSource.memory()` concerns client presentation, not authoritative favorites or tray storage.

The built-in readiness logic considers player inventory as well as station inputs. Tray-only matching therefore needs Stock-Aid's own suggestion/readiness model; do not present the built-in ready flag as proof of that source mode. Station state data reads are copies: use the public setter to persist changes and respect the active station writer.

## re:form configuration

The public NeoForge binary resolves through its scoped GitHub-release Ivy repository, with its exact digest checked before compilation. A deliberately selected future private candidate needs its own reviewed input provisioning. Use `ClientForm` and `ClientEditingWorkflow` over actual settings ownership. A compile-only probe checks that public composition seam; it does not register a screen or pretend that gameplay configuration exists.

Follow the shared [interface writing](https://github.com/mannie-exe/reform/blob/v0.6.0/docs/development/interface-writing.md), [composition](https://github.com/mannie-exe/reform/blob/v0.6.0/docs/development/composition.md), and [client workflows](https://github.com/mannie-exe/reform/blob/v0.6.0/docs/development/client-workflows.md) contracts. Keep declared field labels/help distinct from serialized IDs, one draft per actual document, saved versus applied outcomes explicit, and errors/focus available. Do not treat client settings as server inventory authority.

## Bounded attempts and mandatory activation

All three providers are fundamental dependencies, not optional adapters. No feature switch can bypass them, make an absent provider safe, or change a remote server's policy. There is no complete vanilla fallback for the planned book/station/configuration service. Refuse the Stock-Aid component before its owned registration if any required contract fails; do not partially activate the book or silently rewrite settings.

Cookery's released metadata advertises `1.7.0-neoforge+mc1.21.1`. Accept a stable three-part version in the 1.7 family, either plain or with that exact recognized NeoForge/game suffix. Reject another game/loader suffix and beta/RC/snapshot/unknown qualifiers rather than stripping all suffixes. The public recipe API justifies patch attempts; no stable-major or future-minor promise is inferred.

Current gameplay source uses the public structured setting-facts API, so its stable minimum is re:form 0.6.0. The public build is the exact compiler input and includes the workflow recovery, navigation-error retirement, footer alignment, and unchanged-caption Retry invalidation fixes. Stable 0.6 patches below 0.7.0 are bounded runtime attempts. Development, beta, RC, unknown qualifiers, and later families are refused. Earlier private candidates and the public 0.5.0 bootstrap are retained historical evidence; none is an admitted substitute for this public release.

Diegesis keeps the exact beta.21 build/test pin. The USER selected forward runtime attempts for canonical `1.0.0-beta.N` versions with N at least 21, including numeric patch identifiers such as `1.0.0-beta.21.1`. This is an explicit prerelease risk decision, not a discovered compatibility guarantee. The loader envelope is `[1.0.0-beta.21,1.0.0)`; the early guard additionally requires the recognized numeric-beta form. Earlier betas, final 1.0.0, RCs, other version families, leading-zero or unknown qualifiers, and game/loader suffixes are refused. Native provider metadata currently uses the base beta version; a distribution filename is not that metadata.

Use the same exact selected Diegesis build on client and server. A shared protocol number does not establish wire compatibility: historical beta.14 changed pose serialization while retaining its preceding protocol constant. Beta.21 is the tested baseline; later admitted betas remain compatibility attempts until the affected held/book, item-state, networking, and persistence paths are checked. Do not silently download updates or widen the game/loader target. On a new break, preserve the original result and data, inspect partial outcomes, and restore the previous complete compatible tuple only through a deliberate quiet-boundary rollout with appropriate backups. Downgrade or uninstall safety is not guaranteed.

Maven metadata ranges alone can include the next family's prerelease below its final ceiling and unknown `dev` qualifiers after the nominal stable floor. The metadata-only startup guard therefore rejects non-stable NeoForge/FML versions and re:form prereleases and Cookery's unrecognized qualifiers even when the coarse range would admit them. Minecraft uses an exact target contract. Diegesis has its separately selected numeric-beta policy; no unknown prerelease is silently promoted to stable.

## Failure, recovery, and evidence

Exact build/test inputs, runtime attempt windows, and a pack's selected installation tuple have different owners. Admission never downloads a dependency, edits a pack, restarts a process, or certifies a server/client combination. Builds continue using the pinned binary hashes regardless of runtime windows.

The startup guard reports each reached mismatch with provider, raw installed version, expected contract, build baseline, physical side, reason, and compatible recovery. Independent reached failures are aggregated; NeoForge may reject missing or out-of-range dependencies before Stock-Aid runs and present its own loader report instead. A baseline-version match does not hash or qualify the installed JAR. Other admitted versions are compatibility attempts, and unknown or incompatible required providers are refused.

Install compatible providers for the selected NeoForge/game target, or restore the previous complete compatible tuple before restarting. Keep saved data and platform libraries intact. Do not turn a mandatory provider into an optional dependency, delete persistent content to make startup succeed, or automatically retry an uncertain effect. There are no optional adaptation units or quarantine/disable service in the current baseline; none is invented for this policy.

After loading or after an operation starts, retain the original failure and actual partial/unknown result. There is no generic rollback or unload guarantee. A future bounded fallback needs its own proven authority/lifecycle boundary; a caught exception is not such proof. Keep UI, logs, and later structured reports derived from the same facts, with actionable details available even when startup prevents opening settings.

## Updating dependencies

1. Inspect the upstream release metadata, target loader/game, licenses, and affected public APIs.
2. Update exact build IDs and binary digests independently of runtime floors. Review API, private hooks if introduced, persistence/wire formats, loader/game scheme, known exclusions, and complete fallback before changing an attempt window. Reconcile generated metadata and qualifier guards together. Diegesis’s pre-authorized numeric-beta attempts remain distinct from actual qualification; assess new breaks and known exclusions rather than calling the entire stream tested.
3. Run the build, API probes, coarse Maven cases, and provider-aware admission/refusal cases; inspect packaged metadata/contracts, resolve security inventory, and review findings. Cover minimum/baseline, an admitted patch, older/upper bounds, wrong game/loader suffix, prerelease/unknown, and missing mandatory providers. Synthetic versions prove policy decisions only. Use real newer artifacts before claiming their behavior; recheck the actual changed consumer and an isolating refusal without repeating unrelated peer matrices.
4. Once gameplay exists, exercise relevant held lifecycle, item conservation, source switching, recipe reload, and matching cases on actual clients and a server before describing the new tuple as supported.

No runtime compatibility matrix beyond this target is promised. A future Fabric port is an independent decision, not an active source set.

## Current maintenance context

The first development snapshot was a repository/bootstrap, not a prior stable gameplay release. A later retained snapshot adopted the admission policy without gameplay. Current release source implements the held cookbook with public re:form; Cookery and Diegesis inputs remain unchanged. See [verification](verification.md) for actual outcomes and native limits; publication follows the checked-artifact procedure; no personal rollout is implied.

## Reviewed interface artwork

The ten optional action/source PNGs under `assets/cookery_stock_aid/textures/gui/icons/` are exact reviewed re:form artwork from source revision `e19658da0cb7683afcd36d6a2d298effac57c68f`. Their adjacent `provenance.json` owns exact rows, dimensions, source handoff identities, and SHA-256 values. The original Apache-2.0 license and notice are retained there and attributed in the product notice. This is an asset-only integration, not an additional library or runtime admission change. `tools/check_project.py --artifacts` checks the reviewed source bytes and their packaged copies; the native menu observer independently decodes pixels through the actual resource manager. [Interface](interface.md#icons-and-fallback) owns presentation and fallback behavior.
