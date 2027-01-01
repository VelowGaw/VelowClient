# Koleksi cosmetics lokal / Local collection

VelowClient 2.0 bundles 32 original cosmetics: ten capes, eight head accessories, eight back accessories and six wing models. Four independent slots preserve previous cape preferences. All slots start without an override. Previewing leaves saved choices unchanged; Equip/Remove persist only the chosen slot and restore its prior choice when saving fails.

- Capes: Velocity, Aurora, Ember, Lunar, Tidal, Verdant, Solar, Prism, Glacier, Circuit.
- Heads: Crown, Cat Ears, Halo, Top Hat, Antennae, Crystal Crest, Horns, Headphones.
- Backs: Explorer Pack, Quiver, Crossed Blades, Satchel, Jetpack, Clockwork, Banner, Turtle Shell.
- Wings: Feather, Dragon, Butterfly, Mechanical, Crystal, Phoenix.

Player accessories use cached solid meshes with rounded, bevelled and faceted surfaces through the normal Fabric model traversal on five engines. The wardrobe includes a rotating character preview and an atlas overview. Helmets suppress head accessories; chest equipment, including elytra, suppresses back accessories and wings. Invisibility, spectator and first-person guards apply. Capes retain Minecraft skin controls. These local choices are currently visible only to the local player: remote appearance, account linking and group/cross-version transport remain unfinished.

Twelve accessories have time-based motion, including six articulated wings; reduced motion holds a stable resting pose. The current source replaces the six bulky/disconnected wing shapes with connected cambered surfaces and swept feathers or shards. It also makes the jetpack exhaust idle pulse visible while keeping the tanks rigid. These revisions require fresh actual-game screenshots and temporal evidence before visual approval. The existing screenshots below show the earlier shapes. Fixed-time PNG differences prove discrete pose changes, not continuously smooth animation.

[Original previews and evidence](cosmetics-volume-preview/README.md) retain all 32 earlier item PNGs, three selected angle PNGs, their exact source/JAR hashes and an independent artifact audit. Source 8e17c0abdc48eb3e27989d3c33b41f1073a0fd7d passed real game jobs on 1.20.1, 1.21.1 and 1.21.4, each reporting 55 render, 76 temporal and 75 front/side/back frames. The full run 53202899213 did not pass: 1.21.11 failed visible jetpack motion, and 26.3 failed a restoration comparison affected by a changing sky/fog gradient. The revised fixture tests spectator independently of invisibility and warms the staging environment before baselines; the warmup remains an unverified remedy until its own production run completes.

The current cape lookup removes repeated temporary uppercase strings and compares the exact local entity before applying an override. This source-level saving is not a measured FPS improvement. More detailed wing geometry is a visual change, not an optimization claim: the hard budget remains 4,096 vertices per accessory. Accessory textures use 256×256 pixels; 22 uncompressed RGBA textures total about 5.5 MiB, compared with about 0.34 MiB at 64×64. Whole-frame costs must be measured again for the revised models.

**Status: unfinished, development only.** Model quality, scale, equipment/restoration behavior, animation, all five production launches and the exact-JAR gate still need verification for the current source. There is no physical Android/desktop/laptop FPS result or confirmed Android/MobileGlues blackscreen fix. See the [loading investigation](MOBILEGLUES-LOADING.md). No stable release is approved.

**Bahasa Indonesia:** model aksesori sudah mempunyai volume 3D nyata. Bentuk dan ukuran semua item belum disahkan; sayap sedang diperbaiki agar menyatu dan proporsional, lalu diperiksa dari depan, samping dan belakang di game. Screenshot lama tetap diberi asal yang jelas. Cosmetics antar pengguna dan animasi yang halus secara terus-menerus masih perlu diselesaikan. Optimasi belum boleh disebut maksimal dari hasil CI saja.
