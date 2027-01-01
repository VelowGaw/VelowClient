# Cosmetic shape checkpoint — 2 January 2027

Prepared on diagnostic/ornament-aesthetics, source 7e5f243065ba526c22cd7e69e71c11509ae330a8, based on feature 78982f609f7c48efc1eda3f7b481f37243340d34. Feature branch is deliberately unchanged by this task. Never merge the diagnostic workflow.

The prior e55 actual screenshots expose separated banner sections, a horizontal headphone ring, conical cat ears and generic shell/gear details. This source replaces ears with closed beveled triangular wedges and smaller insets; headphone band with a capped elliptical half-tube in the vertical head plane; banner with overlapping thin folded cloth and pointed hem across the existing MOVING/MOVING_TIP hinge; clockwork with eight teeth and hands; shell with nine raised hexagonal scutes on its continuous base. Existing materials, IDs, preferences, animation profiles and caches remain. All six wing recipes and wing-panel methods remain unchanged from the already integrated connected-wing design.

Integrate only after current feature candidate/archive finishes, rechecking parent file hashes and reviewing the new actual game captures. These are not verified game previews or an FPS improvement.

| Path | API blob |
| --- | --- |
| src/shared/java/io/github/velowgaw/velow/modules/CosmeticGeometry.java | efb184f40eb16a110bbd87839873edb92e7caa1d |
| src/shared/java/io/github/velowgaw/velow/modules/CosmeticMesh.java | dc4329f70335d32fdcbbc2a644b1d7c09930a941 |
| src/test/java/io/github/velowgaw/velow/modules/CosmeticMeshTest.java | 0029b90d9047ea9f600954676eda0d236a7d3418 |
| tools/cosmetics.py | ea5259fb7ef62224351c7cdba20be4345690d09a |

Base blobs in the same path order: 330529c221496eb4744e51663f9330a2839037ed; 60992d0ceb3ad388104d5c2c6685fb7f28407d97; 9391ba227fbf698eab3549130f86081d80368eaf; e49492d7a6e98bca7b20166669fec27888ffbbcf.

Verification run 53210293669 on exact source above: all five builds/shared Java passed; actual XML artifacts show 176 tests/24 suites each, 880 executions total, zero failures/errors/skips. New tests check triangular base/apex, vertical band/open face/cup joins, and continuous cloth/hinge/folded thick geometry. Existing manifold, winding, normalized normals, bounds, mirrored wings, actual baked silhouette connectivity, immutable caching and 4096-vertex budget checks pass. Artifacts: 1.20.1 18429248644; 1.21.1 18428854345; 1.21.4 18429253438; 1.21.11 18428803378; 26.3 18430195700.

Python contracts also passed on exact 7e5f source: 175 normally in 198.299 seconds (22:39:17 UTC), 175 with -O in 199.429 seconds (22:42:37 UTC), both OK. Run completed SUCCESS.

No actual production launch, new screenshots, animation quality approval or measured hardware benefit follows from shared tests. Keep the full release goal active; all32 aesthetics, remote official/offline account appearance across compatible servers/versions, UI/features, Android blackscreen investigation and Android/PC/laptop physical optimization evidence remain incomplete. No main merge, tag or public release.
