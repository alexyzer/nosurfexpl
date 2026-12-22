package alexyzer.nosurfexpl.neoforge;

import net.neoforged.fml.common.Mod;

import alexyzer.nosurfexpl.ExampleMod;

@Mod(ExampleMod.MOD_ID)
public final class ExampleModNeoForge {
    public ExampleModNeoForge() {
        // Run our common setup.
        ExampleMod.init();
    }
}
