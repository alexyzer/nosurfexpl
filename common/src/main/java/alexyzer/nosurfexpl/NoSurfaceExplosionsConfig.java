package alexyzer.nosurfexpl;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = NoSurfaceExplosions.MOD_ID)
public class NoSurfaceExplosionsConfig implements ConfigData {
    public static int PROTECTION_DEPTH = 3;
    public static boolean PROTECT_OCEAN_FLOOR = true;

    @Override
    public void validatePostLoad() {
        PROTECTION_DEPTH = Math.max(PROTECTION_DEPTH, 0);
    }
}
