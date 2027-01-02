# Existing stack JFR attribution — preserved evidence

These files are original small text outputs of isolated GitHub Actions at analyzer commit 2aeea74a452d09969bdd5106906a6043aeff1652. The production feature branch was not edited. Original binary JFR, timing/profile JSON and metadata remain in the linked Actions artifacts. Full text JFR exports are reproducible and their SHA-256 is recorded in attribution.json; they are excluded from the final artifacts because the historical export alone is 7,832,569,849 bytes.

| Scope | Source run / original artifact | Attribution run / artifact | Source / exact JAR |
| --- | --- | --- | --- |
| Historical 1.21.4, before cape-only | 53222894501 / 18435209970 | 53292199087 / 18463112756 | 52bbd9ca8907f780e15d459ab1158a8fef83944b / d7c0f8589de6e27a8f6dc7f4f8f30406475efea799ff54314f33f6e4142f4daf |
| Cape-only 1.21.4 | 53230712715 / 18440031139 | 53292334972 / 18463148266 | 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b / 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8 |
| Cape-only 26.3 | 53230712715 / 18439243822 | 53292339283 / 18463493116 | 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b / 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8 |

All three attribution runs passed 13 meaningful parser/identity tests normally and with Python -O. Java 21 exports 1.21.4 JFR; Java 25 exports native 26.3. Every one of the 24 measured phases has identified client execution and allocation samples. Render-thread identity is proven from sampled Minecraft client loop frames using stable Java ID, not a display name: 1 for both 1.21.4 recordings and 3 for 26.3, recorded as main. Missing thread/stack/weight and truncated/malformed stack counts are zero in the attributed client events. Inclusive method rows overlap and cannot be added together.

| Scope | Render execution / native / allocation samples | Execution samples with retained Velow method | Allocation samples with retained Velow method |
| --- | --- | --- | --- |
| Historical 1.21.4 | 2335 / 8583 / 24472 | 29 | 0 |
| Cape-only 1.21.4 | 2279 / 8930 / 24326 | 33 | 0 |
| Cape-only 26.3 | 1798 / 21422 / 10975 | 17 | 0 |

The current 1.21.4 allocation sample locations are dominated by VertexConsumer.quad (7595), MatrixStack.Entry copy construction (6529), Guava Iterators.singletonIterator (2737) and MatrixStack.push (1157). Primary Yarn 1.21.4+build.8 mappings identify class_4588.method_22919 as VertexConsumer.quad and class_4587.method_22903 as MatrixStack.push. Current native 26.3 allocation sample locations include PoseStack.Pose construction (3068), SubmitNodeCollection.submitItem (940) and ItemTransform.apply (777). Native Java execution sample locations include BufferBuilder.putNormals (235) and BufferBuilder.addVertex (164). These counts pool the measured OFF/ON phases; per-phase JSON is the authority for a particular case.

Direct retained Velow execution observations are sparse: Optimizer.skip appears 22 times in current 1.21.4 and eight times in native 26.3. Zero sampled allocation stacks containing retained Velow methods does not prove zero allocation cost; merged mixins are separately recorded, and the sampling/inlining context limits attribution. The recordings provide candidates for baked-item/transform/vertex-pipeline follow-up, not evidence sufficient for a production rewrite.

The timing baseline is d31baaff20530f9cb7671a3ae82572e4bbd3fcba, JAR c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178. It is an earlier development source, not a published 1.6 baseline. Every baseline/current timing input has 24 phases of 600 frames (14,400 frames per pass), ABBA OFF/ON/ON/OFF, three repetitions per STACKS/BOOST. All unfavorable timing rows remain in separate-timing-comparison.md and attribution.json. Current 1.21.4 BOOST ON CPU p95 increased in all three repetitions (4.690→4.897, 4.656→4.868, 4.809→4.986 ms); allocation p95 was nearly flat/mixed. Historical allocation p95 increases must not be relabelled as current cape-only results. Baseline timing runs and runner conditions differ between the historical and cape-only artifacts: cross-run differences cannot establish a cape-removal benefit.

## Retrospective failed attempts

- 53239296292 at bb1dd694125571276e644842c0a90c0ee431ff40 passed eight tests normally/-O, verified original artifact provenance/digest and exported JFR, then received a runner shutdown signal during whole-export analysis. The log does not establish an out-of-memory cause.
- 53291156998 at 624db6306310bffdf76eab06d4f6fcd603099cd9 streamed the historical export in 48.53 seconds using a 34,880 KiB maximum resident set, then failed the exact Render thread display-name filter. Artifact 18463197709 retains the incomplete diagnostic and raw export; the absence of attribution is not zero cost.
- 53291428189 (cape-only 1.21.4) and 53291431764 (cape-only 26.3) used the same 624db filter and failed for the same display-name reason. Stable-ID revision 2aee corrected the analyzer and all three final runs above passed without modifying original benchmark assertions or production code.

No causal runtime patch follows from these recordings. There is no instrumented baseline JFR in the original artifacts, so the current-only JFR cannot identify the cause of a separate roughly 4% CPU-p95 difference. A defensible next experiment must profile the pinned baseline and cape-only JAR in matched instrumented passes, retain complete caller chains and OFF/ON phase identities, and compare normalized sampled observations separately from uninstrumented timing. No physical Android/desktop/laptop FPS, GPU time, Android loading fix, stable release or universal improvement is established.


## Phase-specific current profile reference

[summary.json](summary.json) is the compact reference for documentation; full original attribution.json files above retain every method and all 24 phase rows. Each case/enabled group combines six measured phases of 600 frames. Its durations refer to the instrumented profile, never the uninstrumented timing pass.

The large quad/matrix allocation totals pool OFF and ON phases. For current 1.21.4 BOOST ON specifically, there are 259 Java execution and 606 allocation samples over 132,317 ms. BiomeAccess.getBiome (class_4543.method_22393) accounts for 90 execution sample locations; allocation locations include Vec3d.add (137), Vec3d.unpackRgb (120), Vec3d.multiply (70), and DirectMethodHandle.allocateInstance (113). The latter sample location does not by itself establish a particular allocated class or caller. Native 26.3 BOOST ON has only 134 Java execution and 534 allocation observations over 82,454 ms; its leading Java execution locations have counts of nine or less, while allocation locations include Vec3.atLowerCornerWithOffset (98) and immutable-list iteration (97). The raw obfuscated descriptors and known allocation sample weights are retained in the compact JSON and full outputs. A sampled location alone is not a causal call-chain diagnosis.

These sparse current-only observations do not justify rewriting a Vanilla path or claiming an optimizer regression cause. The next experiment is matched baseline/current instrumented profiles with complete caller chains and the same phase identities, while retaining separate uninstrumented timing and every adverse result.

Primary Yarn 1.21.4+build.8 mapping references for the BOOST ON names are recorded in summary.json: BiomeAccess.getBiome and Vec3d.add/unpackRgb/multiply. These names describe sampled methods and do not establish the cause of a timing difference.
