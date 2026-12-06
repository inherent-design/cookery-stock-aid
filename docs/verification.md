# Verification

This guide records the checked source and distinguishes it from earlier releases. Use [testing](testing.md) for commands and fixture ownership, [integration](integration.md) for exact dependencies and runtime admission, and [publishing](publishing.md) for delivery requirements. A build, a screen-method test, a viewed screenshot, and an installed-pack playtest establish different facts.

## Release candidate

The `0.1.2` source adds **Cooking: The Book**, a shapeless ordinary-book-and-bowl craft, and an exact one-book wok recipe. Sixteen required server GameTests pass, including actual vanilla result pickup and input consumption, recipe-book advancement admission, wrong/missing/extra ingredient refusals, and the original oiled/heated/stirred wok producing one unmodified cookbook. Acquisition remains loaded but is omitted from dish suggestions and favorite admission. The final client check confirms the translated item name and 32 loaded-recipe layouts across all four categories, including 64 shortage positions and eight bases. Actual title and ingredient hovers pass, with the ingredient tooltip reduced to its name/alternatives. Its numeric fixture explicitly selects nutrition numbers; the first attempt retained icon-row mode from a human review and failed that fixture precondition. Both native processes retire, and all 45 saved review world/config/options files are restored exactly. The full required checks, 11 Python tests, documentation/link checks, and workflow checks pass. This source also includes the presentation and artwork-workflow changes below. Publication is a separate delivery check.

## Artwork workflow

The following candidate results are historical evidence, not a requirement to freeze future drawings. The current source removes pixel manifests and hash gates, keeps credits in NOTICE/license files, and automatically packages an optional logo. Artists edit the image files directly. These authoring/build changes do not establish a new game scenario by themselves.

## Current local review

The local `0.1.2-dev.18` review preserves the visible left-list names, Ready/missing-type subtext, and batch indicators. Ordinary wrapped titles have no duplicate tooltip; a title or footer value still exceeding its line budget retains full text on hover. Ingredient tooltips contain only names and alternatives. Missing ingredient positions retain bright red bars without number overlays. Vessel/Base labels and values keep the icon gutter even when no icon is shown.

The affected client checks pass for 32 real recipes across all four categories, with 64 shortage positions and eight soup bases, using the actual five-unit right-page fold and initialized Minecraft font. A real title hover has no tooltip; an ingredient hover contains only its name and alternatives. A separate 19-step batch journey keeps the grid and exact selected variant open, reselects one- and nine-unit members, uses the centered back arrow and the existing blank-space return, and preserves the concrete favorite, selection after same-book reopen, and other inventory items. Both wrappers exit zero; native processes retire before the saved user-review files are restored. Original screenshots of the grid, return to list, ingredient tooltip, and missing-position bars are inspected. The original unwanted card closure and the first grouped-tooltip mismatch remain retained as negatives.

The required build covers 120 list/back-button geometry and implementation-guard assertions, 305 ingredient-allocation checks, 78 runtime-admission checks, and 26 loader-range checks. Documentation, CI syntax, and eleven tooling tests pass. This remains a local candidate, with no new clean/security/public/installed-pack acceptance. The previous shortage-text overlay and its Page mixin are removed because the selected presentation no longer uses them.

## Earlier review candidates

The preceding local `0.1.2-dev.17` review established fixed footer gutters and an over-item shortage label, subsequently replaced by the spatial bars above. Its original reports and images remain retained. The cookbook Aseprite file gains 66 named reference swatches while preserving the existing six colors and drawing/layer chunks; Aseprite reopens it successfully. That authoring aid is not a live book retexture, theme API, or pixel-approval gate.

