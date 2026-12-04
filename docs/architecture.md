# Architecture

## Runtime

`StockAid` checks mandatory runtime admission before registering `Cookbook`, its unstackable item, and the server-owned Diegesis station. Physical-client setup adds the public Diegesis scene/book interfaces and re:form preferences. No cooking override or new network channel is registered. `src/integrationContract` and the separate `src/nativeTest` mod are excluded from distributed product/source JARs.

## Ownership

Cookery owns loaded recipes, native station matching, cooking, quality, and outputs. Stock-Aid reads those recipes to publish suggestions; it must not claim that a suggestion executed a native recipe. Normal/flex precedence and stockpot requirements remain visible.

Diegesis owns the held station's slot transport, open/close lifecycle, and synchronized station state. Stock-Aid supplies its schema, rules, cached suggestion model, source selection, and favorites. Persistent source mode is Auto, Tray only, or Tray + inventory. Auto derives its effective source from tray occupancy without rewriting the selected mode; manual choices and older books’ explicit choices remain unchanged by tray edits. Persistent mutations must use the public state API under that lifecycle. Do not save a second copy over an active station's state.

Diegesis also owns session-local book selection memory. Stock-Aid waits for the synchronized book UUID and preferences before opening the native book, then lets that memory restore the selection when enabled. When disabled, opening selects the first suggestion. Automatic fallback after a recipe disappears applies after restoration. Neither selection memory nor a client preference writes persistent server book data; favorites, tray items, and explicit source remain on the book.

The server owns real item transfers and validates each command against the current player, book, source mode, recipe manager, and available stock. The client owns camera/book presentation and ephemeral interaction. An old suggestion is not authorization to move an item after inventory or recipes changed.

The client rebuilds its index on recipe updates and republishes immutable suggestions on relevant stock, source, preference, or favorite changes. `IngredientAllocation` uses bounded bipartite allocation to minimize short ingredient types without spending an inventory unit twice. Flex input deduplicates item identity as Cookery does; serving vessels reserve separate physical units. The initial index covers the four normal/flex wok/stockpot types; other native processors remain pending coverage. Render the published results; do not enumerate the recipe manager or invoke side effects during drawing. Cache identity must account for recipe reload, inventory/tray changes, source selection, and player/book replacement.

## Lifecycle and failure

Closing or losing a held station must release its session without deleting items or favorites. Handle disconnect, death, dimension change, held-stack replacement, reload, and invalid commands explicitly. Refusal before mutation and uncertainty after mutation are different outcomes. Do not automatically retry a possibly completed transfer.

Keep payloads bounded, recipe references server-resolved, and client requests effect-specific. No arbitrary class names, code, remote recipe downloads, or unrestricted NBT writes belong in an interaction packet.

## Configuration

re:form supplies shared configuration forms, editing workflows, validation/review presentation, and retained drafts. Stock-Aid declares its actual client settings on one file owner and composes them through the shared workflow. Do not add a parallel serializer or a second draft to make a screen work. Client presentation preferences must not grant authority to transfer items or change server recipe policy. The client document declares the missing-type default, opening inventory drawer, remembered recipe, detail text size, and defaulted Book tilt. Tilt applies when a new held scene opens; publishing a future scene definition does not mutate the current scene or replace Diegesis animation. `ClientFileSettings` owns serialization, publication, and conditional saves; `ClientEditingWorkflow` owns the retained editor. Structured setting facts declare client applicability and actual immediate or view-reopen timing. Unknown/unavailable preferences do not become a hidden fallback configuration.

If preferences are unavailable, keep item recovery separate from recipe presentation. Return all and Settings remain accessible, and an item-action result stays visible alongside the preferences warning. Rendering and layout use the same feedback text. The shared workflow reveals unavailable-file diagnostics and an admitted Retry action without inventing defaults or opening another editor. Failed Retry preserves the malformed source; explicit source repair followed by Retry can recover the same owner and workflow. Current diagnostics must replace obsolete error narration after recovery. The original negative and corrected consumer checks are retained in [verification](verification.md).
