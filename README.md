# Cookery: Stock-Aid

A held recipe book that suggests Cookery recipes from the ingredients you have. Keep real items in its nine-slot tray, find recipes that need only a few more ingredients, and save favorites on the book.

Stock-Aid supports normal and flexible wok and stockpot recipes. Browsing does not consume ingredients or start cooking, and the book does not check a nearby cooking station.

<a id="target-and-dependencies"></a>

## Install and open the cookbook

Use Minecraft **1.21.1**, **NeoForge**, and **Java 21**. Install Stock-Aid, **Kaleidoscope Cookery**, **Diegesis**, and **re:form** on both the client and server. Download Stock-Aid from [GitHub releases](https://github.com/inherent-design/cookery-stock-aid/releases), and check the [dependency versions and update policy](docs/integration.md) before changing providers.

The cookbook has no survival crafting recipe. With cheats or operator permission, run this in player chat:

```mcfunction
/give @s cookery_stock_aid:cookbook
```

Hold the book and use it, normally with right-click. A new book uses **Auto**: an empty tray includes your player inventory; adding ingredients switches its effective source to tray only; clearing it includes inventory again. Manual source choices stay selected through tray changes.

Open **Filters** to choose the source and allow up to three missing ingredient types. The default is one; zero shows ready stock only. Search while typing, save favorites, and inspect compact ingredient grids. Favorites and tray contents stay on the book. **Return all to inventory** moves tray items back only when ordinary inventory storage has enough room.

<a id="cookbook-workflow"></a>

## Use and configure it

The [player guide](docs/usage.md) covers item transfers, search, favorites, controls, the client settings, and recovery. Settings use re:form's draft/save workflow. Book tilt defaults to 42 degrees forward and applies after closing and reopening the book.

Other Cookery processors, placed workstations, and final item art are outside the current feature set. [Verification](docs/verification.md) distinguishes checked behavior, compatibility attempts, and remaining test limits.

<a id="documentation"></a>

## Documentation and support

| Task                                               | Guide                                                                                          |
| -------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| Use the book or change settings                    | [Player guide](docs/usage.md)                                                                  |
| Choose dependencies or investigate startup refusal | [Integration](docs/integration.md)                                                             |
| Build or contribute                                | [Development](docs/development.md), [Contributing](CONTRIBUTING.md)                            |
| Understand ownership and implementation contracts  | [Architecture](docs/architecture.md), [Developer reference](docs/developer-api.md)             |
| Run specialized checks                             | [Testing](docs/testing.md)                                                                     |
| Review design decisions, wording, or evidence      | [Design](docs/design.md), [Interface](docs/interface.md), [Verification](docs/verification.md) |
| Prepare a release                                  | [Publishing](docs/publishing.md)                                                               |

Report reproducible bugs through [GitHub issues](https://github.com/inherent-design/cookery-stock-aid/issues). Include versions, the source mode, expected and observed behavior, and relevant logs. Report vulnerabilities privately using the [security policy](SECURITY.md).

## License

Own code is [Apache-2.0](LICENSE). Dependencies and their assets retain their upstream licenses and are not bundled in the mod JAR. Reviewed interface artwork retains its original license, notice, and provenance. See [NOTICE](NOTICE).
