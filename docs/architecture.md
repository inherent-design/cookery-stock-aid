# Architecture

## Current baseline

`StockAid` is the NeoForge entry point. It registers no items, stations, packets, recipe overrides, or client screens. `src/integrationContract` compiles selected upstream API calls but is excluded from the product and source JARs. The baseline is deliberately one native target rather than a copied multi-loader scaffold.

## Planned ownership

Cookery owns loaded recipes, native station matching, cooking, quality, and outputs. Stock-Aid will read those recipes to publish suggestions; it must not claim that a suggestion executed a native recipe. Normal/flex precedence and stockpot requirements remain visible.

Diegesis owns the held station's slot transport, open/close lifecycle, and synchronized station state. Stock-Aid will supply its schema, rules, suggestion model, source selection, and favorites. Persistent mutations must use the public state API under that lifecycle. Do not save a second copy over an active station's state.

The server owns real item transfers and validates each command against the current player, book, source mode, recipe manager, and available stock. The client owns camera/book presentation and ephemeral interaction. An old suggestion is not authorization to move an item after inventory or recipes changed.

Build a cached recipe index on recipe reload and immutable suggestions on relevant state changes. Render those published results; do not enumerate the recipe manager or invoke side effects during drawing. Cache identity must account for recipe reload, inventory/tray changes, source selection, and player/book replacement.

## Lifecycle and failure

Closing or losing a held station must release its session without deleting items or favorites. Handle disconnect, death, dimension change, held-stack replacement, reload, and invalid commands explicitly. Refusal before mutation and uncertainty after mutation are different outcomes. Do not automatically retry a possibly completed transfer.

Keep payloads bounded, recipe references server-resolved, and client requests effect-specific. No arbitrary class names, code, remote recipe downloads, or unrestricted NBT writes belong in an interaction packet.

## Configuration

re:form supplies shared configuration forms, editing workflows, validation/review presentation, and retained drafts. Stock-Aid will declare actual settings and their existing file/native owner, then compose that form through the shared workflow. Do not add a parallel serializer or a second draft to make a screen work. Client presentation preferences must not grant authority to transfer items or change server recipe policy. No settings fields or configuration entry are registered in this baseline; the compile-only configuration probe uses an already-owned form rather than manufacturing a dummy setting.
