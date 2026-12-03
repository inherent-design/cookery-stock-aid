# Security

Report suspected vulnerabilities privately through [GitHub security advisories](https://github.com/mannie-exe/cookery-stock-aid/security/advisories/new). Do not post credentials, player data, or a working exploit publicly. If private reporting is unavailable, open a minimal issue asking for a private contact without disclosing the exploit.

Include the mod and dependency versions, affected side, reproduction, and likely consequence. Do not retry an operation that may already have moved items without first inspecting its state.

There is no supported gameplay release yet. Maintainers review reports against current main and explicitly supported releases when available.

CI scans resolved runtime/API-contract dependency inventories and source secrets with Trivy. New HIGH/CRITICAL findings, changed affected versions, expired reviews, and source secrets block checks. The exact provided-runtime findings in `security-policy.json` remain visible and unresolved; their classification does not establish safety or lack of exploitability. No Trivy suppressions are used. Build-plugin supply-chain review remains separate from the runtime inventory.

The initial scan found 12 advisories in Minecraft/NeoForge's supplied Guava, Netty, LZ4, and Plexus Utils. The actual runtime graph puts Guava/Netty/LZ4 behind Minecraft's strict constraints and Plexus behind NeoForge's FML loader and Maven Artifact. Stock-Aid neither bundles nor substitutes these libraries. Each finding is bound to its exact package/version and review expiry. Review upstream remediation and actual exposure before changing those platform libraries; do not treat an untested substitution as a fix. The baseline adds no network or item-transfer implementation, but that does not resolve inherited runtime risk.
