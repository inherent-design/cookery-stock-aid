# Architecture and ownership

Stock-Aid reads Cookery recipes, presents them through Diegesis, and keeps item mutation on the server. Use the [developer reference](developer-api.md) for signatures, state keys, and action outcomes; use [usage](usage.md) for player instructions.

## Runtime

`StockAid` checks required versions before registering `Cookbook`, its unstackable item, and its Diegesis station. Physical-client setup registers the scene, book behavior, recipe-update listener, and client preferences. Stock-Aid registers neither a cooking override nor its own network channel.

The `src/integrationContract` probes and `src/nativeTest` mod are excluded from distributed runtime and source JARs. Public Java visibility inside the mod does not make it a separately supported extension SDK.

## Ownership

| Owner                            | State and effects                                                                                                        |
| -------------------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Cookery                          | Loaded recipes, native station matching, cooking, quality, and outputs.                                                  |
| Diegesis                         | Held-station open/close, slot transport, synchronized state, and session-local book selection memory.                    |
| Stock-Aid server logic           | Tray rules, source/favorite commands, revision checks, and complete return-capacity planning within that active station. |
| Stock-Aid client source/controls | Read-only discovery snapshots, browsing limit, display, and requests to the server owner.                                |
| re:form file owner/workflow      | Client serialization, effective preferences, conditional saves, retained draft, review, and operation results.           |

Do not save a second held-stack copy over an active station, create a second inventory writer, or treat a client suggestion as transfer authorization. An item action first checks the active player/context/book and revision, then its own requirements. Favoriting resolves the recipe on the server; Return all plans capacity before writes. The detailed contract is in [developer reference](developer-api.md#book-state-and-server-actions).

## Lifecycle and failure

Closing a book or losing a held station retires the session without clearing its items or favorites. Disconnect, death, dimension change, and held-stack replacement must preserve the original book's contents and release its held-slot lock. [Verification](verification.md#native-book-sessions-and-persistence) distinguishes actual network checks from server tests using fake or embedded connections.

The client waits for synchronized book identity and usable preferences before opening the book presentation. It lets Diegesis restore selection when enabled; otherwise, opening selects the first suggestion. Fallback after a recipe disappears occurs after that restoration. Selection memory is not favorite or tray persistence.

Refusal before mutation differs from uncertainty after mutation. Retain the original outcome, and inspect current state before retrying a possibly completed transfer. Packets carry effect-specific requests and recipe IDs, not executable classes, remote recipe downloads, or unrestricted NBT edits.

## Recipe publication

`CookbookSource` rebuilds its index when the recipe manager or recipe-update epoch changes. It republishes suggestions when stock, source data, preferences, browsing limit, or favorite filtering changes, retaining the publication when those inputs are unchanged. Nutrition is read through the result stack’s food-properties API during refresh and retained as typed hunger/saturation values with that publication. The same values drive the symbols, exact-value tooltip, and narration; rendering does not parse display text. Rendering reads the publication instead of enumerating the recipe manager or recomputing food properties.

`RecipeCatalog` adapts the four supported recipe classes. `IngredientAllocation` minimizes short ingredient groups without spending an input unit twice. Flex input deduplicates item identity as Cookery does; vessel checks reserve a separate physical unit without reducing ingredient coverage. [Developer reference](developer-api.md#read-and-match-recipes) owns exact result shapes and limits.

## Configuration

`CookbookPreferences` declares one `ClientFileSettings` owner and composes its form through `ClientEditingWorkflow`. The file owner handles serialization, publication, and conditional saves; the workflow retains the editor while navigating its views. Do not add a parallel serializer or draft to work around presentation.

The [client settings](usage.md#change-client-settings) declare client applicability and immediate or view-reopen timing. A changed tilt publishes a scene definition for future held sessions; it does not mutate the active scene or replace the animation. Preferences never grant item or server-policy authority.

When preferences are unavailable, keep item recovery independent of recipe presentation. Return all and Settings remain accessible, and item results remain visible beside the preference warning. The original settings workflow exposes diagnostics and Retry without substituting defaults. After explicit source repair, Retry can recover the same owner; current diagnostics replace the obsolete error notice.

## Assets

The inventory placeholder is a 32×32 single-color PNG, `#b68b5c`, not final art. From the shared brand checkout, `python3 packages/brand/scripts/solidpng.py b68b5c 32x32 cookbook.png` reproduces the existing 84-byte file with SHA-256 `6c51c6e4f18399c33cc159afdda052fcba0715e5498436e97c5962a54c2a619e`. This records a checked reproduction, not an invented original shell invocation. The generator is not a Stock-Aid build dependency.

The ten toolbar PNGs preserve the pixels from re:form source `e19658da0cb7683afcd36d6a2d298effac57c68f`. Their adjacent [provenance manifest](../src/main/resources/assets/cookery_stock_aid/textures/gui/icons/provenance.json), [license](../src/main/resources/assets/cookery_stock_aid/textures/gui/icons/LICENSE), and [notice](../src/main/resources/assets/cookery_stock_aid/textures/gui/icons/NOTICE) retain identities, dimensions, and hashes; [NOTICE](../NOTICE) attributes them. They are asset copies in Stock-Aid's namespace, not a reason to change the provider version.

Vessel displays use actual ingredient alternatives. Soup-base displays use Cookery's `SoupBaseManager.getSoupBase(id)` and `ISoupBase.getDisplayStack()`; a missing display retains the registered ID as text. These displays do not inspect station contents. The smaller list font references Minecraft's supplied glyph texture without bundling that texture.

The nutrition row references Minecraft's supplied HUD food textures by resource location; it does not copy them into the JAR. On resource reload, Stock-Aid reads the active full/half hunger sprites' alpha masks and retains contour coordinates. It draws a black exterior for contrast and a gold saturation silhouette through Diegesis's page canvas, without a square frame or empty hunger background. This adds no saturation-overlay mod dependency.
