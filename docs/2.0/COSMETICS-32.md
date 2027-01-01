# Koleksi cosmetics lokal / Local collection

VelowClient 2.0 targets 32 original bundled cosmetics: ten capes, eight head accessories, eight back accessories and six wing models. Four independent local slots preserve previous cape preferences. All slots start with no override. Previewing an item leaves saved choices unchanged; Equip/Remove persist only the chosen slot and restore its prior choice when saving fails.

- Capes: Velocity, Aurora, Ember, Lunar, Tidal, Verdant, Solar, Prism, Glacier, Circuit.
- Heads: Crown, Cat Ears, Halo, Top Hat, Antennae, Crystal Crest, Horns, Headphones.
- Backs: Explorer Pack, Quiver, Crossed Blades, Satchel, Jetpack, Clockwork, Banner, Turtle Shell.
- Wings: Feather, Dragon, Butterfly, Mechanical, Crystal, Phoenix.

Wardrobe previews are geometry/texture-derived atlas images. Player accessories use cached bounded models and native Fabric rendering callbacks. Head items yield to helmets; back accessories and wings yield to chest equipment. Invisibility, spectator and first-person guards apply. Capes retain Minecraft skin customization controls. The current wing pose is static; animation remains unfinished. These local choices are visible only to the local player; group/cross-version appearance synchronization remains unfinished.

**Status:** source integration, compilation and runtime validation pending GitHub Actions. All 32 actual player appearances still need per-item captures and review. No Android/MobileGlues compatibility or physical-device performance claim follows from a menu preview or software-rendered CI screenshot. The reported Android loading blackscreen remains open. See [investigation](MOBILEGLUES-LOADING.md).

**Bahasa Indonesia:** koleksi ini mempunyai empat slot terpisah, preview tanpa mengubah pilihan tersimpan, serta pemulihan pilihan jika penyimpanan gagal. Model pada pemain, penanganan perlengkapan dan kinerja perlu dibuktikan di game. Preview 32 item baru akan diarsipkan dari artifact produksi beserta asal JAR dan ukuran asli. [Galeri sebelumnya](jakarta/README.md) masih mencakup UI empat cape lama; jangan menyebutnya preview wardrobe baru.
