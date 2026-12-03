# Book design

This is the selected design for future implementation, not a description of shipped gameplay.

## Recipe discovery

The held book has a persistent ingredient tray and recipe favorites. Opening it initially uses the tray plus the player's inventory. Adding or changing tray contents switches to tray-only, allowing a player to ask what can be made with particular ingredients. The source control always permits an explicit choice between **Tray only** and **Tray + inventory**.

Suggestions must identify the actual loaded recipe and cooking station. Explain missing ingredients, quantities, required soup base, and serving vessel separately. A selected suggestion shows instructions; cooking and item transfer require separate, explicitly named actions if added later. Never consume ingredients merely to inspect a recipe.

Normal and flex recipes have different matching semantics. Cookery's nine-input capacity is not a requirement for nine different ingredients. Repeated units and ingredient tags must remain meaningful. The tray's size and matching behavior must be justified against the loaded recipe set rather than assuming nine unique ingredients.

## Held interaction and persistence

Use Diegesis's held-station and book APIs. Do not require placement, a block entity, a block model, or another cooking mod. Real tray items must be conserved across closing, reopening, death, dimension changes, disconnects, and stack replacement. The server owns mutations; client presentation cannot establish availability or consume items.

Favorites reference recipe IDs, not copied output stacks or executable recipe data. Missing recipes after a reload must remain understandable and removable rather than silently substituting another recipe.

## Decisions needed before gameplay implementation

- Tray slot count, per-slot limits, and accepted item rules.
- Whether tray-only suggestions must use every selected ingredient or merely draw from them.
- Reopening behavior for a populated tray, explicit source choices, removing the last item, and clearing the tray.
- Where recipe favorites live and whether they follow an individual book or the player.
- Sorting and missing-ingredient presentation, including multiple matching normal/flex recipes.
- Book acquisition, item appearance, accessibility, and keyboard alternatives to dragging.

Cookery behavior changes or a replacement recipe system are allowed directions for discussion, not selected implementation in this baseline. Fabric, Hands-On Vanilla/Delight, and Farmer's Delight are not initial dependencies.
