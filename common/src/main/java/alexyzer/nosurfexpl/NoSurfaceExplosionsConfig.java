package alexyzer.nosurfexpl;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Config(name = NoSurfaceExplosions.MOD_ID)
public class NoSurfaceExplosionsConfig implements ConfigData {
    public int PROTECTION_DEPTH = 3;
    public boolean PROTECT_OCEAN_FLOOR = true;

    public static NoSurfaceExplosionsConfig get() {
        return AutoConfig.getConfigHolder(NoSurfaceExplosionsConfig.class).getConfig();
    }

    public static Screen createConfigScreen(Screen parent) {
        var data = get();

        var config = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("No Surface Explosions Config"));

        var entries = config.getOrCreateCategory(Component.empty());
        var entryBuilder = ConfigEntryBuilder.create();

        entries.addEntry(entryBuilder
                .startIntField(Component.literal("Protection Depth"), data.PROTECTION_DEPTH)
                .setSaveConsumer(v -> data.PROTECTION_DEPTH = v)
                .setMin(0)
                .build()
        );

        entries.addEntry(entryBuilder
                .startBooleanToggle(Component.literal("Protect Ocean Floor"), data.PROTECT_OCEAN_FLOOR)
                .setSaveConsumer(v -> data.PROTECT_OCEAN_FLOOR = v)
                .build()
        );

        config.setSavingRunnable(() -> AutoConfig.getConfigHolder(NoSurfaceExplosionsConfig.class).save());
        return config.build();
    }

    @Override
    public void validatePostLoad() {
        PROTECTION_DEPTH = Math.max(PROTECTION_DEPTH, 0);
    }
}
