# Integration

## Development pins and runtime admission

| Dependency           | Build input                               | Loader admission  | Meaning                                                                |
| -------------------- | ----------------------------------------- | ----------------- | ---------------------------------------------------------------------- |
| Minecraft            | 1.21.1                                    | `[1.21.1,1.21.2)` | The selected game patch only.                                          |
| NeoForge             | 21.1.265                                  | `[21.1.265,21.2)` | Later patches in the same game family may load.                        |
| Kaleidoscope Cookery | `COtTVhOl`: 1.7.0-neoforge+mc1.21.1       | `[1.7.0,1.8)`     | The 1.7 patch family, not future minor releases.                       |
| Diegesis             | `BmVVo8me`: 1.0.0-beta.21+1.21.1-neoforge | `[1.0.0-beta.21]` | Exactly the current beta API; the JAR advertises this shorter version. |

These are NeoForge/Maven-style intervals, not caret ranges. Admission expresses policy; it does not prove all admitted future builds work. The exact compiled tuple and observed coverage belong in [verification](verification.md). Diegesis itself requires at least NeoForge 21.1.253; the project uses the stricter compile floor above. Raising a floor or widening a range needs a deliberate review.

The game and loader pins live in `gradle.properties`. Exact Modrinth IDs also live there; `gradle/integrations.json` records public binary provenance and SHA-256. `verifyIntegrationArtifacts` verifies the resolved inputs before compilation. Required dependency declarations are expanded into `neoforge.mods.toml`. Dependencies are resolved from scoped repositories, not bundled into the JAR.

## Cookery

Read the released [Cookery source and recipe data](https://github.com/KaleidoscopeMods/KaleidoscopeCookery/tree/1.21.1-neoforge) corresponding to the [pinned release](https://modrinth.com/mod/kaleidoscope-cookery/version/COtTVhOl). Its public package is `com.github.ysbbbbbb.kaleidoscopecookery`.

`ModRecipes` exposes `POT_RECIPE`, `FLEX_POT_RECIPE`, `STOCKPOT_RECIPE`, and `FLEX_STOCKPOT_RECIPE`. `BaseRecipe.RECIPES_SIZE` is nine input positions, including repeats or padded empty entries. It is not nine unique ingredient types. Normal recipes match quantities; flex matching deduplicates by item identity. Native normal lookup precedes flex lookup. Preserve tag predicates, components where meaningful, soup bases, vessels, and native quality behavior.

The stockpot Pre match event is not a reliable hard override: the inspected implementation continues native lookup afterward. No Cookery match override is implemented here. Prefer read-only recipe discovery before selecting any intervention in native cooking.

## Diegesis

Use the public `com.pockyl.diegesis.api` surface from the [pinned release](https://modrinth.com/mod/diegesis-api/version/BmVVo8me), not its implementation or mixins. [Upstream source](https://github.com/Pocky-l/diegesis) explains the station and book contracts; check the actual target JAR when common sources differ between game versions.

`Diegesis.station(id).heldItem(supplier)` and `Diegesis.openHeld(player, hand)` provide the held route. Plan an unstackable book with station slots, server logic, and explicit client actions. `DiegesisClient.addBook` and `BookSource` provide book presentation. `BookSource.memory()` concerns client presentation, not authoritative favorites or tray storage.

The built-in readiness logic considers player inventory as well as station inputs. Tray-only matching therefore needs Stock-Aid's own suggestion/readiness model; do not present the built-in ready flag as proof of that source mode. Station state data reads are copies: use the public setter to persist changes and respect the active station writer.

## re:form configuration

The exact public NeoForge binary is resolved through its scoped GitHub-release Ivy repository and verified with the same digest gate. Use `ClientForm` and `ClientEditingWorkflow` over actual settings ownership. A compile-only probe checks that public composition seam; it does not register a screen or pretend that gameplay configuration exists.

Follow the shared [interface writing](https://github.com/mannie-exe/reform/blob/v0.5.0/docs/development/interface-writing.md), [composition](https://github.com/mannie-exe/reform/blob/v0.5.0/docs/development/composition.md), and [client workflows](https://github.com/mannie-exe/reform/blob/v0.5.0/docs/development/client-workflows.md) contracts. Keep declared field labels/help distinct from serialized IDs, one draft per actual document, saved versus applied outcomes explicit, and errors/focus available. Do not treat client settings as server inventory authority.

## Updating dependencies

1. Inspect the upstream release metadata, target loader/game, licenses, and affected public APIs.
2. Update exact IDs, binary digests, and matching admission declarations together. Do not approve a new beta by name alone.
3. Run the build and compile-only probes, inspect the packaged metadata, resolve the security inventory, and review findings.
4. Once gameplay exists, exercise relevant held lifecycle, item conservation, source switching, recipe reload, and matching cases on actual clients and a server before describing the new tuple as supported.

No runtime compatibility matrix beyond this target is promised. A future Fabric port is an independent decision, not an active source set.
