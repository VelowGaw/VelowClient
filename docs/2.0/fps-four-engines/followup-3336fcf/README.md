# FPS settings repaint follow-up: 3336fcf

Production [53305372654](https://github.com/VelowGaw/VelowClient/actions/runs/53305372654) passed all five actual-game launches and the automated exact-JAR candidate gate on source 3336fcf31da6be6d13d21fcf03a27b6b0e0616e9. The candidate manifest records 830 Java test executions, 632 required captures and two independent clients per engine. Long STACKS diagnostics and the automatic preview archive were skipped by this dispatch; this is not full release approval.

The source difference from d7836280ec399de5e3ab4ad3ec2e96979404896b is confined to the shared HudCheck and 1.21.11 SmokeClient test drivers. Production source is unchanged. The candidate JAR was independently extracted and hashed: 1,818,029 bytes, SHA-256 9a94c28a9303e784b8075f642deccd3b64f75b8ca5bfbfc5ab952aae3816a848, matching the historical four-engine archive. Candidate artifact: 18468199494; universal artifact: 18468309461. [Audit and complete runtime metadata](audit.json) include all five recomputed exports and exact source/run/artifact/file hashes.

The historical native FPS settings PNG has zero exact custom-green pixels and captured stale/default state. It remains unchanged. This follow-up preserves original corrected native and 1.21.11 PNG/export bytes from the successful run. The fixture now requires at least 128 exact 0x18d25a pixels sampled every two pixels, with at most 100 recapture ticks. Both new images meet that color threshold at 1920×1080. Late-engine setup also visits FPS settings before the gallery and uses measured HUD bounds for drag/resize.

| Engine | Original artifact | Frames | Recorded seconds | Weighted average FPS | Instantaneous minimum | Instantaneous peak | 1% low |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 26.3 / Java 25 | 18469820062 | 1801 | 60.024879153 | 30.004 | 26.067 | 37.431 | 27.574 |
| 1.21.11 / Java 21 | 18469136620 | 1793 | 60.015591369 | 29.876 | 24.964 | 35.583 | 26.514 |

| Engine | Corrected original settings | Original raw 60-second export | JAR checksum |
| --- | --- | --- | --- |
| 26.3 | [PNG](26.3/fps-settings.png) | [JSON](26.3/velow-frames/frames-1798897776549-7638279259699000602.json) | [SHA-256](26.3/jar.sha256) |
| 1.21.11 | [PNG](1.21.11/fps-settings.png) | [JSON](1.21.11/velow-frames/frames-1798897847853-11214379300903869080.json) | [SHA-256](1.21.11/jar.sha256) |

These are recorder verification samples from separate CI runners with Mesa llvmpipe, VSync on, cap 120 and 1280×720 recording windows. They are not a before/after FPS comparison or physical-device results. The 1920×1080 setting images show a separate UI capture size. Raw runtime metadata records each CPU, GL/Java identity, loaded mods, heap, OS-reported memory and exact loaded JAR hash. JVM heap and OS memory remain distinct.

Arithmetic is recomputed directly from each raw interval: average=N×10⁹/Σinterval, instantaneous minimum/peak=10⁹/max/min interval, and 1% low=k×10⁹/Σslowest(k), k=ceil(N/100). Frame count, elapsed duration, first crossing of 60 seconds and exported percentiles also match within 0.001. All five candidate exports were audited; only these two follow-up original exports are duplicated here.

The historical all-panel narrow-window HUD has overlapping labels and the 720×480 Monitor lower text is small. These UI findings remain open. Newer-engine terrain pacing, physical-device optimization, Android loading and the remaining feature/release requirements remain incomplete.
