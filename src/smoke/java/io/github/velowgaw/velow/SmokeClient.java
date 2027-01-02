package io.github.velowgaw.velow;

import net.fabricmc.api.ClientModInitializer;

/** Keep new 2.0 classes out of the verifier when benchmarking an older JAR. */
public final class SmokeClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        if (Boolean.getBoolean("velow.menuBenchmark")) { MenuBenchmark.start(); return; }
        try {
            var check = (ClientModInitializer) Class.forName("io.github.velowgaw.velow.IntegrationCheck")
                    .getDeclaredConstructor().newInstance();
            check.onInitializeClient();
        } catch (ReflectiveOperationException e) { throw new AssertionError("Could not load integration driver", e); }
    }
}
