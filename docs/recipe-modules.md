# Cookbook modules and book controls

This is the selected design direction, not a released module API or an implemented extraction. The current build still requires Cookery, Diegesis, and re:form. Its runtime contracts remain in [integration](integration.md). Do not begin a module rewrite, rename saved data, or relax mandatory dependencies merely because this proposal exists.

## Keep discovery independent of a recipe provider

The future standalone cookbook should own the held book, real-item tray, Auto/manual source selection, matching and near matches, favorites, and common presentation. Cookery becomes a provider module. A Minecraft module adds ordinary crafting, furnace, smoker, and campfire recipes whose results are food.

A module should publish immutable views of the loaded native recipes, retaining the module, original recipe ID, recipe method, input layout and alternatives, required quantities, result stack and components, vessels or remainders, contextual requirements, and any processing parameters. Shaped crafting must retain its pattern and holes; a compact shapeless display must not imply a shaped recipe. Drawing must consume an existing publication rather than scan the recipe manager.

Modules own provider-specific interpretation and readiness. The core must not import optional providers or load their classes when absent. The absence of an optional future module is different from an incompatible installed provider. The current required-provider policy does not change until extraction is selected and qualified.

Native processors remain the cooking and crafting authority. The cookbook does not execute recipes, simulate quality as a promise, replace native recipe registration, or add another inventory writer or transport. Inventory/tray behavior and saved favorites must survive this change.

## Include food outputs, not every recipe

The food test applies to the output. Inedible ingredients such as sugar or a bucket of milk can still belong to a food recipe. Direct food components cover ordinary edible items; explicit, verified module rules cover placed edible foods such as cake, which an item-only food-component test would miss. Show serving versus whole-item nutrition explicitly for those foods. A block, drink action, food-related tag, or kitchen ingredient is not sufficient evidence by itself that the result is edible.

Do not exclude a real food solely because it has a harmful effect or unusual nutrition. Do exclude nonfood processing results, even when Cookery registers them at a cooking station. Fuel and containers remain distinct contextual roles rather than silently becoming edible ingredients. Other processor integrations need an actual module contract, not a broad list of everything shown by a recipe viewer.

## Render the four Cookery categories faithfully

