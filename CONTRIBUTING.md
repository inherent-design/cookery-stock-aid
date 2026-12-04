# Contributing

Start with [development](docs/development.md), then read the guide that owns your change. Discuss changes to recipe semantics, item ownership, storage, or access modes before implementing a competing design. Small corrections can go directly to a pull request.

## Make a focused change

Preserve unrelated work, serialized IDs, diagnostic codes, licenses, and useful evidence. Keep server item authority, client presentation, and the original settings owner distinct. [Architecture](docs/architecture.md) and [developer reference](docs/developer-api.md) define those boundaries; [interface](docs/interface.md) defines writing and interaction rules.

Use Conventional Commits, for example `fix(book): preserve selection on reopen` or `docs: explain source modes`. Explain the problem, resulting behavior, actual checks, and remaining limits in the pull request. Do not commit credentials, dependency binaries, personal saves/instances, or upstream material without reviewed permission and attribution.

## Verify the affected boundary

Run the [build and local checks](docs/development.md#build-from-source) relevant to the change. Behavior changes need representative positive and refusal/failure cases through their real owner; a build or screenshot alone does not establish item conservation or persistence. Keep a failed observer result separate from a product defect and retain the original evidence when correcting a fixture.

For documentation-only work, check source claims, examples, formatting, local links/anchors, navigation, and the final diff. Do not rebuild or replace a frozen product for prose changes. Dependency changes follow [integration](docs/integration.md#update-a-dependency); release work follows [publishing](docs/publishing.md). Neither a contribution nor a passing check authorizes publication or live-instance changes.

## Keep documentation maintainable

Give each fact one owner: README introduces the mod, usage explains player tasks/settings, design records decisions, architecture/API reference define contracts, integration owns dependency policy, development/testing own procedures, verification owns results, and publishing owns delivery. Link to those owners instead of copying a second specification. Keep Markdown prose unwrapped and headings in sentence case.

Contributions are submitted under Apache-2.0. Preserve provenance and notices for permitted third-party material; this license does not grant rights to upstream assets. Report vulnerabilities using [Security](SECURITY.md), without posting an exploit or secret publicly.
