# Book design

This guide owns the current design, accepted review choices, and remaining decisions. The held cookbook is implemented and locally qualified as an unreleased development candidate. See [verification](verification.md) for observed behavior and limits; a user preference approval does not expand that tested scope.

## Recipe discovery

The held book has a persistent ingredient tray and recipe favorites. New books initially select **Auto**. Auto uses tray plus player inventory when the tray is empty, tray only when it contains items, and returns to tray plus inventory when cleared. **Tray only** and **Tray + inventory** are manual choices and remain selected when the tray changes. Existing books preserve their explicit source; they can opt into Auto through the source control.

Suggestions must identify the actual loaded recipe and cooking station. Explain missing ingredients, quantities, required soup base, and serving vessel separately. A selected suggestion shows instructions; cooking and item transfer require separate, explicitly named actions if added later. Never consume ingredients merely to inspect a recipe.

Browse ready recipes and bounded near matches rather than all recipes. The missing-ingredient-type choices are **Ready now** (zero) and up to one, two, or three; the accepted starting default is one. Preserve a previously saved default. Count each short ingredient requirement once even when several units are missing, and show its exact quantity deficit. Near matches must use at least some ingredient stock from the selected source, so an empty tray or a vessel alone does not surface unrelated recipes. Keep vessel, soup-base, and station requirements separate from the ingredient quota; available ingredients alone do not establish cooking readiness. Show ready recipes first, then fewer missing types. Respect normal/flex semantics and actual ingredient predicates without reusing the same units across overlapping requirements. Display and open the closest eligible variant explicitly. Favorites remain inspectable regardless of stock. The book has a current browsing limit; configuration owns its saved default through the existing draft/save flow. There is no unrestricted “show all” setting.

The current supported index covers normal/flex wok and stockpot recipes. Those variants keep separate identities and native matching semantics. Cookery's nine-input capacity is not a requirement for nine different ingredients. Repeated units and ingredient tags remain meaningful. Other processors and changing Cookery's recipe system are separate scope decisions.

## Held interaction and persistence

Use Diegesis's held-station and book APIs. The registered test item is supplied with `/give @s cookery_stock_aid:cookbook`; no acquisition recipe is selected. “Cookery: Stock-Aid's Cookbook” is a provisional item name. The selected experience is held-only. Placement, a block entity/model, other cooking mods, and extra access routes are not work to invent while awaiting icons. Any later access expansion needs its own review. Real tray items must be conserved across closing, reopening, death, dimension changes, disconnects, and stack replacement. The server owns mutations; client presentation cannot establish availability or consume items.

Favorites reference recipe IDs, not copied output stacks or executable recipe data. Missing recipes after a reload must remain understandable and removable rather than silently substituting another recipe.

## Current state and settings

The tray uses nine stack slots with ordinary stack limits and refuses nested cookbooks. Favorites and explicit source selection belong to each book. Reopening retains the selected mode. Only Auto resolves its effective source from current tray contents; manual modes remain unchanged by transfers or Return all. Matching may use a subset of selected stock, but near matches need some actual ingredient stock. Full-player stock includes inventory, equipment, and offhand items, excluding cookbooks. Return all fills ordinary storage only, preserves the held slot, and refuses the entire operation if space is insufficient.

Actual client preferences are the saved missing-type default, whether the inventory drawer opens with the book, remembered recipe presentation, and detail text size. They use one flat document; no extra third-level configuration headings are selected. Remembered selection is session-local presentation memory, while favorites and tray contents survive their qualified saved-book boundary. Normal/flex recipe entries retain separate identities; tighter grouping is a possible later presentation change, not a required new feature.

## Remaining review decisions

- Final item label/art and acquisition for ordinary gameplay. The give route and temporary item placeholder are development choices, not final art or a selected survival recipe.
- Any requested change to the current nine-slot rules, subset matching, or separate normal/flex presentation. Their implemented behavior is specified above; a possible revision is not evidence that it remains unimplemented.
- The final supported accessibility and gameplay qualification scope, including keyboard item interaction, search, and connected-client lifecycle behavior.

