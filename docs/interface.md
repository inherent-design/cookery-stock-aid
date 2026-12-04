# Interface writing and interaction

Use familiar words, sentence case, and short action names that describe their effects. Use **Auto**, **Tray only**, **Tray + inventory**, **Favorite recipe**, **Remove favorite**, and **Return all to inventory** consistently. Explain whether clearing returns real items; do not imply deletion or execute an unspecified destructive action. [Design](design.md) owns the accepted menu grouping and defaults.

Keep inspecting a recipe, selecting ingredients, saving a favorite, transferring items, and cooking distinct. A suggested recipe is not a completed dish. Show source mode and missing requirements in text, not color alone. Keep stable recipe IDs and diagnostic codes separate from editable labels; expose technical detail when useful for recovery.

Provide keyboard alternatives to dragging, visible focus, readable scaling, and useful narration. Preserve the current recipe, draft input, and keyboard focus when a validation error occurs. Keep actionable feedback near its control and available after a transient notification disappears.

Report the outcome and affected item or recipe first. Explain the cause and a safe next action. Preserve partial results and uncertainty: if a transfer may have succeeded, inspect the tray and inventory before offering a retry. Cancellation does not imply rollback.

Derive UI, logs, and structured reports from the same facts. Keep progress off JSON stdout. Do not replace unavailable, empty, stale, and failed results with one generic success or backend phrase such as “no qualified value details.”

## Icons and fallback

The shared icon vocabulary is a presentation enhancement. Reuse a suitable existing symbol when its meaning matches; otherwise omit the optional glyph or leave its reserved slot empty while keeping the visible action/state label, focus, tooltip, and narration usable. Do not create a blank unlabeled button, repurpose a misleading symbol, or introduce a private icon library to bridge the wait. The four selected icon-only actions (Details, Read recipe, Return all to inventory, and Settings) retain their full names in tooltips and keyboard narration. Other toolbar controls keep visible labels. An icon's absence must not disable a working action or hide a requirement. Preserve disabled and selected states in text as well as presentation.

Keep the favorites collection distinct from adding or removing the selected recipe's favorite. Return all to inventory moves real items and must not resemble an Undo command. Source icons may supplement Auto and its effective source, but cannot replace the words or the missing-type count. Filters, recipe details, narration, and Settings need consistent action meanings across sizes; the reviewed 12×12 artwork ships in Stock-Aid’s resource namespace with its original license, notice, and provenance. Native button labels retain their full narration text. Icons use the native foreground tint, including disabled contrast, and keep their pixel dimensions; labeled controls retain their text. Auto has no dedicated glyph; there is no Actions menu or toolbar tilt control. Tooltips render after the active layer, and an open Filters panel suppresses toolbar tooltips. This asset-only integration does not change the re:form dependency.

Vessel and soup-base icons show actual Cookery/Minecraft items, not generic setting-status symbols. Keep requirement names, quantities, and availability alongside them. Preserve the registered ID as text when a base has no usable display item; icons alone cannot establish that a cooking station is ready. See [integration](integration.md) for the display API and [verification](verification.md) for the checked scope.
