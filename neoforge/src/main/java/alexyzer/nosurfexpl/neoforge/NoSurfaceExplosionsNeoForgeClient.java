package alexyzer.nosurfexpl.neoforge;

import alexyzer.nosurfexpl.NoSurfaceExplosions;
import alexyzer.nosurfexpl.NoSurfaceExplosionsConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = NoSurfaceExplosions.MOD_ID, dist = Dist.CLIENT)
public class NoSurfaceExplosionsNeoForgeClient {
    public NoSurfaceExplosionsNeoForgeClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) ->
                NoSurfaceExplosionsConfig.Client.createConfigScreen(parent)
        );
    }
}
