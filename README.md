# Cookery: Stock-Aid

A held recipe book for discovering what you can cook from the ingredients you have.

**Development baseline:** the repository contains a NeoForge mod entry point, pinned Cookery, Diegesis, and re:form dependencies, and compile-only integration checks. The book, ingredient tray, recipe suggestions, and favorites are planned; this build does not add gameplay yet.

## Intended experience

Open the book to browse Cookery recipes available from its tray and your player inventory. Add ingredients to the tray to focus on those ingredients; changing the tray switches the source to tray-only. Switch between **Tray only** and **Tray + inventory** explicitly whenever needed. Keep tray items and favorite recipes in the book until you remove them.

The initial test book is held and supplied with `/give` once registered; acquisition and any later placed or always-available access remain review decisions. Tray items are real items. The first implementation will explain how to make a selected recipe; selecting a suggestion must not consume ingredients or start cooking.

## Target and dependencies

The only current target is **Minecraft 1.21.1, NeoForge, and Java 21**, with **Kaleidoscope Cookery**, **Diegesis**, and **re:form** on both sides. The exact development pins and admitted version ranges live in [integration](docs/integration.md). No Fabric implementation or additional cooking mod is selected.

There is no gameplay release to install yet. Build the development JAR with `./gradlew check build`; see [development](docs/development.md) for prerequisites and checks.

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
