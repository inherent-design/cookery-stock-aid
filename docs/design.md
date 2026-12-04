# Book design

This guide owns the selected design and current review choices. A first held-book implementation is under development; it is not a public gameplay release. See [verification](verification.md) for observed behavior and limits.

## Recipe discovery

The held book has a persistent ingredient tray and recipe favorites. New books initially select **Auto**. Auto uses tray plus player inventory when the tray is empty, tray only when it contains items, and returns to tray plus inventory when cleared. **Tray only** and **Tray + inventory** are manual choices and remain selected when the tray changes. Existing books preserve their explicit source; they can opt into Auto through the source control.

Suggestions must identify the actual loaded recipe and cooking station. Explain missing ingredients, quantities, required soup base, and serving vessel separately. A selected suggestion shows instructions; cooking and item transfer require separate, explicitly named actions if added later. Never consume ingredients merely to inspect a recipe.

Browse ready recipes and bounded near matches rather than all recipes. Use a configurable missing-ingredient-type limit, with **Ready now** (zero), one, or two as the primary choices; one is the proposed initial default. Count each short ingredient requirement once even when several units are missing, and show its exact quantity deficit. Near matches must use at least some ingredient stock from the selected source, so an empty tray or a vessel alone does not surface unrelated recipes. Keep vessel, soup-base, and station requirements separate from the ingredient quota; available ingredients alone do not establish cooking readiness. Show ready recipes first, then fewer missing types. Respect normal/flex semantics and actual ingredient predicates without reusing the same units across overlapping requirements. Display and open the closest eligible variant explicitly. Favorites remain inspectable regardless of stock. The book has a current browsing filter; Recipe browsing settings owns its saved default through the existing draft/save flow. There is no unrestricted “show all” setting. The initial native candidate uses zero to three, defaulting to one, subject to playtest.

Normal and flex recipes have different matching semantics. Cookery's nine-input capacity is not a requirement for nine different ingredients. Repeated units and ingredient tags must remain meaningful. The tray's size and matching behavior must be justified against the loaded recipe set rather than assuming nine unique ingredients.

## Held interaction and persistence

Use Diegesis's held-station and book APIs for the initial review. Testing can use `/give` after an item is actually registered; no acquisition recipe is selected. “Cookery: Stock-Aid's Cookbook” is a provisional item name. Placement, a block entity/model, and other cooking mods are not initial requirements. After playtest, review whether access remains item-bound or also supports placed or always-available routes, possibly configurably; those routes are not selected implementation yet. Real tray items must be conserved across closing, reopening, death, dimension changes, disconnects, and stack replacement. The server owns mutations; client presentation cannot establish availability or consume items.

Favorites reference recipe IDs, not copied output stacks or executable recipe data. Missing recipes after a reload must remain understandable and removable rather than silently substituting another recipe.

## Initial candidate defaults

The first candidate uses nine stack slots with ordinary stack limits and refuses nested cookbooks. Favorites and explicit source selection belong to each book. Reopening retains the selected mode. Only Auto resolves its effective source from current tray contents; manual modes remain unchanged by transfers or Return all. Matching may use a subset of selected stock, but near matches need some actual ingredient stock. Full-player stock includes inventory, equipment, and offhand items, excluding cookbooks. Return all fills ordinary storage only, preserves the held slot, and refuses the entire operation if space is insufficient.

Actual client preferences are the saved missing-type default, whether the inventory drawer opens with the book, remembered recipe presentation, and detail text size. These choices and the temporary pad/item presentation remain reviewable. Normal/flex recipe entries retain separate identities; grouping their presentation more tightly is still open.

## Remaining review decisions

- Retain or revise the initial tray size, stack limits, and accepted-item rules.
- Whether tray-only suggestions must use every selected ingredient or merely draw from them.
- Reopening behavior for a populated tray, explicit source choices, removing the last item, and clearing the tray.
- Where recipe favorites live and whether they follow an individual book or the player.
- Final near-match defaults/maximum, allocation of overlapping ingredient predicates, and presentation of multiple matching normal/flex recipes.
- Final item name, acquisition, item appearance, access routes, accessibility, and keyboard alternatives to dragging. A single-color generated PNG is only a temporary item placeholder.

Cookery behavior changes or a replacement recipe system are allowed directions for discussion, not selected implementation in this baseline. Fabric, Hands-On Vanilla/Delight, and Farmer's Delight are not initial dependencies.

## Review before expansion

The source-informed cookbook/settings proposal was reviewed; the bounded near-match refinement was accepted. Develop a safe, useful native slice, then hand a fixed artifact and dependency/configuration packet to the modpack owner for an isolated instance and user playtest. Record the user's retain/change/defer decisions before expanding storage, access modes, or major UX. Subsequent selected batches repeat the candidate/playtest boundary. Release qualification remains distinct from a preview, build, or preference approval. The browser proposal remains separate from the native candidate and cannot establish item safety or runtime compatibility.

## Reviewed reading layout

The held book pitches toward the camera, with tray pads placed below it inside the viewport. Recipe-list text is smaller, and ingredient details wrap across measured-height pages. The user accepted the current font size and adjusted tray position. Top-bar/menu alternatives are a separate visual review after this candidate’s handoff; they are not implemented by the reading-layout change.

## Compact cookbook controls

The current selected toolbar keeps Filters, Show favorites or Show suggestions, Favorite recipe, and Actions visible. Filters offers explicit Auto, Tray only, and Tray + inventory choices and the bounded missing-type limit. The source and limit summary stays visible after dismissal. New books default to Auto and new preferences to up to one missing type; saved manual choices and preferences are retained. Actions contains recipe details, narration, Return all to inventory, and Settings. Escape dismisses an open menu before reaching the native book; an outside click dismisses it without activating the book beneath. Keyboard focus returns to the menu trigger after dismissal or the Settings child. Reflow retains action identity rather than a button's changing caption.

Serving vessels use a representative actual ingredient item icon alongside the full requirement text and tooltip. Soup bases use Cookery's registered display stack and its localized name; unregistered or iconless bases retain their resource ID as text. Icons indicate requirements, not verified station contents. There is no nearby-station check or cooking action. The book omits the redundant station-not-checked footer and narration. Shared toolbar symbols remain coordinated with re:form's reusable vocabulary; this does not require a new provider merely to show native item icons.
