# Cookery: Stock-Aid

A held recipe book for discovering what you can cook from the ingredients you have.

The held cookbook, persistent ingredient tray, Cookery suggestions, favorites, and client settings are available for NeoForge. This is an early release: only normal/flex wok and stockpot recipes are indexed, and the book is supplied by command. Integrated and loopback client/server checks cover the workflows below; see [verification](docs/verification.md) for their scope and limits.

## Cookbook workflow

Open the book to browse Cookery recipes available from its tray and your player inventory. New books use **Auto**: an empty tray includes your inventory; adding ingredients uses tray only; clearing it includes inventory again. Choose **Tray only** or **Tray + inventory** for a manual source that stays selected through tray changes. Existing books retain their previous explicit source; select Auto to opt in. Keep tray items and favorite recipes in the book until you remove them.

The book is held and supplied with `/give @s cookery_stock_aid:cookbook`; there is no survival crafting recipe yet. Tray items are real items. Recipe details show ingredient quantities and separate requirements. Selecting a suggestion does not consume ingredients or start cooking.

Suggestions use a missing-ingredient-type limit: Ready only, or up to one, two, or three short types. Several missing units of the same ingredient count once; details retain exact quantities. Near matches use some of your selected stock, and ready stock sorts first. Vessels and soup bases remain separate requirements; the book does not inspect a cooking station. The initial index covers normal/flex wok and stockpot recipes. Other Cookery processors are not yet indexed.

The native book supplies search and page controls. Stock-Aid's compact toolbar keeps Filters and favorites labeled, with direct icon buttons for recipe details, Read recipe, Return all to inventory, and Settings. Hover or keyboard focus reveals each action's full name. Filters has a discrete 0–3 missing-ingredient slider: 0 means Ready only; 1–3 includes recipes missing up to that many ingredient types. The source and missing-type limit remain visible below the buttons. New preferences default to up to one missing type. Tab reaches the controls, Enter activates one, and Escape dismisses an open menu before the native book. Return all refuses when ordinary inventory storage lacks space; it does not delete or drop tray contents. Favorites live on the book. Remember selection restores the selected recipe when reopening that book during the current game session; favorites survive game restarts. Preferences use one re:form draft/save workflow; client preferences do not control server inventory authority. Book tilt is a client preference from 0° to 90°, applied as negative X with a 42° default; save it, then close and reopen the held book.

## Target and dependencies

The only current target is **Minecraft 1.21.1, NeoForge, and Java 21**, with **Kaleidoscope Cookery**, **Diegesis**, and **re:form** on both sides. The exact development pins and admitted version ranges live in [integration](docs/integration.md). No Fabric implementation or additional cooking mod is selected.

Download the mod from [GitHub releases](https://github.com/mannie-exe/cookery-stock-aid/releases). Install it with all three required providers on the client and server. Diegesis beta.21 is the tested build; later numeric betas in the same series are admitted attempts, not verified replacements. Keep the selected Diegesis build the same on both sides. Exact inputs, ranges, and recovery guidance are in [integration](docs/integration.md).

## Documentation

- [Design](docs/design.md): selected player experience and unresolved decisions.
- [Architecture](docs/architecture.md): data, lifecycle, and read/write ownership.
- [Integration](docs/integration.md): upstream APIs, versions, and maintenance.
- [Development](docs/development.md): build, tools, and contribution workflow.
- [Interface](docs/interface.md): interaction and wording guidelines.
- [Verification](docs/verification.md): actual checks and their limits.
- [Publishing](docs/publishing.md): checked-artifact release procedure.
- [Contributing](CONTRIBUTING.md) and [security](SECURITY.md).

## License

Own code is [Apache-2.0](LICENSE). External dependencies and their assets retain their upstream licenses; they are not bundled in the mod JAR. See [NOTICE](NOTICE).
