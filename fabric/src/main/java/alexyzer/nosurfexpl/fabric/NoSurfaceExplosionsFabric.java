package alexyzer.nosurfexpl.fabric;

import net.fabricmc.api.ModInitializer;

import alexyzer.nosurfexpl.NoSurfaceExplosions;

public final class NoSurfaceExplosionsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        NoSurfaceExplosions.init();
    }
}
