# Interface writing and interaction

Use familiar words, sentence case, and short action names that describe their effects. Use **Tray only**, **Tray + inventory**, **Favorite**, **Remove favorite**, and **Return all to inventory** consistently when those controls are implemented. Explain whether clearing returns real items; do not imply deletion or execute an unspecified destructive action.

Keep inspecting a recipe, selecting ingredients, saving a favorite, transferring items, and cooking distinct. A suggested recipe is not a completed dish. Show source mode and missing requirements in text, not color alone. Keep stable recipe IDs and diagnostic codes separate from editable labels; expose technical detail when useful for recovery.

Provide keyboard alternatives to dragging, visible focus, readable scaling, and useful narration. Preserve the current recipe, draft input, and keyboard focus when a validation error occurs. Keep actionable feedback near its control and available after a transient notification disappears.

Report the outcome and affected item or recipe first. Explain the cause and a safe next action. Preserve partial results and uncertainty: if a transfer may have succeeded, inspect the tray and inventory before offering a retry. Cancellation does not imply rollback.

Derive UI, logs, and structured reports from the same facts. Keep progress off JSON stdout. Do not replace unavailable, empty, stale, and failed results with one generic success or backend phrase such as “no qualified value details.”
