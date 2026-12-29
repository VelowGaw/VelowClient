# VelowClient 1.4

One universal Fabric JAR for Minecraft Java **1.20.1, 1.21.1 and 1.21.4**. Use Java **17** for 1.20.1 or Java **21** for 1.21.1/1.21.4, Fabric Loader **0.20.1+**, and Fabric API matching your game version.

**Other versions:** keep using [1.3](https://github.com/VelowGaw/VelowClient/releases/tag/v1.3) for its additional 1.20.2–1.21.3 targets. The separate Java-25/26.3 port remains a development artifact, not part of the 1.4 universal JAR. Its terrain scheduling, debris, relay and two-client behavior are not release-validated.

## Changes

- A slate workspace with eight coordinated themes, IBM Plex Sans typography and an original ribbon logo.
- Appearance preferences are saved separately from optimization profiles. Theme changes do not change performance settings or badge sharing.
- Optional menu effects, an effects-off mode and reduced motion. Effects run only while the panel is open.
- Scrollable compact pages, bounded wheel input and tooltip hit testing that does not reuse stale hover state from clipped controls.
- Existing terrain, crowd, particle, entity, sound, frame-limit and badge controls remain available on the three release engines.
- Right Shift still opens/closes the panel, including on the title and pause screens. English and Indonesian labels are retained.

Badges alone start enabled. Optimizations and FPS limits start off. Existing performance settings and saved badge opt-outs carry over. Profiles preserve badge sharing and the independent TAB/nametag positions.

## Install or update

Place **`VelowClient-1.4.jar`** and the matching **Fabric API** in the Fabric instance's `mods` folder. Remove the previous VelowClient JAR, then start the Fabric profile. Press **Right Shift** to open the panel. Do not install the separate CI test mod or the 26.3 development artifact.

## Release checks

Only the **`release-candidate`** Actions artifact is eligible for publication. The earlier `universal` artifact is an intermediate input for game tests, not release approval.

The candidate gate requires successful builds and unit tests, the exact same JAR/checksum on all three game versions, all eight theme screenshots, inline badge screenshots in four position combinations, two independent clients without the relay, five paired frame-time scenes, ordered terrain uploads and eight chunk crossings. It also requires the separate development-port job to pass. The bundle includes `jar.sha256` and a machine-readable `release-evidence.json` linking these results to its source commit and Actions run.

Packaging rejects an incomplete or changed target matrix, incorrect engine metadata, duplicate ZIP entries, nested mods and leaked test drivers. Failed assembly does not replace a previously complete candidate. Release-tool regression tests also run with Python assertions disabled.

## Limits

Automated game checks use Linux with Mesa software rendering. Windows, macOS, physical desktop/laptop GPUs, Android launchers and replacement chunk renderers remain unverified. Paired frame times are workload-specific; this release makes no new universal FPS-gain claim. Badge markers are observable and are not proof of identity. Some servers filter them.

The 1.3 release stays available. To roll back, replace the mod JAR; the separate appearance file can remain in the config directory.
