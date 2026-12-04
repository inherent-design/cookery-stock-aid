# Contributing

Read [development](docs/development.md), then the guide that owns the affected behavior. Discuss changes to recipe matching, ingredient ownership, or the book interaction before implementing a competing design. Small corrections can go directly to a pull request.

Use Java 21 and the checked-in Gradle Wrapper. Run `./gradlew --no-daemon check build`, `mise run check:docs`, `mise run check:ci`, and `python3 -m unittest discover -s tools/tests -v`. Dependency or delivery changes also need their corresponding security or release-tool checks. A build is not evidence of working native item interaction.

Keep changes focused and preserve unrelated work. Use Conventional Commits, such as `feat(book): add source selection` or `docs: explain recipe matching`. Explain the changed behavior, actual checks, and remaining limits in the pull request. Do not commit dependency JARs, credentials, personal instances, worlds, or upstream material without reviewed permission and attribution.

Give each fact one owner. README is the player entry point; design records selected and unresolved behavior; architecture owns authority and lifecycle; integration owns dependency policy; development owns commands; verification records checks; publishing owns delivery. Link rather than repeating contracts or version numbers across guides. Keep Markdown prose unwrapped.

Name actions for their effects and keep feedback near the affected control. Preserve drafts and partial results on failure. See [interface](docs/interface.md).

Shared icon work is not a reason to freeze unrelated fixes or qualification. Follow the interface guide's existing-icon/text fallback, and change a provider pin only for an actual reviewed need. Documentation-only reconciliation does not require rebuilding or replacing a frozen gameplay candidate.

Contributions are submitted under Apache-2.0. Keep provenance and notices for permitted third-party material; this license does not grant rights to upstream artwork. Report vulnerabilities through [security](SECURITY.md), not a public issue containing an exploit or secret.

For dependency maintenance, follow [integration](docs/integration.md): preserve exact build/test inputs while reviewing bounded compatible runtime attempts separately. Update metadata, generated contracts, qualifier/failure checks, and guidance together. Keep required providers mandatory, explicit opt-outs authoritative where they actually exist, and version matches distinct from verified artifacts. Include the relevant refusal/unknown/suffix cases and real changed-consumer evidence; do not repeat unrelated matrices or force an unpublished API. Never hide a persistence/authority break under a patch label.
