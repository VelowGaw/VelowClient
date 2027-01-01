# Continuous logical-pose previews (isolated diagnostic)

Production source base: 78982f609f7c48efc1eda3f7b481f37243340d34. This diagnostic is separate from the feature branch. Its new 1.21.4 test-only helper and frame mixin export actual production-JAR Minecraft rendering, including the new wing geometry. No old-wing artifact is substituted.

There are 26 clips: FRONT/BACK Vanilla controls, all 12 animated models, then the same 12 with reduced motion. Each contains 120 original 1920×1080 PNGs at logical times index/60 seconds. The HEAD hook pins the production animation clock before each real render; RETURN captures that framebuffer. Every frame records the render counter, exact logical clock, filename and SHA256. Existing staging, warmup and restoration are reused. The process exits after restoring the fixture.

Actions compares production source trees, validates the universal artifact hash, checks all 3,120 images, control noise, visible model motion and reduced-motion stability, then exports silent MP4 files with ffmpeg. There is no image interpolation, scaling or audio. Original PNGs, reports, video settings, logs and JAR provenance remain in the artifact. The full and reduced collections also receive concatenated silent videos.

**The exported rate of 60 presentation frames per second is not measured game FPS.** Logical sampling permits visual inspection of the animation curves; it does not establish continuous real-time behavior, physical Android/desktop/laptop speed or GPU time. Review the clips for stiffness and silhouette quality before declaring cosmetics complete. Production checks and physical performance evidence remain separate requirements.

Initial compile and actual capture are pending until their Actions jobs complete. Dispatch only with the exact new source/universal run. No release approval is implied.
