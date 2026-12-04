# Publishing

There is no gameplay release yet. The current development coordinate identifies an unreleased held-book candidate, not a finished gameplay release. Publication remains a deliberate maintainer action.

## Current private-input limit

The local development snapshot requires the reviewed private Maven repository selected by `stockAidReformRepository`; see [development](development.md). The checked-in hosted build and standalone security commands do not provision that repository. Running this snapshot with those commands and no supplied input refuses during Gradle configuration. This is an expected input gate, not a new gameplay failure. Earlier successful hosted bootstrap runs do not qualify the current snapshot.

Before selecting hosted qualification or release, either adopt and review the actual public provider input or review an explicit trusted route for supplying the exact frozen candidate. Preserve its digest checks and startup admission contract. Do not commit dependency binaries or substitute a moving checkout to make CI pass. Local candidate handoff and playtest can proceed independently; they are not release promotion.

## Checked-artifact promotion

The `Check` workflow builds the one native target on three operating systems and runs documentation, tooling, and security gates. Each runner retains the product and source JARs. A release tag must match `mod_version` and an exact commit with a successful **main push** Check run.

Before tagging, set a release version, update the current status and verification, push main, and wait for all required jobs. Inspect the compiled metadata and intended dependency ranges. Confirm the selected gameplay/native acceptance and recorded playtest decisions; bootstrap checks do not establish those outcomes.

The tag workflow runs `tools/release.py`. It selects that successful main run, refuses missing or expired artifacts, downloads the three named bundles, and requires every runner's product/source bytes to match. It does not rebuild at release time. It generates notes with git-cliff, writes a SHA-256 manifest, and creates a **draft** GitHub release containing only those checked files.

Only stable `vX.Y.Z` tags can be promoted by this procedure. Existing releases are refused, including drafts, so an uncertain upload must be inspected rather than retried automatically. Never overwrite a public version with different bytes. Prerelease publication needs a separately reviewed procedure.

## Final inspection

Inspect the draft's source commit, game/loader, required dependencies, contents, hashes, notes, and status. Publish manually only when the intended release is ready. Verify anonymous downloads against the checked files afterward. A successful upload is not proof that a release is public or downloadable.

Permissions are read-only for checks and artifact selection; only the release job receives contents-write. Pull-request builds cannot publish. Renovate updates are reviewed rather than merged automatically. Security scans produce retained reports and must not silently suppress inherited findings.

## Dependency maintenance releases

Keep exact checked artifact identities and runtime attempt policy separate in release notes. Name the tested tuple, admitted family/qualifiers, actual changed-consumer scope, narrower exceptions, and actionable incompatibility recovery. A forward admission decision is not proof that all future patches work. Preserve mandatory providers and provider-first delivery only when a new API is actually required; no unreleased re:form update is required by this policy.

Use the next appropriate unreleased development context now; there is no earlier stable Stock-Aid release to patch. Once stable releases exist, use a compatible maintenance version for compatible changes, without relabelling API/format/authority breakage as a patch. Do not rewrite a released artifact, force a pack update, or install/restart a personal instance. Coarse metadata, qualifier guards, packaged contracts, tests, and guidance must agree before promotion.