The checked development candidate is `0.1.2-dev.16`, source `6849fa8f01bd77e469fce8031288e7a05d26b3e3`. Its [main run](https://github.com/inherent-design/cookery-stock-aid/actions/runs/47642883952) passed Linux, Windows, macOS, documentation, and security checks; all six runner JARs matched the frozen runtime/source pair. It was handed off for candidate intake, not published as a release or certified as an installed modpack. Later documentation edits do not rerun or broaden these tests.

The current development candidate adds page-edge controls, measured left-list wrapping, smaller arrow/count visuals, compact ingredient cells, conservative batch families, and inline Search. Module extraction, additional recipe providers, public release, and pack installation are outside this delivery.

The required build passes 26 loader-range, 78 runtime-admission, 305 ingredient-allocation, and 48 book-geometry/implementation-guard assertions. Seven tooling tests pass. Tests and observers are excluded from the runtime JAR. The implementation guard admits the reviewed upstream classes and refuses a mutated class; this does not qualify every later Diegesis beta or another mod's transformation of the same class.

Three successful actual-client journeys on `0.1.2-dev.15` exercise the changed presentation:

| Check             | Observed scope                                                                                                                                                                                                                                                                                                                   |
| ----------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Inline Search     | Projected Search click, character entry into the original matcher, caret editing, no-match results, retained query after Enter, re-editing, trailing clear/collapse, exact restored ranking, and close/reopen without stale input or inventory changes.                                                                          |
| Search appearance | The Search glyph and expanded field were inspected in the running client. The expanded field keeps its icon origin and height. Its own action tooltip no longer covers the text; the original screenshot was inspected.                                                                                                          |
| Page controls     | Favorite/collection toggles, the Recipe details return glyph, filter modal and keyboard endpoints, Read, Settings return, tooltip clearing, measured paging, explicit Close, same-book reopen, and item preservation.                                                                                                            |
| Compact details   | The real drawer is exercised at 72×96 with Minecraft's initialized font: 21 normal wok, three flexible wok, six normal stockpot, and two flexible stockpot recipes. All use square cells for actual ingredients, visible rounded nutrition, and separate Vessel/Base rows; no ingredient pagination is needed in these examples. |
| Batch safety      | Nine controls use real Cookery constructors in independent recipe managers: proportional repeated-input grouping and refusal of ambiguous sizes, different processing, vessels, outputs/components, or ingredient types. No live recipe replacement or cooking occurs.                                                           |
| Corner hover      | The original resize corner remains discoverable, while passive hover leaves its lift values at zero. A further run changes GUI scale to a 570×320 scaled viewport, retains the query through re-edit/clear, and enters/releases the original native resize hold. This is not a complete physical drag-device test.               |

The successful Search, control, and reflow/resize wrappers exit zero in 27.03, 29.20, and 28.16 seconds. Their final reports pass; all observed process birth identities are independently absent, and desktop access is released before readback. These launches use development outputs and original screen input methods, not an installed modpack or physical OS-device automation.

Earlier `dev.13` checks remain relevant where their source is unchanged. One actual variant-card journey selects the nine-unit egg recipe, displays its nine inputs/result, favorites its concrete recipe ID, and preserves that selection through same-book reopen. A separate malformed-preferences check retains Return all and Settings without publishing substitute defaults. Both are scoped carry evidence, not new tests of every failure combination.

The first inline Search candidate passed functional assertions but its screenshot exposed a tooltip covering the field. That original result remains retained; the later candidate fixes the presentation and adds an explicit assertion. Earlier bridge and observer negatives also remain attributable, including null selection, changed mouse/keyboard focus, intentional favorite NBT changes, moving-row hit coordinates, and rebuilt private Entry identities. The first resize-release assertion checked immediately after the screen event; upstream releases the hold on its next frame. The retained negative and frame-boundary correction distinguish observer timing from a product repair.

The final `0.1.2-dev.16` artwork candidate promotes the accepted Search and Close drawings to Current and labels the former Recipe details drawing Show suggestions. All runtime classes except the Close glyph mapping equal `dev.15`; the layout, matching, and input checks above carry at that boundary. One additional 28.69-second client run passes the same Search/reflow/resize sequence plus an actual click on the final Close bookmark and reopen. Its report passes, original process identities retire, and the final artwork screenshot was inspected. The original hands-on review world, books, settings, and options are restored with all 45 saved-file hashes matching after the automated checks.

## Native book sessions and persistence

Earlier integrated writer/fresh-JVM journeys transfer five eggs into the tray and back once, preserve the book UUID and item components, and retain source/favorite data across ordinary saves. A recipe/tag reload removes one recipe, preserves its unavailable favorite with an explanation, and allows explicit removal before restoring the original pack.

A separate loopback dedicated-server writer and fresh client reconnect exercise the actual network path without reseeding. Book identity/data, five named tray eggs, source, and favorite match the logout snapshot; Return all restores the eggs once. Disconnects leave no active held station or locked slot. The server saves/stops normally, both client wrappers pass, and the test port and owned processes retire. This does not cover authenticated internet connections, abrupt loss, dedicated-server restart durability, or an installed-pack session.

Server checks use original Diegesis operations with embedded test connections. They cover normal/flex matching, quantities and overlapping requirements, vessel/base allocation, Auto/manual sources, revision refusal, favorite limits/removal, capacity refusal, component-preserving transfers, held-slot locking, logout/replacement, death drops, and dimension transition. Inspection never consumes stock or starts cooking. Fake/embedded connections are not graphical or internet tests.

## Settings, errors, and recovery

Earlier checks use the single re:form preferences owner. Invalid raw input does not write or publish; staging does not apply early. Explicit Save produces the reported saved/application outcome, effective values agree with JSON, and a fresh JVM reads them. Older preference files receive absent-field defaults without resetting their other values.

Tilt save/close/reopen controls cover 0, 90, and 42 degrees. A live session retains its original base; reopening uses the saved negative-X tilt with the original animation and unchanged tray. Live tilt is not added by the book extension. Diegesis's existing move/resize/reset remains the size-control path.

Malformed JSON publishes no replacement preferences. Return all remains available; failed Retry preserves the malformed bytes. Explicit repair of the owned fixture followed by Retry recovers the same workflow, clears its obsolete error notice, and returns to the original book. Controlled repair is not an automatic repair or Save. Fixture preferences are restored after process retirement.

## Interface and input

Earlier maintenance checks cover justified missing-ingredient buttons, keyboard endpoints, pointer/focus tooltip separation, narrow filter reflow, settings return, and stable item state. The current page-control journeys extend that evidence to the adapted host. Numerically displayed gains round to one decimal; tiny positive saturation remains nonzero. The optional proportional row retains full/half and fractional silhouette semantics, uncapped tooltip values, and unavailable-data handling. Recording-canvas assertions check calls and geometry, not every rendered pixel.

The same measured left-list layout supplies wrapping, painted positions, hit testing, paging, and selection restoration. Pathological names/notes are bounded with ellipsis and full hover text. Geometry controls and actual loaded names cover the chosen layout; arbitrary translated text, every scale/resource pack, and every future data pack are not certified.

Narration content is inspected, not audio output. Search uses Minecraft's text engine and re:form's public text-buffer contract; it is not a re:form 3D renderer. Exhaustive clipboard, IME, Unicode, assistive-device, and physical mouse/keyboard combinations remain untested.

## Cost and retention

Earlier loaded-index checks cover 375 recipes, independent allocation, cached unchanged publications, 256 refreshes, and 4,096 page reads. They record host-specific costs, not frame-rate or universal timing promises. One eight-reopen control retains bounded native memory keys and observes retired source collection after an explicit GC request; collection timing is not guaranteed.

Persistent book data remains bounded by nine ordinary tray slots and 512 favorite references. Drawing does not scan the recipe manager or change inventory. The client-only bridge has no server action, serializer, cooking, or transfer authority. Existing persistence evidence must not be extended to a changed protocol or schema without new checks.

## Checked build and delivery

The published [initial release](https://github.com/inherent-design/cookery-stock-aid/releases/tag/v0.1.0) and [maintenance release](https://github.com/inherent-design/cookery-stock-aid/releases/tag/v0.1.1) have their own source, clean-build, hosted-run, archive, checksum, and public-download evidence. The maintenance release changed client controls/details without changing recipe or inventory authority. Those release checks do not publish this development candidate.

Historical security review resolved 90 packages, retained twelve disclosed findings in provided libraries, and found no blocking findings or source secrets under the explicit policy. That was not a zero-vulnerability result or an evergreen review. Consult the current [security policy](../security-policy.json); each delivery retains its actual scan outcome.

[Earlier verification at the preceding source revision](https://github.com/inherent-design/cookery-stock-aid/blob/82238d6cc3ed301eb0a519528ced1fc9b6194106/docs/verification.md) preserves detailed historical commands, counts, observations, and limits. Exact development source, artifact identities, original reports, and retained negatives belong to the candidate handoff. Pack source intake, installed bytes, gameplay review, and public delivery remain separate outcomes.
