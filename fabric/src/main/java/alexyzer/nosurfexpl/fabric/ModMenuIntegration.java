package alexyzer.nosurfexpl.fabric;

import alexyzer.nosurfexpl.NoSurfaceExplosionsConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent ->
                // Use Cloth Config generated config screen
                AutoConfig.getConfigScreen(NoSurfaceExplosionsConfig.class, parent).get();
    }
}
