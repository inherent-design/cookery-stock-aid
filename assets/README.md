# Artwork sources

These are transparent, editable Aseprite templates, not selected artwork. Each has one RGBA frame and one named drawing layer. Logo and header dimensions match the shared project branding format; the item canvas uses Minecraft's 16×16 texture size.

| Source                                             | Canvas | Purpose                                     |
| -------------------------------------------------- | ------ | ------------------------------------------- |
| [logo.aseprite](logo.aseprite)                     | 32×32  | Project symbol and potential mod-menu logo. |
| [header.aseprite](header.aseprite)                 | 128×32 | Project header or wordmark.                 |
| [items/cookbook.aseprite](items/cookbook.aseprite) | 16×16  | Cookbook inventory/held-item texture.       |

## Edit and preview

Open the source in Aseprite and draw on its named layer. Keep transparency, the canvas dimensions, and crisp pixel edges. Save the editable `.aseprite` file; do not replace it with a flattened PNG.

From the repository root, with the Aseprite command-line executable on PATH:

```sh
mkdir -p .cache/artwork-preview
aseprite --batch assets/logo.aseprite --save-as .cache/artwork-preview/logo.png
aseprite --batch assets/header.aseprite --save-as .cache/artwork-preview/header.png
aseprite --batch assets/items/cookbook.aseprite --save-as .cache/artwork-preview/cookbook.png
```

On macOS, the installed executable can be invoked as `"/Applications/Aseprite.app/Contents/MacOS/aseprite"` instead of `aseprite`. These commands run without opening the editor UI. Preview exports are ignored, and the normal Gradle build does not require Aseprite.

## Adopt selected artwork

Do not export these blank templates over the runtime assets. Once the cookbook art is selected, export its 16×16 PNG to `src/main/resources/assets/cookery_stock_aid/textures/item/cookbook.png`. The existing `models/item/cookbook.json` already references that location through `minecraft:item/generated`. Verify the packaged PNG and check inventory, dropped, and held views when adopting it. Preserve previous released artwork and its source identity.

The logo and header have no runtime target yet. A later selected mod-menu logo needs a PNG resource and a matching `logoFile` declaration in `neoforge.mods.toml`; the header is for documentation or distribution presentation. Keep editable sources here rather than in `src/main/resources`. Only deliberately exported runtime resources should be packaged.

## Item rendering and the open book

The item currently uses a generated 2D model. Diegesis draws the open cookbook as a separate 3D station scene with its own book behavior, pose, and tray. Changing this item texture does not reskin that scene or change its animation.

The pinned Diegesis API supports scene models/meshes and item shapes, but those do not automatically turn the animated open book into an inventory or held-item model. A distinct 3D item would require an authored model and its own integration/review. The 2D texture is the selected authoring path here.

Own artwork follows the repository's Apache-2.0 license. Incorporating external artwork requires its actual license and attribution; neither the template nor the source format grants rights to another project's assets.

## Book control glyphs

The user-selected 12×12 Search and Close drawings are exported as white, transparent tintable PNGs under `src/main/resources/assets/cookery_stock_aid/textures/gui/icons/`. Their exact rows, selected workshop copies, Current revision, license, and digests are in `stock-aid-provenance.json`. Keep the source record with future exports. The ten upstream control glyphs retain their separate `provenance.json`, license, and notice.

The Favorites tab uses the existing `recipe-details.png` glyph to return to suggestions. Its workshop label is **Show suggestions**; its stable asset ID and accepted pixels are preserved. There is no separate details-page control. Search keeps the same icon origin in its collapsed bookmark and expanded input.
