# Static UI asset sources

The build vendors these assets; the game never downloads fonts or parses SVG files.
The SVG rasterizer and Pillow run only in GitHub Actions and are not bundled in the JAR.

- Plus Jakarta Sans: unmodified Regular, SemiBold and Bold TTFs from
  `tokotype/PlusJakartaSans` at `18d1cd2f7ea10481919d2f05c1f7064b7307fc26`,
  `fonts/ttf/PlusJakartaSans-{Regular,SemiBold,Bold}.ttf`. Their OFL license is
  `assets/velowclient/font/jakarta-ofl.txt`.
- JetBrains Mono v2.304: unmodified static Medium TTF from `JetBrains/JetBrainsMono` at
  `cd5227bd1f61dff3bbd6c814ceaf7ffd95e947d9`,
  `fonts/ttf/JetBrainsMono-Medium.ttf`. Its OFL license is
  `assets/velowclient/font/jetbrains-ofl.txt`.
- Lucide 0.468.0: unmodified SVG files under `tools/lucide/` from
  `lucide-icons/lucide` at `f12b0de177fbc2a6795e99be065887e72b237123`,
  originally under `icons/`. The ISC notice ships as
  `assets/velowclient/lucide-license.txt`. Rasterization changes the stroke to
  1.5 logical pixels and applies the Velow monochrome color; source SVGs are kept intact.

The font contract pins SHA-256, TrueType OS/2 weight and resource sizes. UI body text
uses 11.5px Regular, card headings 13px SemiBold, page titles 20px Bold and numeric
labels 12px JetBrains Mono. Minecraft supplies fallback characters.
All four TTF providers rasterize at 4x oversampling, increased from 2x while keeping
the requested logical sizes and font weights. Higher raster resolution is pending
visual verification in actual game captures; it does not establish sharper output
at every menu scale or an FPS improvement. Glyph-atlas memory and upload costs
have not been measured on physical devices.

`tools/ui_art.py` bakes 32px cells drawn at 16 logical pixels. Navigation order is
an explicit ABI with `Panel.icon`; modules follow `Modules.Feature` ordinal order.
The 34px square switch cell contains a 34x18px track with no runtime glow or text.
All eight themes retain independent on/off colors. The package check validates
atlas dimensions in the exact production JAR, after generation.

Historical font binaries remain in Git for archived releases and are excluded from
the current universal JAR. New visual appearance is not physical-device FPS evidence.
