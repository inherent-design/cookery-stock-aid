# Use the cookbook

Install the required [dependencies](integration.md), obtain the book with the [give command](../README.md#install-and-open-the-cookbook), and use it while holding it. The tray stores real items, not ghost copies. Closing the book does not empty it.

## Choose which ingredients to use

Open **Filters** and choose a source:

| Source           | Ingredients considered                                                                                                            |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| Auto             | Tray plus player inventory when the tray is empty; tray only while it contains items. Clearing the tray includes inventory again. |
| Tray only        | Tray items, including an empty tray.                                                                                              |
| Tray + inventory | Tray items plus player inventory, equipment, and offhand. Cookbooks themselves are excluded.                                      |

New books select Auto. Manual choices persist when items are added, removed, or returned. Existing books keep their saved choice; select Auto explicitly to change it.

Expand the inventory drawer, pick up an inventory stack, and select a tray slot to move it into the book. The nine slots use ordinary stack limits and refuse nested cookbooks. **Return all to inventory** plans the whole return before moving anything. It fills ordinary storage, preserves the held slot, and leaves the tray intact if there is insufficient room. It does not use equipment or offhand slots as return destinations.

## Find ready recipes and near matches

The **Missing ingredients upto** row has four evenly distributed buttons, 0 through 3. The selected value has a visible border. **Ready only** at zero requires the ingredients and serving vessel to be available in the selected stock. A positive limit also permits recipes that use some of that stock but are short up to that many ingredient types. Needing two more rice counts as one short type; recipe details show the unit deficit. A vessel alone does not produce unrelated suggestions.

The limit counts ingredient shortages, not soup bases or vessels. Those requirements are shown separately, and stock readiness does not verify station contents. Normal and flexible variants keep separate identities and quantities. Ready stock sorts first, followed by fewer missing types, then result name and recipe ID.

Use the book's search tab and page controls to narrow the suggestions. While typing, Backspace removes one character, Control-Backspace clears the query, and Enter ends typing while retaining the query. Clicking the search tab again clears it. Home and End navigate pages when the book handles those keys. A no-match search clears the list; the right page may retain the previously selected recipe.

## Inspect and save recipes

| Control                           | Effect                                                                |
| --------------------------------- | --------------------------------------------------------------------- |
| Show favorites / Show suggestions | Switch the list without changing the saved favorites.                 |
| Favorite recipe / Remove favorite | Add or remove the selected recipe ID on this book.                    |
| Search recipes                    | Filter the list while typing; clear the query with ×.                 |
| Close cookbook                    | Leave the held book through its original close action.                |
| Read recipe                       | Ask Minecraft's narrator to read the selected recipe's requirements.  |
| Return all to inventory           | Return the tray's real items if the complete transfer fits.           |
| Settings                          | Open client preferences without replacing the book's inventory owner. |

Show favorites sits on the left page’s upper bookmark, Favorite on the right bookmark, and Read on the right outer edge. The right-edge stack holds Close, Search, Filters, Return all, and Settings, with Read below it. All attach to the same page edge. Returning from Favorites uses the Recipe details glyph. Hover for the full action name. A selected favorite has a red bookmark with a pale icon; the taller bookmark’s space is reserved in both states, so the title does not move when toggled. These controls follow the book’s animation and position.

Click Search to expand its bookmark into a text field. Its height and icon position stay fixed. Results update while typing. Enter or Escape leaves editing without clearing a nonempty query; click the field to edit it again. The trailing × clears the query and collapses the field. Text editing uses the same Minecraft input engine as re:form, with caret, selection, and clipboard behavior; exhaustive input-method support is not certified.

Tab moves between actions, Shift-Tab moves backward, and Enter or Space activates the focused action. In the missing-ingredient row, Tab reaches each choice, Left/Right selects the adjacent value, and Home/End selects an endpoint. Pointer hover and keyboard focus remain separate. Escape dismisses Filters before reaching the book; a pinned inventory drawer may consume another Escape before the book closes. On an unreviewed Diegesis book implementation, Stock-Aid retains the native book and flat toolbar instead of applying unchecked private adaptations.

The favorites list shows saved recipes regardless of the current stock or missing-ingredient limit. Favorites remain on the book across saves and game restarts, with a maximum of 512 references. If a recipe disappears after reload, its favorite remains visible as unavailable and can be removed. Remembering the last selected recipe is a separate client preference and lasts only for the current game session.

Recipe details default to two fixed icons with always-visible numeric gains: a plain drumstick followed by **+X** for hunger, then a gold-outlined drumstick followed by **+Y** for saturation. Both icons have a one-pixel black contour following the active resource pack’s silhouette, so they remain visible against the page. The two icons identify the values; their count does not change with the dish. No tooltip is needed to read the amounts, and large/fractional values remain visible. Each pair occupies half the row, with a fixed icon position and the remaining space for its amount. Changing recipes does not move either icon. Human-facing numeric gains round to at most one decimal place; a tiny positive saturation displays `<0.1` instead of zero. The optional row’s tooltip and Read retain the original food value.

Turn **Nutrition numbers** Off in Settings to use the proportional icon row. Its number of positions is the larger of hunger or saturation divided by two and rounded up, with a maximum of ten. Each full symbol represents two points; odd hunger uses a half symbol, and fractional saturation uses a partial outline. Empty hunger backgrounds are omitted; gold-only outlines beyond filled hunger symbols represent additional saturation. The filled icons and saturation marks have black contours without adding empty hunger slots. Hover for exact values, including gains above the ten-symbol limit marked by `+`.

Both modes use per-item values from the displayed recipe result. Cooking quality and player limits can change actual restoration. Unavailable food data is labeled instead of shown as zero. The **Read recipe** action narrates the named hunger and saturation values in either mode.

All four recipe categories use square cells for their actual requirements, in at most three columns. Empty padding is omitted. Hover an item for its name, alternatives, quantity, and shortage. A red **−1** marks a missing input unit; repeated normal ingredients retain separate positions. Flexible cells carry `*`: they describe a required type, while native cooking determines quality. Read supplies the complete requirement list. Vessel and Base have separate labels and values below the inputs. There is no redundant ingredient-page button or overall stock-status banner on the right page.

Strictly equivalent repeated-input batch recipes can share one left-page entry. Its small `+` indicates variants. Click or right-click to open Diegesis’s variant card, then choose a concrete batch. The result count, requirements, readiness, favorite, and remembered selection belong to that exact recipe. Flexible recipes, ambiguous duplicates, and recipes with different processing parameters remain separate.

## Move or enlarge the book

Diegesis already lets you drag empty paper or the cover to move the open book, drag its upper-right cover corner to resize it, and right-click empty paper to reset its size and position. Action tabs keep their own hit areas. Hovering the resize corner alone does not lift the book. The base tilt remains a setting applied on reopening; this adaptation does not add live tilt or replace the native animation. Apparent size also depends on window geometry and Diegesis’s screen fitting, so a report that the book feels far away is not by itself evidence of a GUI-scale defect.

## Change client settings

Open Settings from the book or the mod's registered configuration entry. Edit the retained draft, inspect any validation errors, and use **Save and apply** when ready. Editing alone does not change the saved file or effective preferences.

| Setting                          | Saved key           | Domain and default                     | Applies after saving                                                                             |
| -------------------------------- | ------------------- | -------------------------------------- | ------------------------------------------------------------------------------------------------ |
| Default missing ingredient limit | `missing_types`     | Integer 0 to 3; default 1              | On the book's next update. The Filters buttons change the live browsing limit separately.        |
| Open inventory drawer            | `inventory_open`    | Boolean; default true                  | On reopening the book.                                                                           |
| Remember selected recipe         | `remember_recipe`   | Boolean; default true                  | On reopening; selection memory is session-local.                                                 |
| Recipe detail text size          | `detail_text_size`  | Integer 90 to 120 percent; default 100 | On the book's next update.                                                                       |
| Book tilt                        | `book_tilt`         | Integer 0 to 90 degrees; default 42    | On reopening, as negative-X starting pitch. The animation and tray placement remain independent. |
| Nutrition numbers                | `nutrition_numbers` | Boolean; default true                  | On the book’s next update. On shows two numeric pairs; Off uses the proportional row.            |

The file is `config/cookery_stock_aid/client.json` relative to that client's game directory. Prefer the settings screen for ordinary changes. This is a complete valid example for inspection or deliberate repair:

```json
{
  "schemaVersion": 1,
  "values": {
    "missing_types": 1,
    "inventory_open": true,
    "remember_recipe": true,
    "detail_text_size": 100,
    "book_tilt": 42,
    "nutrition_numbers": true
  }
}
```

`book_tilt` may be omitted to use 42 degrees, and `nutrition_numbers` may be omitted to use the numeric summary. The original four fields remain required. Existing four/five-field files keep their previous values and gain the numeric default without a migration rewrite. Serialization may omit defaulted values, so absence of either key is not evidence that saving failed. These preferences affect presentation, not server recipe policy or item-transfer authority.

## Recover from a problem

If preferences cannot load, Stock-Aid does not silently replace them with defaults. Return all and Settings remain available. Inspect the file diagnostics, preserve the existing file, repair the reported problem, and use **Retry** in the settings document. A failed retry leaves the source unchanged. Restarting after repair is another way to initialize the client; do not assume arbitrary external edits are applied automatically.

If an item action is stale or its outcome is uncertain, inspect the tray and player inventory before repeating it. Keep the book and saved data while investigating. For startup dependency refusal, follow [integration recovery](integration.md#recover-from-startup-refusal).

[Verification](verification.md) records tested input, save/reopen, and lifecycle coverage. Keyboard-only search entry, all IME/clipboard combinations, and audio output are not certified by those checks.
