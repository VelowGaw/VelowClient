# Cape lookup optimization checkpoint — 2 January 2027

Feature branch `feat/velowclient-2.0` was deliberately left unchanged while exact-JAR game/screenshot evidence for `e55f65c35404bb3f9a176148ac0414fcae9dc02f` ran. Do not merge this entire diagnostic branch or its workflow into the feature branch.

## Prepared source

The five API blobs below are based on feature source `e55f65c35404bb3f9a176148ac0414fcae9dc02f`. Diagnostic source commit `647994ebed5fc6e3e2d314ce989e03d85289d1b7` on `diagnostic/cape-lookup` contains these changes plus an isolated verification workflow.

`Modules.cape()` uses an immutable ID-to-enum map, built once from `Cape.values()`, removing repeated uppercase string/byte creation when reading a selected cape. Missing/unselected IDs return `VANILLA`. A shared overload accepts exact rendered/local entity instances: `localPlayer != null && renderedPlayer == localPlayer`. Other/null instances return `VANILLA` before accessing the selection. This preserves the existing local-only behavior; remote appearance remains unfinished.

All three source CapeMixin families use the overload. The components source also generates the 1.21.11 adapter, covering five engines. Skin descriptor caches, elytra guard, original texture restoration, saved IDs and opt-in preferences remain unchanged.

The added shared Java test covers all ten cape definitions through the legacy setter, direct wardrobe selection, Properties loading, file save/load, clearing and other slots. Equal-valued but distinct objects verify that entity identity is compared with `==`; null combinations and invalid saved IDs retain Vanilla behavior.

`git/trees` entries to integrate after rechecking current feature head and comparing each file with its e55 base:

```json
[
  {
    "mode": "100644",
    "path": "next/src/main/java/io/github/velowgaw/velow/mixin/CapeMixin.java",
    "sha": "6992c6d5cf1436088db62557c34d646735d79cad",
    "type": "blob"
  },
  {
    "mode": "100644",
    "path": "src/platform/components/io/github/velowgaw/velow/mixin/CapeMixin.java",
    "sha": "2e78f9de91f7986b1370e334b289e4126f24cf36",
    "type": "blob"
  },
  {
    "mode": "100644",
    "path": "src/platform/nbt/io/github/velowgaw/velow/mixin/CapeMixin.java",
    "sha": "5ab2f1af72898c47087101a80ffc043724983538",
    "type": "blob"
  },
  {
    "mode": "100644",
    "path": "src/shared/java/io/github/velowgaw/velow/modules/Modules.java",
    "sha": "20d1b7bfd64d9d8dc0b7c58d34ab62e4f344a48f",
    "type": "blob"
  },
  {
    "mode": "100644",
    "path": "src/test/java/io/github/velowgaw/velow/modules/CosmeticSettingsTest.java",
    "sha": "44f233c439837582620774ba01e2db2d911fbd34",
    "type": "blob"
  }
]
```

Do not integrate diagnostic workflow blob `09c67cf9cb54cf29b9ca35165496bc298f7c0671`.

## Verification

[Actions run 53201110460](https://github.com/VelowGaw/VelowClient/actions/runs/53201110460) completed **success** on the exact diagnostic source above.

- All five engine compile/build and shared Java test jobs passed. Actual JUnit XML artifacts contain 24 suites, 170 tests, zero failures/errors/skips per engine: 850 executions total. The new identity/lookup test is present and passed in every artifact.
- Python contracts: 175 tests normally (121.410 seconds) and 175 with `-O` (119.724 seconds), both OK.
- Engine artifacts: 1.20.1 `18426121828`; 1.21.1 `18424669753`; 1.21.4 `18425554920`; 1.21.11 `18425919211`; 26.3 `18426791078`.

This verifies source compilation and shared policy behavior. It does not verify new actual production launches, player skin rendering or physical FPS. The production universal-JAR game/elytra/restoration checks must be rerun after feature integration. No performance benchmark or hardware benefit is claimed for this small allocation removal.

## Related active work

The separate JFR report in this directory is tied to older source 0a483533 and must not be presented as measurements of this cape change or the 3D mesh. Root was informed of all five entries and results. As of this checkpoint, the feature e55 universal production run is `53200233329`, artifact `18424924416`, JAR SHA-256 `5937f56e3524d0786252cb1d263df301cf3d26feca08108c5d46942c6967f199`; this source contains no cape lookup optimization. Its current game/diagnostic job statuses require revalidation.

The full release goal remains open: all features/UI/cosmetics stable, actual screenshots, remote appearance and cross-version/group service, Android blackscreen investigation and strong Android/desktop/laptop physical optimization evidence. No main merge, tag or public release.
