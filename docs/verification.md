# Verification

The bootstrap checks compilation of the NeoForge entry point and selected public Cookery/Diegesis calls, verifies dependency binary digests, and inspects product/source packaging. The project checker also checks metadata, local documentation links, and repository policy. Release-tool tests exercise source-run selection and refusal paths without publishing.

## Local bootstrap checks

The development baseline was checked on macOS with JDK 21, Gradle 9.2.1, and the exact dependency pins in [integration](integration.md). The following completed successfully:

- `./gradlew --no-daemon check build securityDependencies --write-locks`: entry point and actual Cookery/Diegesis/re:form API probes compile; all 19 version-admission cases pass.
- `python3 tools/check_project.py --artifacts`: product and source archives, required metadata, licenses, local links, and exclusion of integration probes/foreign classes checked.
- `python3 -m unittest discover -s tools/tests -v`: seven tooling tests pass, covering UTF-8 documentation under a Windows default code page, exact successful main source selection, missing/expired/duplicate artifacts, runner byte/membership mismatch, security inventory omissions, changed findings, and review expiry.
- dprint and actionlint checks pass; Renovate configuration validates against its published JSON schema.
- Trivy 0.76.2 scans the 90-package resolved runtime/API inventory and source secrets. No source secrets or new blocking findings were reported. Twelve inherited HIGH/CRITICAL findings remain unresolved and visible under the exact, expiring [security policy](../security-policy.json); this is not a zero-vulnerability claim.

The [first hosted run](https://github.com/mannie-exe/cookery-stock-aid/actions/runs/47226359341) passed docs; Linux hit Maven Central HTTP 429 while resolving a build-plugin dependency, before compilation. Windows completed the Gradle build but exposed a checker decoding failure from its default code page. That failure was reproduced locally, and the tools now use explicit UTF-8 with a regression check.

The [corrected-source run](https://github.com/mannie-exe/cookery-stock-aid/actions/runs/47227011126) at `4bfe92b` passed all three OS builds, docs, and security. The downloaded product and source JARs from all three runners match each other and the local artifacts byte for byte. The retained hosted dependency report was independently reviewed with the same policy. These are bootstrap compilation, admission, packaging, and tooling checks, not gameplay acceptance.

Release promotion has refusal/selection tests; no tag, draft, public release, or anonymous release-download qualification has been performed.

## Unreleased admission maintenance

The local `0.1.0-dev.2` changes build on main `ad28ecb` with the same exact provider binaries. `check build securityDependencies --write-locks` passes with 19 coarse Maven cases and 52 provider-aware admission/refusal checks. These include the observed Maven counterexample that `[0.5.0,0.6)` admits `0.6.0-beta.1`, which the startup guard rejects, plus wrong Cookery target/qualifiers, exact Diegesis beta admission, missing mandatory providers, aggregated failures, and actionable recovery text. Synthetic version strings test decisions, not future provider behavior.

The headless `runAdmissionData` startup reaches the actual constructor and all six baseline-version decisions with the pinned tuple; the final run exits normally. A separate negative control temporarily raised only the generated test contract's re:form floor to `0.5.1`: the actual `0.5.0` provider was refused before the baseline loaded, with provider/window/recovery guidance. The original generated resource was restored byte for byte. This is not adoption or qualification of re:form `0.5.1`. NeoForge identifies the data entry point as physical CLIENT; it exercises neither rendering nor a dedicated server/world.

Both new archives pass metadata, contract-resource, license, foreign-class, and test-probe exclusion checks. Seven tooling tests, documentation formatting/links, and actionlint pass. A fresh Trivy inventory still contains 90 packages and the same 12 unresolved provided-runtime findings, with no new blocking findings or source secrets. Prior `dev.1` artifacts are retained unchanged. The new local snapshot has no hosted three-OS or gameplay qualification and has not been pushed or released.

No native book, recipe suggestion, item transfer, persistence, rendering, accessibility, performance, or gameplay behavior has been qualified. Those features are not implemented in this baseline. Compile probes establish API shape only, not safe runtime use.

Before a gameplay release, cover server authority, item conservation, held-stack replacement, death/disconnect/dimension changes, source switching, recipe/tag reload, quantities, normal/flex precedence, soup base/vessel requirements, favorite persistence, keyboard access, and stale requests through the real owners. Add meaningful tests as those behaviors are implemented rather than inventing green placeholders now.
