# Verification

The original [public release](https://github.com/inherent-design/cookery-stock-aid/releases/tag/v0.1.0) is built from tagged source `48bde557`. The later excluded observers recorded below exercised its same twenty-two production classes; they did not replace or republish those release assets. This guide records completed checks and their limits; documentation edits do not rerun or broaden them. Use [testing](testing.md) to prepare a new check. [Earlier qualification notes](https://github.com/inherent-design/cookery-stock-aid/blob/1cd0b0951c0a1a5348f69d7b486b6080729780cc/docs/verification.md) retain the candidate history and original failures.

## Maintenance UI validation (0.1.1)

The client patch replaces the missing-ingredient slider with four justified choices and separates pointer focus from keyboard focus for toolbar tooltips. Dish details add per-item hunger/saturation, remove availability suffixes, put a vessel name below its label, and show only shortages as separate red text. Dependencies, recipe matching, server action IDs, saved keys/defaults, and item authority are unchanged.

The required build passes the 26 loader, 78 provider-admission, and 305 allocation checks; seven tooling tests, artifact inspection, formatting, and workflow syntax also pass. One 69.09-second real-client journey exercises all four choices, equal widths/gaps and full-row alignment, keyboard endpoints, pointer tooltip dismissal, retained keyboard tooltips, narrow layout, Settings return, and tilt save/close/reopen at 0, 90, and 42. Server book state and tray placement remain unchanged. The wrapper exits zero, its observed native PID and wrapper are absent, and desktop access is released; original fixture preferences are restored after retirement.

In the same loaded client, the original drawer is exercised through a 112×150 recording canvas: 28 nutrition rows, 18 separately positioned red shortage rows, and 28 vessel rows pass the layout assertions, including ingredient/footer separation. That is a draw-call/style check, not a pixel assertion. Original normal/narrow filter screenshots and the dish detail screenshot are viewed: the four choices span the row, nutrition appears below the dish, available ingredients have no suffix, and Bowl appears beneath Vessel. The screenshots do not independently certify every missing-row color or every data-pack dish. Nutrition describes the displayed result stack; actual cooking quality and player limits may change restoration.

Earlier server, networking, search, cost, security, and release evidence follows with its original scope. This client patch does not rerun or broaden those historical matrices. Final hosted checks and public artifact identity belong to the release record.

## Nutrition HUD development candidate

The `0.1.2-dev.2` candidate replaces inline nutrition text with supplied Minecraft full/half hunger sprites and a gold saturation silhouette. The earlier `dev.1` square-frame preview remains historical; it was superseded after user review. The current renderer omits empty hunger backgrounds, uses the resource pack's full-hunger alpha boundary, and prepares that outline on resource reload rather than reading textures during drawing. No upstream artwork is bundled and no new provider is required.

The required build, artifact checks, 409 allocation/admission cases, seven tooling cases, docs formatting, and workflow syntax pass. One 38.40-second real-client journey passes the existing filter/focus/reflow/settings/tilt checks and leaves the original book state unchanged. Its final report passes, the observed wrapper/native PIDs are absent, fixture preferences are restored after retirement, and desktop access is released.

The loaded recipe drawer passes its nutrition tooltip and ingredient/footer layout assertions. Five additional inputs exercise the real nutrition drawer on a recording canvas: 12 hunger/12 saturation map to six full symbols with exact tooltip values; 3/0.5 preserves a half hunger icon and clipped fractional saturation; known zero draws no empty icon and retains zero values; 24/22.25 shows the ten-symbol limit plus `+` with uncapped tooltip values; an invalid nonfinite value shows unavailable rather than a false zero. Depth checks put gold above hunger, and texture lookups resolve in the running client. Original normal/narrow screenshots are viewed, including the revised silhouette row. The recording canvas proves commands and values, not hover-device behavior or every pixel; no full-pack, new networking, hot resource-pack replacement, or audio acceptance is inferred. The candidate is for pack/client playtest, not a new public release.

## Numeric nutrition default development candidate

The `0.1.2-dev.3` candidate defaults to two fixed nutrition icons with uncapped numeric gains visible beside them. The proportional row from the preceding qualification is retained as an optional mode. The new `nutrition_numbers` field defaults to true when absent, so existing preference files keep their other values without a migration rewrite. Its original re:form owner handles editing and saving; there is no second serializer or draft.

A 26.86-second native writer starts from the old four-field file, verifies the numeric default without rewriting it, stages Off without applying/writing early, saves through the actual control, and observes the row mode on the same book and a reopened held session. A separate 25.59-second fresh client reads that actual saved false value, chooses Default (On), saves, and observes the numeric summary before and after reopening. Both reports pass; the original book data is unchanged, observed wrapper/native PIDs are absent, desktop access is released, and original fixture preferences are restored afterward. Original numeric, row, and reopened-summary images are viewed.

The required build, 409 admission/allocation checks, seven tooling cases, packaging, docs, and workflow syntax pass. Recording-canvas controls exercise both modes at 12/12, 3/0.5, 0/0, 24/22.25, and invalid nonfinite input. Numeric mode always emits two unit icons with two visible amounts, without relying on a tooltip or capping the numbers; row-mode behavior remains as previously checked. Loaded recipe pages retain ingredient/footer separation in both modes. These are original client/settings and draw-call checks, not an installed pack, audio, or exhaustive layout/resource-pack certification. Pack rollout belongs to its owner.

## Detail readability development candidate

The `0.1.2-dev.6` candidate removes the right-page overall readiness line and adds one-pixel black contours to the full/half nutrition icons and saturation marks. The contours follow the active resource pack’s alpha masks, prepared during resource reload; no Minecraft artwork, square frames, or empty hunger backgrounds are added. Numeric pairs remain the default. Recipe matching, left-list readiness notes, per-ingredient shortages, preferences, book storage, providers, and item authority are unchanged. Base-label reformatting and book-control placement are deferred.

The required build, excluded observer compile, 409 allocation/admission cases, seven tooling tests, and artifact checks pass. One actual client journey completes in 19.33 seconds with a successful final report and normal wrapper exit. The original loaded drawer checks 32 nutrition/vessel rows and 26 red shortage rows with the overall readiness line absent. Ten recording-canvas cases cover numeric and proportional modes, full/half icons, contours behind the sprites, gold above them, zero, fractional/overflow values, and invalid provider values. The original screenshot is viewed: numeric gains remain readable, black contours are visible, and the removed line leaves more space above the ingredients. Book data and fixture preferences stay unchanged. Observed wrapper/native PIDs are absent and desktop access is released before readback.

This is a local candidate qualification, not a public release, full-pack playtest, hot resource-pack replacement check, or new networking/persistence qualification. Diegesis beta.22 was reviewed separately; the build still uses the qualified beta.21 input.

## Coverage at a glance

| Area                       | Recorded coverage                                                                                                            | Detail                                                            |
| -------------------------- | ---------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- |
| Build and release          | Exact dependency inputs, three-OS artifact equality, reproducible assembly, public download checks, and configured security. | [Build and delivery](#checked-build-and-delivery)                 |
| Recipe and item rules      | Matching/allocation controls, authority/refusal, capacity, components, and server lifecycle.                                 | [Server checks](#recipes-and-server-authority)                    |
| Saved books and networking | Integrated save/reopen and actual loopback writer/reconnect.                                                                 | [Sessions and persistence](#native-book-sessions-and-persistence) |
| Client preferences         | Invalid/staged/save/reopen and unavailable-file Retry recovery.                                                              | [Settings and recovery](#settings-errors-and-recovery)            |
| Input and presentation     | Toolbar, discrete filter choices, search, focus, reflow, pose, and inspected images.                                         | [Interface](#interface-and-input)                                 |
| Runtime cost and storage   | Loaded-catalog timings, publication reuse, same-book reopen observations, and owned-state limits.                            | [Cost and retention](#cost-and-retention)                         |

## Checked build and delivery

The selected target is Minecraft 1.21.1, NeoForge 21.1.265, and Java 21. Exact provider inputs and runtime attempt policy are owned by [integration](integration.md). Public re:form binaries, sources, and both published checksum manifests were independently downloaded and checked. The build retains the exact Diegesis beta.21 input; the broader numeric beta stream is admission policy, not runtime qualification of future binaries.

The checked source passes 26 coarse loader cases, 78 provider-aware runtime admission/refusal cases, 305 ingredient-allocation cases against an independent exhaustive oracle, seven tooling cases, and excluded observer compilation. At observer source `30ab1ca`, the required server command runs all thirteen GameTests and reports every required test passing. A normal Gradle exit without an actual test count is insufficient evidence; the original invocation that ran no tests remains a negative.

A clean Git archive, offline and without output caching or copied project outputs, executes all seven assembly tasks and reproduces both JARs byte for byte. Product archives contain only owned runtime/source resources, licenses, and declared metadata; tests and upstream implementations are excluded. All twenty-two runtime classes equal the actual native outputs. The exact-source Linux, Windows, and macOS checks retain identical runtime/source JARs. Tag promotion uses those retained bytes rather than rebuilding. Draft inspection and anonymous public downloads verify both JARs, SHA256SUMS, and ZIP CRCs.

The release security review covers 90 resolved packages, retains twelve disclosed findings in provided runtime libraries, and reports zero blocking findings and source secrets. This is not a zero-vulnerability result. See the exact, expiring [security policy](../security-policy.json) and [publishing contract](publishing.md).

The pack owner separately verifies the public runtime and checksum manifest and completes Main/Studio source, lock, and export intake with the public provider cohort. Installed client/server JARs remain unchanged. Source/export integration is distinct from installed-cohort gameplay, and no instance operation is implied.

## Recipes and server authority

The native server suite uses the original Diegesis station manager and loaded Cookery recipes. Its fake connections exercise server code, not graphical input or real network transport. Representative controls cover:

- Normal/flex wok and stockpot matching, repeated quantities, loaded tag predicates, separate vessel allocation, native soup-base identity, and refusal of a wrong soup base. A unit cannot satisfy overlapping requirements twice. A vessel alone produces no unrelated near matches.
- Auto on empty, populated, and cleared trays; explicit manual choices; exact favorite identity; stale/replayed revisions; unknown actions; invalid references; and unavailable favorite removal.
- Component-preserving transfer, nine tray slots, ordinary stack limits, held-slot locking, nested-cookbook refusal, complete capacity planning, and full-inventory return refusal without partial writes or item loss.
- Held-stack replacement and logout retirement. Native death drops one intact cookbook, and actual dimension transition preserves its contents and retires the old session; these use a real server player with an embedded test transport.
- Favorite capacity: an extra entry at 512 is refused without eviction; removing an unavailable entry frees one slot; a loaded recipe can then occupy it. A stale replay and oversized reference cannot alter the accepted list.

The supported index is normal/flex wok and stockpot recipes. Checks compare representative original matchers and independent allocation cases; they do not certify every possible data pack, other Cookery processor, or actual cooking outcome. Recipe inspection does not start cooking or consume stock.

## Native book sessions and persistence

Integrated writer/fresh-process journeys use original root-screen inventory and scene input. Five eggs move into the tray and back without duplication; source mode, book UUID, favorite, and components survive normal save and a new JVM. Actual recipe/tag reload removes one reviewed recipe, preserves its unavailable favorite with an explanation, and allows explicit removal before restoring the original pack selection.

A separate actual dedicated server binds only to loopback and uses a new owned flat world and offline test profile. The 25.79-second writer passes transfer, Auto/manual source choices, favorite, settings round trip, close/reopen, Return all, and another tray transfer before disconnect. The server retains one book and five named tray eggs with no inventory copy. A separate 19.67-second client reconnects without reseeding. Its book UUID, serialized data, tray stack/components, source, and favorite exactly equal the logout snapshot. Actual Return all restores the five eggs once. Both disconnects leave zero active held stations and no locked slot.

Both client wrappers exit zero; the dedicated server saves and stops normally. Their recorded native PIDs and wrappers are independently absent, the local port is closed, and desktop grants are released before readback. Original tray and fresh-reader screenshots were inspected. This is real local transport with source-output launches, not an installed-JAR or modpack playtest, authenticated internet connection, forced process-loss test, or dedicated-server restart. Separate native child exit codes are unexported.

## Settings, errors, and recovery

The five meaningful preferences use one original re:form owner and draft/save workflow. Native controls retain invalid input without writing or publishing; valid staged edits do not apply early. Save and apply reports `SAVED/APPLIED`, the JSON and effective values agree, the book retains its server state, and a fresh JVM observes the saved preferences. Narrow/reflow checks retain the original editor and show fact/status footers below the corresponding controls. Test values such as missing-two or text-110 are fixture inputs, not new installation defaults.

Actual tilt save/close/reopen controls cover 0, 90, and 42 degrees. The active base stays unchanged until closing; a new held session uses the selected negative-X base with the original animation and unchanged tray. Existing four-field files supply the default tilt without resetting other values. Older tilt checks remain scoped carry through unchanged owned classes; public-provider save/reopen is independently exercised.

The unavailable-file scenario also passes on the public provider. Malformed JSON publishes no substitute preferences; native keyboard Return all conserves five eggs despite that failure. The actual workflow exposes diagnostics and Retry. Failed Retry preserves the exact malformed file. Explicit repair of the owned fixture followed by native Retry recovers the same owner without rewriting the repaired bytes or retaining the obsolete error notice. Returning keeps the original book and items. The 23.97-second wrapper exits zero; its native PID is absent, desktop access is released, and the original fixture preferences are restored only after retirement. Failed and recovered originals were inspected. Controlled file repair is not a Save action or automatic repair.

## Interface and input

Native checks cover the seven direct toolbar controls, full action text for icon tooltips/narration, labeled primary controls, filter-layer tooltip suppression, the discrete missing-type slider, keyboard stepping/endpoints, and captured-pointer dragging/clamping/release. Pointer dragging injects native platform button state through the original overlay; it is not an OS-device test. Initial reverse Tab, forward/reverse wrap, Settings entry/return, focus after reflow, native drawer Escape, and book close/reopen retain the original owner and item state.

The book renders at 110% scale with tray indices 1–9 projecting left to right in the accepted default view. Measured font width decreases for the reviewed long-name sample, ingredient rows wrap over measured-height pages, and actual base/vessel item submissions use their native displays. Long single-line list names can still abbreviate. Native pose, bounds, icons, and original screenshots were inspected. The final summary uses four units of additional left inset and two units of top spacing, with matching wrap and height measurement.

Native search entry types `egg`, narrows 32 suggestions to 19 matching names/identities, and checks Backspace, Control-Backspace, no-match, Enter, clear, Home/End paging, and close/reopen. No-match clears the result list while the right page retains the prior selection. Clearing restores the exact ranking. Serialized book data, inventory components/counts, and cursor stay unchanged. This fixture starts with no favorites; populated favorite persistence has its separate writer/reader evidence.

Input enters native screen methods and pointer projection. Narration content is inspected, not certified audio output. Physical OS input, clipboard/IME/Unicode combinations, keyboard-only native search entry, and exhaustive accessibility are not claimed.

## Cost and retention

The loaded index contains 375 supported recipes. One server profile over 36 legal stock slots measures indexing at about 0.7 ms and missing-limit queries at about 9.6–12.7 ms. A loaded-client observer exercises all four limits, 256 unchanged refreshes, and 4,096 page reads. Unchanged refreshes retain page/match publication and recipe-index identity. Changed-filter refreshes take 1.38–1.67 ms; median unchanged refreshes take 6.9–9.5 µs. Reflective observer/assertion overhead is included. These are specific stock/host observations, not frame-rate, larger-pack, networking, or universal time-budget guarantees.

Owned persistent state is bounded by nine ordinary tray slots and at most 512 favorite references of at most 256 characters accepted through commands. Current cache publications are bounded by the loaded index and unavailable favorites; refresh replaces the prior stock/data snapshot instead of retaining history. One native control performs eight same-book close/reopen cycles, retains the same memory namespace, and observes one native page-memory key and no pick-memory keys throughout. All eight retired source objects are collected after an explicit GC request; collection timing is an observation, not a promised deadline. Book/tray data, inventory, and cursor remain unchanged.

The first retention fixture sends a page key before the reopened book finishes its animation and fails. The corrected observer waits for the actual open state and requires native key acceptance before the same page assertion. Its original negative remains retained; no production repair is attributed to that correction. The passing wrapper exits zero in 39.38 seconds, its native PID and wrapper are absent, and desktop access is released before analysis.

Diegesis owns session-memory maps keyed by distinct books/tabs. The same-book control proves no per-reopen accumulation; it does not establish a global bound across arbitrarily many different books or the whole JVM. No private upstream cache mutation or GC policy is introduced.

## Remaining boundaries

The held give route and plain placeholder are selected initial behavior; survival acquisition, final art, additional processors/access modes, and alternative presentation require a new decision. Future numeric Diegesis betas are compatibility attempts with coherent client/server selection, not qualified upgrades. Full-pack concurrency, every failure combination, abrupt crash/packet-loss durability, internet authentication, uninstall/downgrade safety, every platform's native graphics, and exhaustive accessibility remain outside these checks. Preserve those limits when interpreting the release or extending support.

Commands, fixture ownership, and safe setup belong in [development](development.md) and [testing](testing.md); delivery and public verification belong in [publishing](publishing.md). Do not turn a normal process exit, source comparison, successful corrected observer, or source-only pack intake into a broader gameplay claim.
