# Cape-only production measurements — 4ffacfb

Measured 2 January 2027 in [production run 53230712715](https://github.com/VelowGaw/VelowClient/actions/runs/53230712715), candidate job `164847064517`. Source `4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b`; tested merge `6eb93506b3dacd89c5fb45175d95245f409d610f`; JAR SHA-256 `0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8`, 1,781,886 bytes. [Pinned machine-readable gate evidence](https://github.com/VelowGaw/VelowClient/blob/98ea7bb1ca496d707e0c3e4fa5dc374130fdb7f5/docs/2.0/jakarta/release-evidence.json) and the original Actions logs retain the measurement sources. Later documentation/archive commits do not change this production tree.

These are Linux software-rendered CI measurements. They do not prove phone, desktop GPU or laptop performance. Compare each engine only with itself. 1.21.11 and 26.3 intervals are measured between HUD callbacks; terrain coverage on those engines remains incomplete. The menu baseline is published 1.6 where available; the in-world tables compare options within the same current JAR. Long STACKS diagnostics have separate source/baseline identities and must not be conflated with these tables. These interval tables do not establish sustained physical-device FPS or universal-device support. A [separately labelled short FPS example](fps-recordings.md#recorded-short-ci-example-historical-source-4ffacfb) retains its exact source and short-window limits.

All five production launches, both separate STACKS diagnostics and the automated candidate gate passed. The candidate gate validates its declared checks; stable release still requires unfinished features/UI, Android loading, remote cape transport and matched physical Android/desktop/laptop evidence.

### Menu comparison: published 1.6 → candidate

| Minecraft | CPU p95 (ms) | Frame interval p95 (ms) |
| --- | ---: | ---: |
| 1.20.1 | 1.056 → 1.316 | 17.022 → 17.045 |
| 1.21.1 | 1.049 → 0.967 | 17.193 → 17.156 |
| 1.21.4 | 1.642 → 1.840 | 17.333 → 17.377 |
| 1.21.11 | N/A: no published baseline | Not measured |
| 26.3 | 0.282 → 0.606 | 41.620 → 41.761 |

### Ambient factory calls: option off → on (not FPS)

64 colocated smoke requests per burst at six blocks; nearby smoke and combat particles are checked separately.

| Minecraft | Elapsed p95 / burst (ms) | Allocated p95 / burst (bytes) |
| --- | ---: | ---: |
| 1.20.1 | 0.115 → 0.055 | 25600 → 1912 |
| 1.21.1 | 0.047 → 0.048 | 25600 → 1912 |
| 1.21.4 | 0.136 → 0.068 | 25600 → 1912 |
| 1.21.11 | 0.188 → 0.067 | 25600 → 1912 |
| 26.3 | 0.102 → 0.042 | 25600 → 1912 |

### Resting stacks: original → lighter (same JAR, 256 full stacks)

| Minecraft | Copies saved / frame | p50 (ms) | p95 (ms) | p99 (ms) |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 768 | 9.201 → 9.373 | 11.263 → 12.221 | 11.615 → 15.034 |
| 1.21.1 | 768 | 6.825 → 5.136 | 8.009 → 7.960 | 8.627 → 10.651 |
| 1.21.4 | 768 | 12.061 → 9.811 | 17.563 → 14.080 | 20.000 → 16.053 |
| 1.21.11 | 768 | 35.566 → 30.777 | 43.117 → 37.582 | 45.466 → 43.257 |
| 26.3 | 768 | 29.652 → 26.270 | 36.649 → 30.784 | 44.279 → 33.173 |

### Repeat of the lighter stacks comparison

| Minecraft | p50 ms | p95 ms | p99 ms | Render-thread allocation p95 (bytes) |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 9.208 → 7.277 | 11.557 → 8.904 | 12.885 → 10.263 | 2427968 → 1192496 |
| 1.21.1 | 6.262 → 5.172 | 7.678 → 6.478 | 8.838 → 7.283 | 1332880 → 687880 |
| 1.21.4 | 11.756 → 9.548 | 14.834 → 11.521 | 17.990 → 13.885 | 2241872 → 1043600 |
| 1.21.11 | 35.606 → 33.124 | 37.908 → 41.609 | 42.195 → 46.929 | 2372648 → 1441864 |
| 26.3 | 28.664 → 26.336 | 32.670 → 29.146 | 35.151 → 33.717 | 1436504 → 812680 |

### Vanilla → FPS Boost, 256 colocated full stacks

| Minecraft | p50 ms | p95 ms | p99 ms | Render-thread allocation p95 (bytes) |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 8.944 → 6.429 | 10.098 → 7.623 | 11.383 → 8.347 | 2425920 → 146048 |
| 1.21.1 | 6.787 → 4.524 | 8.961 → 5.594 | 10.245 → 5.908 | 1331280 → 143248 |
| 1.21.4 | 11.716 → 8.697 | 14.346 → 11.260 | 16.149 → 13.992 | 2241632 → 133512 |
| 1.21.11 | 35.172 → 21.918 | 38.643 → 25.644 | 41.539 → 29.162 | 2373912 → 267552 |
| 26.3 | 30.290 → 16.807 | 36.129 → 20.711 | 41.308 → 23.656 | 1436688 → 193040 |

## Separate long STACKS diagnostic: 1.21.4

The preserved [1.21.4 diagnostic artifact 18440031139](https://github.com/VelowGaw/VelowClient/actions/runs/53230712715/artifacts/18440031139) compares current cape-only source with `d31baaff20530f9cb7671a3ae82572e4bbd3fcba`, baseline JAR `c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178`. This is a different comparison from the published-1.6 menu baseline or same-JAR option toggles above. Both processes retain their 24 phase reports and raw interval/CPU/allocation arrays.

The BOOST_ON repetitions preserve a CPU p95 regression while allocation p95 is nearly flat:

| Repetition | CPU p95 ms, baseline → current | Allocated p95 bytes | Frame interval p95 ms | Frame interval p99 ms |
| --- | ---: | ---: | ---: | ---: |
| 0 | 4.690 → 4.897 | 120624 → 120784 | 39.503 → 39.721 | 44.141 → 44.263 |
| 1 | 4.656 → 4.868 | 120464 → 120544 | 39.493 → 40.089 | 43.271 → 44.327 |
| 2 | 4.809 → 4.986 | 122120 → 122056 | 42.315 → 43.011 | 46.606 → 47.220 |

JFR method attribution remains under investigation. Comparisons with older 52bb runs use different matched-baseline observations, so they do not isolate the performance effect of removing accessories. No runtime cause or fix is established by these percentiles alone.

## JFR observations from the same current build

The existing recordings were postprocessed in GitHub Actions; no new Minecraft timing run was substituted. [1.21.4 analysis 53292334972](https://github.com/VelowGaw/VelowClient/actions/runs/53292334972), artifact `18463148266`, and [26.3 analysis 53292339283](https://github.com/VelowGaw/VelowClient/actions/runs/53292339283), artifact `18463493116`, use diagnostic source `2aeea74a452d09969bdd5106906a6043aeff1652`. Their input recordings belong to production run `53230712715` and the current JAR above. They retain 24 phase reports, raw CPU/interval/allocation arrays, event attribution and input hashes. [Pinned attribution archive and retrospective limitations](https://github.com/VelowGaw/VelowClient/blob/44959119cefab7427269575e415fbc178bc531ca/docs/2.0/frame-diagnostics/stack-jfr-attribution/README.md) preserve the compact reports and complete per-phase method JSON on the isolated diagnostic branch.

Both analyses found execution and allocation observations within every measured phase, without missing/truncated/malformed stack or allocation-weight records. JFR recorded the rendering Java thread with the initial display name `main`; the analyzer identifies its stable Java thread ID through sampled Minecraft render/run roots, rather than filtering only the later name `Render thread`. Large event exports are streamed; source JFR files, checksums and compact reports are retained.

| Engine | Measured execution samples | Native-method samples | Allocation samples | Execution samples with a retained Velow frame | Allocation samples with a retained Velow frame |
| --- | ---: | ---: | ---: | ---: | ---: |
| 1.21.4 | 2279 | 8930 | 24326 | 33 | 0 |
| 26.3 | 1798 | 21422 | 10975 | 17 | 0 |

On 1.21.4, recurring sampled allocation paths include Minecraft item-quad handling, matrix-entry copies and singleton iterators. On 26.3, recurring paths include pose creation, item submission and item transforms; execution samples include vertex buffer work. These rows pool OFF/ON and STACKS/BOOST phases. The quad/matrix-heavy paths mostly arise outside BOOST_ON; they are not an established explanation for the BOOST_ON CPU regression. The current BOOST_ON phases have only 259/134 Java execution and 606/534 allocation samples for 1.21.4/26.3 respectively; attribution remains sparse. These are samples of the current build, not exact per-method CPU time or counts of all allocations. The absence of a retained Velow allocation frame does not prove zero Velow overhead. A Git-blob comparison of source d31 and current4ff found the main Yarn/native Optimizer, RenderBudget, SpatialIndex, StackData, item-copy/entity mixins, FrameMixin variants, ClientTools and HudOverlay unchanged. The diagnostic fixture disables all modules and bypasses UI gallery paths. Changed cape lookup/caching code has no explicit per-call allocation and is guarded by exact player identity; its causal involvement is not established. Without a matching profiled baseline, these recordings do not causally attribute the roughly 4% CPU p95 difference or justify a claimed fix. The unchanged-source native trace also cannot establish reset/range drift: it retained only its final OFF phase and captured its terminal scene after fixture cleanup. New isolated diagnostic work preserves phase-local state before assertions and cleanup without changing thresholds.

## What still needs work

Menu CPU p95 increased on 1.20.1, 1.21.4 and 26.3. The first STACKS comparison worsened both p95 and p99 on 1.20.1; 1.21.1 p99 also worsened. The repeated 1.21.11 comparison worsened p95 and p99 despite lower median and allocation. Even the particle burst elapsed p95 increased slightly on 1.21.1. These adverse results are retained alongside the favorable Boost scene. They cannot be dismissed as fixed by a smaller JAR or a successful launch.

Next work attributes CPU/allocation costs from preserved JFR recordings and retains phase-local fixture state when an assertion fails. No new runtime optimization is claimed by this documentation revision. Physical-device improvement and the reported Android blackscreen fix remain unproven.

Hasil ini belum membuktikan kenaikan FPS di HP/PC/laptop. Angka yang memburuk tetap dicatat. Fokus berikutnya mencari sumber beban CPU/alokasi dan mengujinya dengan build yang sama; rilis stabil menunggu persyaratan lengkap.
