# Prepare and publish a release

This guide describes the delivery contract; following it requires separate publication authority. A local handoff, source integration, installation, playtest, upload, and public release are distinct outcomes. Do not change running instances as part of promotion.

## Prepare the source

Choose a unique version in `gradle.properties` before sharing a changed candidate or release. Local development builds can be regenerated while editing; there is no version or artwork-manifest ceremony for each drawing change. Use a compatible maintenance version for compatible changes; do not disguise an API, format, or authority break as a patch. Preserve preceding artifacts and their source identities.

Reconcile [usage](usage.md), compatibility metadata/guard, [verification](verification.md), and the actual changed-consumer checks. Record the tested dependency set, admitted families/qualifiers, known exclusions, and failure recovery. An admission range is not evidence that all its versions work.

The current source resolves public provider artifacts through scoped repositories and exact digests. A future private input must satisfy [reviewed provisioning](development.md#private-provider-inputs) and hosted access before expecting release checks to work. Historical private artifacts are evidence, not public install instructions.

## Review artwork and metadata

Keep the display name, mod ID, description, target, dependencies, support links, and license consistent with the source and README. Describe the features actually included. A shared candidate or public artifact keeps its delivered identity; later art edits belong to the next delivery, not an overwritten download.

The [artwork procedure](development.md#export-and-wire-artwork) owns image paths and NeoForge 1.21.1 behavior. The build automatically packages and declares `assets/logo.png` when present; a header is documentation/release artwork for this target. Ordinary packaging checks make sure a build contains the current files, while release checks verify the artifact being delivered.

Inspect the result where it is used and retain applicable licenses/credits for external sources. Logos, headers, inventory textures, and the open-book scene are separate surfaces. Screenshots should show the delivered build honestly; an export alone does not establish an in-game result.

## Obtain checked artifacts

The [Check workflow](../.github/workflows/build.yml) runs build/package and tooling checks on Linux, Windows, and macOS, plus documentation and configured security gates. Each runner retains a product and source JAR. Push only when authorized, then wait for a successful **main push** run for the exact intended commit; a pull-request or manual success is not the promotion source.

Set an annotated stable `vX.Y.Z` tag that matches `mod_version` and that exact commit. The tag syntax here is a placeholder: replace X, Y, and Z with the selected numeric version. Creating or pushing a tag is a separate authorized action, not a check to run during editing.

## Promote to a draft

The [tag workflow](../.github/workflows/release.yml) invokes `tools/release.py`. Inspect its supported arguments without creating a release:

```sh
python3 tools/release.py --help
```

The helper requires the checked-out commit, tag, and version to agree. It selects the successful exact-source main run, refuses missing/duplicated/expired runner bundles, and requires their product/source membership and bytes to match. It does not rebuild. It creates git-cliff notes, SHA256SUMS, and one draft containing those checked assets.

Only stable tags are supported by this procedure. Prerelease publication needs a separately reviewed route. If `build/release` or a release already exists, including a draft, inspect that attempt; do not remove it or rerun merely because an upload result was uncertain. Never overwrite a public coordinate with different bytes.

## Inspect and publish

Before publishing, inspect the draft's exact source, game/loader, required dependencies, asset membership, hashes, notes, and status. Confirm gameplay acceptance separately from packaging, and keep partial or uncertain outcomes visible. Use the release's actual identity when reconciling an uncertain operation; do not create a competing draft.

Publish only with authority and then verify anonymous metadata/downloads against the retained checked bytes. Upload success does not prove public availability. Keep the public handoff's URLs, digests, tested scope, and rollback/stop boundaries; installation and any later rollout remain separate decisions.

Checks use read-only permissions. Only the promotion job receives contents-write; pull-request builds cannot publish through it. Renovate changes remain reviewed rather than automatically merged. Security reports retain unresolved findings under the [security policy](../SECURITY.md), not blanket suppressions.
