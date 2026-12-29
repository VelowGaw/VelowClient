# VelowClient 1.5

## One JAR, four Minecraft versions

`VelowClient-1.5.jar` contains the exact engines for **1.20.1, 1.21.1, 1.21.4 and 26.3**. Fabric Loader 0.20.1+ selects only the matching engine. Install the Fabric API for your Minecraft version. Use Java 17, 21, 21 and 25 respectively.

PC/laptop users can use Right Shift or the title/pause **VelowClient** button. Android Java-launcher users can tap that button, use the regular controls and on-screen scroll arrows, and close with ×. No optimization or Mobile preset is forced based on the operating system. Bedrock, iOS and a standalone APK are not supported. A phone launcher must itself support Fabric, the version's Java runtime and graphics backend, especially the 26.3 SDL client.

## Charcoal workspace

| Element | Value |
| --- | --- |
| Background | `#121417` |
| Sidebar / cards | `#181B20` |
| 1px borders and dividers | `#262B33` |
| Headings | `#F1F5F9` |
| Descriptions | `#94A3B8` |
| Muted blue accent | `#5E81AC` |
| Menu and feature names | Plus Jakarta Sans SemiBold 600 |
| Descriptions | Plus Jakarta Sans Regular 400 |
| Live FPS, row numbers, client/game version | Geist Mono Medium 500 |

- Search sits immediately left of the **live** FPS badge; it is not a hard-coded “55 FPS”. Smaller screens move search/FPS below the page title instead of overlapping controls.
- Search filters feature names and descriptions across pages, using English or Indonesian labels. All words must match, case-insensitively. Backspace edits; Escape clears; Enter leaves search focus.
- PERFORMANCE and SYSTEM headings organize the sidebar. The bottom status box shows the actual Minecraft version and current profile, with a green saved-status dot. Compact views use two lines.
- Feature cards have a subtle icon tile, fine border, index on wide views and OFF/ON badge next to the toggle. Unimplemented native controls say N/A.
- The footer retains saved-local status and adds **Reset Defaults**. Long pages also show tap-friendly scroll controls. Reset restores Vanilla performance and Slate appearance without re-enabling badge sharing or changing logo positions.
- Eight palettes, reduced motion, menu effects and saved preferences are retained. No neon, remote font requests, tracking or extra menu shaders are added.

## 26.3 scope

The Java-25 native engine is now packaged and production-launched from the **same universal JAR**, not a separate development download. Its generated UI comes from the shared workspace source.

- Native item/XP coalescing, ambient particles, world/detail filters, player detail, badge display/discovery and frame budgets are present.
- Chunk pacing and block-debris hooks are **not implemented** on 26.3 and cannot be toggled in the UI; saved choices remain intact for other versions.
- There is no 26.3 server relay entrypoint. Direct badge discovery is implemented, but the 26.3 smoke test does not establish independent two-client coverage.
- Native spawner filtering suppresses the extracted block-entity rendering; the 1.20/1.21 hook only intercepts the miniature renderer.
- The 26.3 gate verifies engine selection, Java 25, native UI/search/reset, compact layout, all themes, world creation, repeated item rendering and near/far particles. Legacy versions retain their stronger two-client, ABBA frame-time and terrain-completion gates. No unsupported FPS improvement or feature-parity claim is made.

## Verification and upgrade

Only a successful **release-candidate** artifact is approved by the workflow. The candidate records the exact universal SHA-256 and per-version coverage in `release-evidence.json`; screenshots are in `game-*`. Physical GPUs, Windows/macOS and real Android launchers still require device testing. CI uses Linux software rendering.

Existing `velowclient.properties` and `velowclient-ui.properties` are reused. Your saved badge opt-out survives both upgrade and Reset Defaults. Do not install multiple VelowClient versions, individual engine JARs or the CI smoke driver.

Fonts are bundled for offline use with their OFL licenses: static Regular/SemiBold from [tokotype/PlusJakartaSans](https://github.com/tokotype/PlusJakartaSans/tree/master/fonts/ttf) and static Medium from [vercel/geist-font](https://github.com/vercel/geist-font/tree/main/fonts/GeistMono/ttf). Regression tests inspect the font weight metadata (400/600/500).
