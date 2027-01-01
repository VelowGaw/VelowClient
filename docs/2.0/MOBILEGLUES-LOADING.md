# Loading blackscreen: investigation, not a confirmed fix

Reported on 1 January 2027 while testing Minecraft **1.21.4**, **Mojo Extended**, **MobileGlues**: black screen during startup/loading. Exact launcher/renderer versions, other mods, a same-profile comparison without Velow have not been supplied. A user log has now been read; see below. The user wants broad Android/PC/laptop compatibility; do not dismiss the failure as a device limitation or claim support for every CPU/GPU.

Original production source: bd2184eed2d66c3dced55892598d34c25a827467. Tested merge: 6130c8c30134ec527ade308ffeeb54711bc7a17a. Original run: [53156132616](https://github.com/VelowGaw/VelowClient/actions/runs/53156132616), now **completed/success**, including both long diagnostics. Original test JAR SHA-256: **3895eead4f2bbc60450baf6cddd2fdb51f6fddfa0d37e8d5990b7ee29b78084a**. Development head c109965 changes documentation/evidence only. A passing Ubuntu/Xvfb/software-Mesa launch is not Android/MobileGlues evidence.

## User log received — 1 January 2027

Read-only local evidence: latest.log, 65,776 bytes; SHA-256 990313f6100c8954058a01812d3cfad8fcf0a87afb11af3f8796aa8916984908. Only this sanitized summary is published; the raw user log is not committed. It identifies Minecraft 1.21.4, Java 21, Fabric Loader 0.20.1, VelowClient 2.0 and engine 2.0-mc.1.21.4. It does not identify the exact Velow JAR checksum or MobileGlues plugin version.

- Lines 2–4 explicitly warn that ImmediatelyFast 1.8.9+1.21.4 conflicts with installed VulkanMod 0.5.6. The pack also loads VulkanMod Android 0.2.0 and VulkanMod Extra 0.2.0-beta7. This is an evidenced incompatible combination, not proof of the sole blackscreen cause.
- Lines 438–452 report unsupported external defines for multiple render shaders. VulkanMod shader paths also produce resource warnings. Selecting MobileGlues in the launcher does not remove the installed VulkanMod replacements from the game.
- Resource atlases and the sound engine subsequently initialize. At 22:29:17 the log says the game took 180.514 seconds to start. No fatal Velow stacktrace, OutOfMemoryError or FreeType exception appears in this file. Completion of startup does not prove that the frame was displayed correctly or that gameplay is stable.
- Additional warnings/errors concern voice-chat native codecs, narrator/flite, account/Realms authentication and ReplayMod cache attributes. The log continues after those events; do not label them the blackscreen root cause from their presence alone.

Next controlled comparison: preserve the existing profile/configuration and disable ImmediatelyFast in a copy while retaining the same Velow JAR and remaining settings. If the blackscreen persists, compare a separate minimal Fabric API + Velow profile with the same launcher/runtime/renderer. Capture the log of each attempt before another launch replaces it. Do not delete worlds, change several variables at once, or claim the issue fixed before a successful rendered user retest. The font-only diagnostic remains optional; this log does not establish custom fonts as the cause.

## What the source establishes

- The custom title is installed after TitleScreen initialization. The 1.21.4 texture adapter uses Minecraft DrawContext/RenderLayer, without a custom GL shader/context.
- Four custom TTF providers participate in resource loading before menu rendering. Minecraft 1.21.4 uses LWJGL FreeType for TTF. A font/native/resource issue is a hypothesis, not a diagnosis.
- Mojo Extended 1.0 and 1.0.1 source both configure org.lwjgl.freetype.libname and include FreeType library substitution rules. Do not claim the launcher lacks FreeType without a log/ABI failure.
- HOME=false only bypasses automatic custom-title replacement; it does not remove the font providers. No configuration or worlds have been deleted/reset.

## Controlled diagnostic

The workflow on branch diagnostic/mobileglues-loading downloads the original tested JAR by artifact ID 18407904160 and verifies its checksum. It changes **only** assets/velowclient/font/{ui,heading,page,mono}.json to reference-only minecraft:default. Every other uncompressed archive entry, including nested engines/classes, must stay byte-identical. It rejects duplicate entries, signed archives and remaining Velow TTF providers.

The result is explicitly a **diagnostic**, with its own checksum/provenance; the original candidate report does not certify it. The existing isolated 1.21.4 production driver must launch it and produce world/scene checks and actual UI captures before the diagnostic JAR is downloadable. Diagnostic workflow [53164518256](https://github.com/VelowGaw/VelowClient/actions/runs/53164518256), definition commit fd66e3cdc375b3c24c18797e7fd76b6ea35f758e, completed **successfully**: transformation integrity, driver preparation, real 1.21.4 launch, world/scene checks and original UI captures. [Download the diagnostic](https://github.com/VelowGaw/VelowClient/actions/runs/53164518256/artifacts/18411826739); [preview/provenance](mobileglues-diagnostic/README.md). Independently downloaded diagnostic JAR: 1,545,903 bytes; SHA-256 **1fc9ac60b18f354e06afa36c8004c0e373a5309857fd36736ecb5ba3609e2a91**. It does not test Android or establish a permanent fix. Do not merge this temporary font substitution into the release branch or treat default fonts as satisfying the final UI specification.

A comparison on the reported launcher/renderer should keep the same profile/mods/settings and use one Velow JAR at a time. Loading success only with the diagnostic narrows the fault to custom font loading; both failing leaves the cause unresolved. Preserve the log of each attempt. No measured FPS claim follows from this test.

Mojo also has a custom loading overlay/video with a black background. The screen appearance alone does not establish which game startup stage failed. The log must establish that stage.

## Logs and remaining work

Mojo's home screen has **Share log file / Bagikan file log**, implemented by MainMenuFragment calling Tools.shareLog. It shares latestlog.txt in DIR_GAME_HOME; that file is reset on each launch, so capture it immediately after the failing attempt. A Minecraft logs/latest.log or MobileGlues /sdcard/MG/latest.log, when present, can provide additional detail. Do not publish raw user logs without checking for access tokens/private server details.

Next: inspect the user log for the last completed boot/resource stage and actual exception/native error; compare the controlled font variant if needed; fix the evidenced cause and rerun all five production engines plus the exact-JAR gate. A successful diagnostic on CI alone cannot close this Android startup blocker. All features, 32 cosmetics, full UI, peer/group/cross-version behavior and physical Android/desktop performance requirements remain in scope; no public release is authorized.

Primary sources inspected: VelowClient/MenuAccess/Panel/modern Textures/font JSON/build.gradle at bd2184e; FabricMC/yarn 1.21.4 TrueTypeFont.mapping; Novz1221/MojoExtended-1.0 tags Release and 1.0.1 (MainMenuFragment, Tools, GameActivity, GameRunner and substitutions.json); MobileGL-Dev/MobileGlues-release README.