Source reopening/clearing, book-owned favorites, Auto/manual behavior, the missing-one default, Compact menus, and the accepted reading layout are resolved current decisions. Change them only for a concrete defect or a further user decision.

Cookery behavior changes or a replacement recipe system are allowed directions for discussion, not selected implementation in this baseline. Fabric, Hands-On Vanilla/Delight, and Farmer's Delight are not initial dependencies.

## Review before expansion

The cookbook proposal, bounded near matches, reading layout, Auto behavior, and Compact menus have been reviewed. Hand fixed qualified artifacts and their dependency/configuration packet to the modpack owner for the selected original DEV/server pair; create no extra review instance by default. Record further retain/change/defer decisions before expanding storage, access modes, or major UX. Release qualification remains distinct from a preview, build, or preference approval. Browser previews cannot establish item safety or runtime compatibility.

## Reviewed reading layout

The held book starts at a 42° forward pitch (−42° on X), with tray pads placed below it inside the viewport. The client Book tilt preference accepts 0–90 degrees and applies on a new held session after closing and reopening the book; it does not change the tray or replace Diegesis’s animation. Existing preference files without this new field use 42 degrees while retaining their other values. Recipe-list text is smaller, and ingredient details wrap across measured-height pages. The user accepted the current font size and adjusted tray position. Persistent tray indices read 1–9 left to right in the default held view; this is a visual assignment of the same slots, not a rewrite of saved items. An arbitrary user-rotated camera is not a reading-order guarantee.

The user subsequently requested a 10% book-only size increase. The book node now scales uniformly to 110%, including its pages, text, and hit space. Tray nodes, positions, scale, and item bindings remain independent and unchanged. This is the initial size adjustment for review, not an additional configuration field or a tray resize.

## Compact cookbook controls

The toolbar keeps Filters, Show favorites or Show suggestions, and Favorite recipe or Remove favorite as labeled buttons. Recipe details, Read recipe, Return all to inventory, and Settings are direct icon-only buttons with their full action text in tooltips and narration. There is no Actions popup or tilt button. The tooltip belongs to the current layer and draws after its content; toolbar tooltips do not appear through the open Filters panel.

Filters offers explicit Auto, Tray only, and Tray + inventory choices and a discrete missing-type slider from 0 to 3. Zero is Ready only; 1–3 means up to that many missing ingredient types. Click or drag the slider; focused Left/Right moves one step, and Home/End selects the endpoints. This changes the current browsing limit, not its saved default. The source and limit summary stays visible after dismissal. New books default to Auto and new preferences to up to one missing type; saved manual choices and preferences are retained. Escape dismisses Filters before reaching the native book; an outside click dismisses it without activating the book beneath. Focus returns to Filters after dismissal and to Settings after its child screen. Reflow retains action identity rather than a changing caption.

Serving vessels use a representative actual ingredient item icon alongside the full requirement text and tooltip. Soup bases use Cookery's registered display stack and its localized name; unregistered or iconless bases retain their resource ID as text. Icons indicate requirements, not verified station contents. There is no nearby-station check or cooking action. The book omits the redundant station-not-checked footer and narration. Reviewed shared toolbar symbols retain full accessible action names in the owned resource namespace; license and provenance are retained. This asset-only adoption leaves the provider tuple unchanged.

## Remaining qualification

Keep the accepted controls and [interface fallback](interface.md#icons-and-fallback). Continue evidence-driven gameplay and accessibility checks against the existing supported API. The remaining qualification work is connected-client lifecycle/item conservation, representative search and keyboard item access, and actual client cache/cost behavior; the existing [verification](verification.md) must determine which cases are still missing rather than trigger an unchanged matrix.

Hosted delivery needs the exact provider input and compatible release procedure described in [publishing](publishing.md#current-private-input-limit). Public provider availability or a reviewed trusted input route can block that gate; optional glyphs do not block the cookbook's independent behavior. Acquisition/final art and additional recipe/access scope remain explicit design or release decisions. Do not add speculative features to fill the wait.
