# Book design

This is the selected design for future implementation, not a description of shipped gameplay.

## Recipe discovery

The held book has a persistent ingredient tray and recipe favorites. Opening it initially uses the tray plus the player's inventory. Adding or changing tray contents switches to tray-only, allowing a player to ask what can be made with particular ingredients. The source control always permits an explicit choice between **Tray only** and **Tray + inventory**.

Suggestions must identify the actual loaded recipe and cooking station. Explain missing ingredients, quantities, required soup base, and serving vessel separately. A selected suggestion shows instructions; cooking and item transfer require separate, explicitly named actions if added later. Never consume ingredients merely to inspect a recipe.

Browse ready recipes and bounded near matches rather than all recipes. Use a configurable missing-ingredient-type limit, with **Ready now** (zero), one, or two as the primary choices; one is the proposed initial default. Count each short ingredient requirement once even when several units are missing, and show its exact quantity deficit. Near matches must use at least some ingredient stock from the selected source, so an empty tray or a vessel alone does not surface unrelated recipes. Keep vessel, soup-base, and station requirements separate from the ingredient quota; available ingredients alone do not establish cooking readiness. Show ready recipes first, then fewer missing types. Respect normal/flex semantics and actual ingredient predicates without reusing the same units across overlapping requirements. Display and open the closest eligible variant explicitly. Favorites remain inspectable regardless of stock. The book has a current browsing filter; Recipe browsing settings owns its saved default through the existing draft/save flow. There is no unrestricted “show all” setting. The prototype's zero-to-three choices are presentation scope, not a decided native maximum.

Normal and flex recipes have different matching semantics. Cookery's nine-input capacity is not a requirement for nine different ingredients. Repeated units and ingredient tags must remain meaningful. The tray's size and matching behavior must be justified against the loaded recipe set rather than assuming nine unique ingredients.

## Held interaction and persistence

Use Diegesis's held-station and book APIs for the initial review. Testing can use `/give` after an item is actually registered; no acquisition recipe is selected. “Cookery: Stock-Aid's Cookbook” is a provisional item name. Placement, a block entity/model, and other cooking mods are not initial requirements. After playtest, review whether access remains item-bound or also supports placed or always-available routes, possibly configurably; those routes are not selected implementation yet. Real tray items must be conserved across closing, reopening, death, dimension changes, disconnects, and stack replacement. The server owns mutations; client presentation cannot establish availability or consume items.

Favorites reference recipe IDs, not copied output stacks or executable recipe data. Missing recipes after a reload must remain understandable and removable rather than silently substituting another recipe.

## Decisions needed before gameplay implementation

- Tray slot count, per-slot limits, and accepted item rules.
- Whether tray-only suggestions must use every selected ingredient or merely draw from them.
- Reopening behavior for a populated tray, explicit source choices, removing the last item, and clearing the tray.
- Where recipe favorites live and whether they follow an individual book or the player.
- Final near-match defaults/maximum, allocation of overlapping ingredient predicates, and presentation of multiple matching normal/flex recipes.
- Final item name, acquisition, item appearance, access routes, accessibility, and keyboard alternatives to dragging. A single-color generated PNG is only a temporary item placeholder.

Cookery behavior changes or a replacement recipe system are allowed directions for discussion, not selected implementation in this baseline. Fabric, Hands-On Vanilla/Delight, and Farmer's Delight are not initial dependencies.

## Review before expansion

Review the source-informed cookbook/settings proposal before committing to substantial implementation. Develop a safe, useful native slice, then hand a fixed artifact and dependency/configuration packet to the modpack owner for an isolated instance and user playtest. Record the user's retain/change/defer decisions before expanding storage, access modes, or major UX. Subsequent selected batches repeat the candidate/playtest boundary. Release qualification remains distinct from a preview, build, or preference approval. No native candidate or gameplay implementation is created by the current visual proposal.
