package alexyzer.nosurfexpl.fabric;

import alexyzer.nosurfexpl.NoSurfaceExplosionsConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return NoSurfaceExplosionsConfig.Client::createConfigScreen;
    }
}
