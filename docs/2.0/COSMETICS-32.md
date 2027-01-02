# Koleksi cosmetics lokal / Local collection

VelowClient 2.0 bundles 32 original cosmetics in four independent saved slots. Previewing leaves saved choices unchanged; Equip/Remove persist only the chosen slot and restore its prior choice when saving fails. Previous cape preferences are preserved.

- Capes: Velocity, Aurora, Ember, Lunar, Tidal, Verdant, Solar, Prism, Glacier, Circuit.
- Heads: Crown, Cat Ears, Halo, Top Hat, Antennae, Crystal Crest, Horns, Headphones.
- Backs: Explorer Pack, Quiver, Crossed Blades, Satchel, Jetpack, Clockwork, Banner, Turtle Shell.
- Wings: Feather, Dragon, Butterfly, Mechanical, Crystal, Phoenix.

Accessories use cached closed 3D meshes through normal Fabric model traversal on five engines. The wardrobe provides a rotating character preview and atlas overview. Helmets suppress head accessories; chest equipment/elytra suppress back accessories and wings. Visibility, spectator, first-person and Minecraft cape controls are respected. Choices currently render locally; remote appearance, official/offline account linking and cross-version/group transport remain unfinished.

The six wing models use connected cambered surfaces and swept feathers/shards. Twelve accessories have time-based motion, including articulated wings and jetpack exhaust with rigid tanks; reduced motion holds a resting pose. This revision adds triangular beveled cat ears, a vertical headphone band, joined folded banner fabric, clockwork teeth/hands and shell scutes. Their compile/unit verification is not actual-game aesthetic approval. Shape, scale and continuous motion still require fresh matching-JAR captures.

The last production source 78982f6 (run 53209794528) passed actual game jobs on 1.20.1, 1.21.1 and 1.21.4. Its 1.21.4 artifact 18431090959 reports all 32 items, 55 render and 75 volume frames passed; original Dragon/Feather BACK PNGs were shown to the user. Its JAR SHA256 is dc7b06aabfcb66ca1fe2c1bffb705f5ffa70307e2d90d966132a95a12d8dbb76. That build does not contain the new ornament details. The full run failed: 1.21.11 hit an external timeout; 26.3 failed a player-brightness restoration comparison. The new bounded convergence fixture records lighting/time/pose and preserves the original strict comparisons; a successful fix has not yet been demonstrated.

[The existing gallery](cosmetics-volume-preview/README.md) preserves earlier original PNGs with their source and checksums. It must not be relabelled as this revision. New screenshots and silent animation clips will be linked only with their actual source/run/JAR identity. A 60fps export is a presentation rate, not a measured game FPS result.

Geometry has a 4,096-vertex limit per accessory. Accessory textures are 256×256; 22 uncompressed RGBA textures total about 5.5 MiB versus 0.34 MiB at 64×64. Additional visual detail has a cost. Whole-frame CPU/allocation measurements must use the new exact JAR, retain regressions and distinguish software-rendered CI from physical-device performance. The cape lookup avoids repeated temporary uppercase strings; no FPS gain is claimed from source inspection alone.

**Status: unfinished development.** Five-engine runtime/candidate approval, all 32 aesthetic review and continuous animation evidence remain pending for this revision. Physical Android/PC/laptop performance and the [MobileGlues loading issue](MOBILEGLUES-LOADING.md) remain unverified. No stable release is approved.

**Bahasa Indonesia:** modelnya mempunyai volume 3D nyata, dengan empat slot independen dan animasi/reduced motion. Detail telinga, headphone, banner, gear dan tempurung sedang dilengkapi. Bentuk/ukuran seluruh item dan kelancaran animasi perlu dibuktikan pada build yang sama. Cosmetics antar pengguna, blackscreen dan optimasi perangkat fisik masih belum selesai; hasil CI tidak boleh disebut optimasi maksimal.
