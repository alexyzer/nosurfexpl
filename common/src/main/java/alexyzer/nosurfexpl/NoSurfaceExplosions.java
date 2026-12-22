package alexyzer.nosurfexpl;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;

public final class NoSurfaceExplosions {
    public static final String MOD_ID = "nosurfexpl";

    public static void init() {
        AutoConfig.register(NoSurfaceExplosionsConfig.Data.class, Toml4jConfigSerializer::new);
    }
}