Review of the selected Cookery 1.7 NeoForge JAR and its recipe JSONs, together with the [1.21.1 source](https://github.com/KaleidoscopeMods/KaleidoscopeCookery/tree/a5ad58a214e753143cc597cc59a41fbe61ea981d), establishes these presentation rules. This is source and artifact inspection, not a new JEI/EMI game capture.

| Category          | Existing JEI/EMI presentation                                                              | Proposed cookbook presentation                                            |
| ----------------- | ------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------- |
| Wok               | Nine-position, three-column input region, separate carrier and output, and stir-fry count. | Fixed 3×3 input grid; preserve repeated requirements and show quantities. |
| Flexible wok      | The same padded region, with `*` on nonempty requirements.                                 | At most three columns, showing only the nonempty requirement cells.       |
| Stockpot          | Nine-position, three-column input region, separate soup base, carrier, and output.         | Fixed 3×3 input grid, with base and vessel outside the ingredient quota.  |
| Flexible stockpot | The same padded region and separate requirements, with `*` on nonempty inputs.             | Compact nonempty grid plus the separate base and vessel.                  |

Recipe-viewer integrations are design references, not mandatory cookbook dependencies or a registry to scrape. The stockpot adapters can also synthesize Farmer’s Delight compatibility displays; those are distinct from the recipe-manager entries currently indexed here and are not a new provider selected by this proposal.

The native recipe lists are padded to nine positions. In the reviewed packaged defaults, all 27 flexible wok recipes and 28 flexible stockpot recipes have one to three authored requirements. Flex matching deduplicates input item identity before matching; it is not a recipe that accepts arbitrary extra ingredient types. Its native cooking path also evaluates quality from the actual inputs, recipe ID, and server seed, so showing one cell per required type must not imply that all quantities yield identical quality. Tooltips and narration must explain the requirement rather than equating the asterisk with an ordinary exact stack count.

Icons retain names, tag/alternative information, required quantity, and shortages on hover and keyboard focus. Missing quantities also need a visible textual badge, not color alone. These compact ingredient views should fit the current recipes without ingredient pagination. Severe scale changes and long localized titles still require actual geometry checks; do not assume every future module fits a 3×3 region.

## Group quantity variants without changing recipes

The reviewed defaults contain 23 candidate single-input batch families: 19 wok families and four stockpot families, totaling 207 concrete recipes. For example, the nine porkchop recipes consume one through nine raw porkchops and return the corresponding number of cooked porkchops. These counts precede food filtering and data-pack changes; they are not the number of eligible families in a running pack.

Present a compatible family as one entry with an explicit batch selection. Changing the selection must resolve to an actual member recipe and show its precise inputs and output count. Preserve original recipe IDs and favorites; grouping is a presentation projection, not a new recipe or a migration that replaces existing IDs. Match each real member against the selected stock before choosing a ready or near-match representative. Do not sum shortages across family members or hide an available small batch behind an unavailable large one.

The reviewed strict batch path assembles the concrete recipe output; the separate flex path performs native quality evaluation. The porkchop quantity selector must not be described as a quality selector.

Group only when the module can establish equivalent ingredient predicates, station/method, base and vessel requirements, result identity and components, yield relationship, and processing/quality conditions. A shared output name, recipe path suffix, or similar icon is insufficient. Keep differences visible or leave recipes separate. The packaged JSONs establish proportional quantities for the identified candidates, not a universal quality guarantee. Cookery's own EMI adapter registers recipes individually; cookbook grouping would be our additional presentation feature.

## Keep the Diegesis bridge extractable

The user selected a narrow exception to the previous prohibition on upstream mixins: a client-only Diegesis book extension owned by Stock-Aid, without a fork or copied book renderer. It remains a design until its layout and hooks are implemented and qualified.

Keep generic book-action descriptors, page placements, appearance policy, callback dispatch, and compatibility checks separate from Cookery, recipe matching, preferences, and saved state. Mixins should contain only the necessary injection/access glue. A Stock-Aid adapter supplies Favorite, Show favorites, Read, and the original command callbacks. A later separate extensions mod or upstream contribution should not need Stock-Aid's recipe types or data format.

Use the existing animated page and native input coordinates. Actions must be dispatched outside drawing and validate the live page, current publication, enabled state, and retirement. Prevent stale hit regions, double dispatch, accidental book dragging, and item-cursor transfers through controls. Keep keyboard access, tooltip names, narration, and explicit close behavior.

The existing red ribbon closes the book; it does not represent a favorite. Conditional bookmark rendering must replace both its appearance and its old hit behavior where appropriate, while keeping Close/Escape available. Other mods' books must retain their defaults. Arrow appearance and hit targets should share one geometry policy; a smaller visible arrow need not become a difficult click target.

Reviewed book implementations may enable the bridge. An unrecognized future Diegesis implementation should retain the current toolbar/native behavior with a useful compatibility explanation rather than receive unchecked private injections. This separates broad provider admission from qualification of an internal UI bridge.

## Fix local layout before adding hooks

Current ingredient pagination already measures rows against the available page height; it does not use a hard-coded number of ingredients per page. The nutrition formatter retains float-string tails and may wrap the numeric pairs to separate lines. The selected next presentation should round human-facing nutrition to at most one decimal place without changing native food data or displaying a small positive amount as zero. Keep icons and their amounts together.

Use one measured layout for text wrapping, row positions, footer bounds, pagination where still needed, and hit regions. Cache it by recipe/publication, actual page dimensions, font/language/resources, text scale, and relevant preferences. Do not count invented blank space as available. The recent recording-canvas check used 112×150 while Diegesis's native page is 72×96; future layout checks must use the real dimensions and corresponding font rules, plus native images and input checks.

Compat's Questlog adapter is a useful ownership pattern: it measures wrapped lines at the current width, caches them with the row, and uses the resulting geometry for rendering and interaction. It is a separate 2D GUI integration, not a Diegesis dependency or a reusable 3D page renderer. Reuse the measurement principle rather than its Questlog-specific implementation.

## Next decision

Review fixed normal grids, compact flex grids, conditional bookmarks, and batch selection in the movable proposal. Then implement the selected local layout and minimal book-action bridge before separately selecting module extraction. No native rendering acceptance, module API stability, save migration, provider update, publication, or pack rollout follows from this design document.
