# Velow cape appearance service candidate

This directory contains an opt-in standalone Java 21 cape appearance service, a Java 17 browser/device login client, and an OIDC deployment template. No public hostname, identity provider, database or endpoint has been deployed. No production account or Minecraft connection uses this code automatically.

The current cosmetic scope is ten bundled capes. Head accessories, back accessories, wings, their model geometry and accessory motion options have been removed at the user's request. Service compilation and loopback tests do not establish remote cape rendering, entity association, mixed-version joining, device compatibility or a stable release.

## Scope and identity

Every player is intended to use one Velow account, including official and offline Minecraft accounts. Account creation/password recovery belong to the configured OIDC provider; Velow stores no passwords and implements no JWT verification or custom cryptography. The included Keycloak realm enables browser/device authorization and separate read/write appearance scopes. Official Minecraft account linking is not implemented by this candidate.

Appearance schema version 2 stores exactly one catalog slot, CAPE, and a revision. An empty cape ID selects Vanilla. The schema accepts only the ten bundled cape IDs; removed accessory IDs, unknown IDs, extra slots, motion preferences, textures, geometry, player names and extra fields are rejected. The dormant four-slot schema version 1 is incompatible and rejected rather than interpreted as cape-only data. Existing version 1 service files fail closed; no data from an undeployed service is silently migrated.

A temporary opaque handle resolves only this cape selection. It is an association hint and does not prove that any Minecraft name, UUID, entity or server connection belongs to the account. A renderer must require connection-local live verification before displaying a remote cape. No username matching is permitted as a fallback.

The service receives no Minecraft server address, player list or room identifier. Opaque handles expire after five minutes, have at most four concurrent values per account and disappear on restart or account logout. Disclose these public discovery hints only for the intended nearby association. Handle issuance/lookup is not a completed metadata challenge protocol. A Minecraft protocol bridge remains necessary when incompatible game versions join the same server.

## HTTP contract

The existing /v1 endpoint paths expose the explicitly versioned appearance schema; the JSON protocolVersion is 2.

- GET /v1/capabilities: schema version and the ten CAPE catalog IDs.
- GET /v1/appearance: own cape; appearance.read scope.
- PUT /v1/appearance: atomic cape replacement; appearance.write scope and current revision. Stale revisions receive 409.
- POST /v1/handles: create a short-lived opaque handle; appearance.write scope.
- GET /v1/handles/{handle}: resolve a temporary cape hint without account identity.
- DELETE /v1/handles/{handle}: owner revocation; appearance.write scope.
- POST /v1/logout: remove all handles owned by the account. Browser login also revokes tokens through the issuer and clears memory.

Authenticated calls introspect the access token through the explicitly trusted issuer, requiring active=true, matching issuer/client/audience, unexpired token and scopes. Redirects are disabled, response/body sizes are bounded, and requests time out. Peer-address request rates and global/account handle counts are limited. Account selections use atomic file replacement, hashed issuer/subject filenames, restrictive data-directory permissions and a 10,000-account bound. HTTPS termination, request limits and trusted proxy configuration remain deployment responsibilities; forwarded IP headers are deliberately ignored.

The client performs no I/O at construction. DeviceLogin.start() begins discovery only after explicit user login; poll() enforces authorization_pending/slow_down timing without sleeping. Tokens remain in memory. Launcher credentials are never read. Blocking network calls belong outside the render thread. This scaffolding is not yet wired into the Minecraft settings/account screen.

## Verification and remaining work

.github/workflows/online.yml runs Maven/JUnit against an ephemeral loopback OIDC stub, verifies Java 17 shared-client compilation, checks templates and builds the container. Tests cover cape-only capability/schema validation, removed-slot and motion rejection, atomic persistence/restart, stale writes, issuer/client/audience/expiry/scopes, handles, logout, device polling/denial/expiry/cancel, redirects, bounded responses and request limits.

All execution belongs in GitHub Actions. Uploaded source is untested until its matching run passes. The stub is not a public identity provider or production authentication result. Follow-up gates include an actual provider login/introspection check, Minecraft UI integration, optional account linking, live entity verification, cross-version peer rendering, deployment and physical-device review.

## Bahasa Indonesia

Kosmetik sekarang hanya sepuluh cape bawaan. Aksesori kepala/punggung, sayap, model dan pengaturan animasinya sudah dikeluarkan dari kontrak ini. Schema versi 2 hanya menerima CAPE dan revision; ID aksesori lama, slot tambahan, pengaturan motion serta schema empat slot versi 1 ditolak.

Layanan ini masih kandidat dan belum memiliki alamat publik. Satu akun Velow direncanakan untuk akun Minecraft resmi maupun offline; login memakai browser/OIDC, bukan membaca sandi launcher. Token hanya berada di memori klien. Handle sementara bukan bukti kepemilikan nama/UUID pemain. Remote cape, login UI game, verifikasi metadata, penghubung versi Minecraft, hosting dan pengujian perangkat fisik tetap belum selesai.
