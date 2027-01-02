# Local capes

Updated 2 January 2027. The user requested removal of every cosmetic except capes, and made optimization and important features the immediate priority. The retained collection is Velocity, Aurora, Ember/Bara, Lunar/Rembulan, Tidal/Pasang, Verdant/Rimbun, Solar/Surya, Prism/Prisma, Glacier/Gletser and Circuit/Sirkuit. Existing cape IDs, texture paths and saved LOCAL_CAPE values are preserved.

The wardrobe retains preview rotation, equip and restoration of the Minecraft cape. Removed head, back and wing preferences are ignored and cleaned on save. Their models, articulated animation code, renderer layers and 22 generated 256×256 textures are removed from the production build. Packaging rejects retired accessory classes and extra textures, including stale build output. This removes their work and resources; measured device FPS improvements still require matched runs.

[Production run 53230712715](https://github.com/VelowGaw/VelowClient/actions/runs/53230712715) passed on all five engines for source `4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b` and universal JAR SHA-256 `0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8` (1,781,886 bytes). Each engine passed 32 render frames and 39 three-angle frames, including ten visible BACK capes, equipment/visibility guards and Vanilla restoration. Wardrobe interaction and failed-save rollback also passed. [Original current PNGs and provenance](jakarta/README.md) are archived from this exact build. The older cosmetics-volume-preview/ gallery depicts the retired accessory collection.

Local cape replacement does not establish remote cape visibility or official/offline account synchronization. Those features, Android loading and physical Android/desktop performance remain incomplete. No shader-dependent PBR support is claimed.

Pengguna meminta hanya cape yang tersisa; seluruh aksesori tambahan dihapus. Fokus berikutnya optimasi dan fitur penting. Cape lokal, pilihan tersimpan dan pengembalian cape Minecraft tetap dipertahankan. Bukti visual dan performa baru harus berasal dari build yang sesuai.

## Original cape previews

[Wardrobe at 720p, GUI scale 3](jakarta/1.21.4-cosmetics-capes-720-gui3.png) · [Velocity from behind](jakarta/1.21.4-cosmetic-volume-back-item-velocity.png) · [Velocity from the side](jakarta/1.21.4-cosmetic-volume-side-item-velocity.png) · [All ten cape render cases](jakarta/README.md). These are original framebuffer PNGs, not concept renders.

A representative visual review inspected seven original images: Velocity BACK/SIDE, the 720p GUI-3 wardrobe, the 1080p failed-save state, the 1080p Optimizer, 720p modules and native 26.3 Optimizer at 720p. The sampled cape attaches at the shoulders with conventional proportions; the inspected wardrobe contains only capes. Main labels were readable without obvious missing glyphs or clipping; small footer text remains thin. This does not approve all 145 archived images, animation continuity or physical-device readability.

[Measured performance and outstanding regressions](optimization/cape-only-4ffacfb.md) remain separate from visual checks. No general Android/desktop FPS increase is established.
