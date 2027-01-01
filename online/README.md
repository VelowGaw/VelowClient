# Velow appearance service candidate

This directory contains an opt-in standalone Java 21 appearance service, a Java 17 browser/device login client, and an OIDC deployment template. No public hostname, identity provider, database or endpoint has been deployed. No production account or Minecraft connection uses this code automatically.

The immediate cosmetic milestone remains all 32 real player previews and smooth animation on the five engines. Service compilation and loopback tests do not establish remote cosmetics, entity association, mixed-version joining, device compatibility or a stable release.

## Scope and identity

Every player uses one Velow account, including official and offline Minecraft accounts. Account creation/password recovery belong to the configured OIDC provider; Velow stores no passwords and implements no JWT verification or custom cryptography. The included Keycloak realm enables browser/device authorization and separate read/write appearance scopes. Official Minecraft account linking is not implemented by this candidate.

The service stores four catalog IDs (CAPE, HEAD, BACK, WINGS), a motion preference and a revision. It rejects unknown items, wrong-slot IDs, textures, geometry, player names and extra fields. A temporary opaque handle resolves only this selection. It is an association hint: it does not prove that any Minecraft name, UUID, entity or server connection belongs to the account. The renderer must require its connection-local live verification before displaying a remote selection. No username matching is permitted as a fallback.

The service receives no Minecraft server address, player list or room identifier. Opaque handles expire after five minutes, have at most four concurrent values per account and disappear on restart or account logout. They are bearer-like public discovery hints; disclose them only for the intended nearby association. Handle issuance/lookup is not a completed metadata challenge protocol. A server that strips metadata must retain local cosmetics and show a clear unavailable status. A Minecraft protocol bridge remains necessary when incompatible game versions join the same server.

## HTTP contract

- GET /v1/capabilities: protocol version, bundled catalog IDs and motion modes.
- GET /v1/appearance: own appearance; appearance.read scope.
- PUT /v1/appearance: atomic four-slot replacement; appearance.write scope and current revision. Stale revisions receive 409.
- POST /v1/handles: create a short-lived opaque handle; appearance.write scope.
- GET /v1/handles/{handle}: resolve a temporary selection hint without account identity.
- DELETE /v1/handles/{handle}: owner revocation; appearance.write scope.
- POST /v1/logout: remove all handles owned by the account. Browser login also revokes tokens through the issuer's revocation endpoint and clears memory.

Authenticated calls introspect the access token through the explicitly trusted issuer, requiring active=true, matching issuer/client/audience, unexpired token and scopes. Redirects are disabled, response/body sizes are bounded, and requests time out. The service limits peer-address request rates and global/account handle counts. Account selections use atomic file replacement, hashed issuer/subject filenames, restrictive data-directory permissions and a 10,000-account bound. HTTPS termination, request limits and trusted proxy configuration remain deployment responsibilities; forwarded IP headers are deliberately ignored by the application.

The client performs no I/O at construction. DeviceLogin.start() begins discovery only after explicit user login; poll() enforces authorization_pending/slow_down timing without sleeping. Tokens remain in memory. The UI must execute blocking network methods outside the render thread, display the returned verification URI/user code, and provide cancel/logout. Launcher credentials are never read. Issuer discovery is restricted to the configured origin. This scaffolding is not yet wired into the Minecraft settings/account screen.

## Deployment template, not a running service

online/compose.example.yml defines the Java service, Keycloak and PostgreSQL behind loopback-bound ports. Its required hostname, bootstrap administrator, database password and confidential introspection secret have no defaults. Replace REPLACE_BEFORE_DEPLOYMENT in the realm import with the same confidential-client secret supplied to the service. Configure the trusted HTTPS realm issuer and audience, public HTTPS reverse proxy, SMTP for verified registration/recovery, persistent volume ownership for service UID 10001, backups and provider policies before deployment. Do not expose the internal HTTP ports directly.

The Keycloak image version is explicit in the template. Container base images and provider upgrades still need normal supply-chain review and deployment testing. No Compose command is run automatically and no endpoint is hardcoded in the mod. The service cannot start without complete OIDC configuration; production HTTP issuer endpoints are rejected. The test-only constructors allow loopback HTTP for isolated contract tests.

## Verification

.github/workflows/online.yml runs Maven/JUnit against an ephemeral loopback OIDC stub, verifies Java 17 shared-client compilation, checks templates and builds the container. Tests cover atomic persistence/restart, stale writes, slot/version/body validation, introspection issuer/client/audience/expiry/scopes, handle ownership/expiry/logout, device polling/slowdown/denial/expiry/cancel, issuer mismatch, bounded responses, redirects and request limits. Runtime Java service is 21; shared client sources target 17.

All execution belongs in GitHub Actions. A newly uploaded source blob is untested until its matching Actions run passes. The stub is not a public identity provider, external membership service or production authentication result. Follow-up gates include an actual Keycloak login/introspection check, Minecraft UI integration, optional account linking, live entity verification, cross-version peer rendering, deployment and physical-device review.

## Bahasa Indonesia

Ini kandidat layanan sendiri, belum diterapkan dan belum memiliki alamat publik. Satu akun Velow direncanakan untuk akun Minecraft resmi maupun offline; login menggunakan browser/OIDC, bukan membaca sandi launcher. Empat pilihan kosmetik disimpan atomik dan token hanya berada di memori klien.

Handle sementara hanya petunjuk pilihan kosmetik, bukan bukti kepemilikan nama/UUID pemain. Klien tetap harus memverifikasi entitas pada koneksi aktif. Sinkronisasi publik, login UI game, verifikasi metadata, penghubung versi Minecraft dan hosting belum selesai. Server yang memblokir metadata tidak boleh diberi janji semua kosmetik akan terlihat. Prioritas pertama tetap 32 preview model asli dan animasi yang halus; hasil stub/CI tidak menggantikan bukti pemain jarak jauh atau perangkat fisik.
