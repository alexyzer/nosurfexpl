package alexyzer.nosurfexpl;

import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

import static net.minecraft.network.chat.Component.literal;

public class NoSurfaceExplosionsConfig {

    public static Data get() {
        return AutoConfig.getConfigHolder(Data.class).getConfig();
    }

    public static boolean shouldSkipDimension(Level level) {
        var dimResLocs = get().getDimensionReslocs();
        return !(dimResLocs.isEmpty() | dimResLocs.contains(level.dimension().location()));
    }

    // Because I can't have transient data in ConfigData
    private static final ObjectArraySet<ResourceLocation> DIMENSION_FILTER_RESLOCS = ObjectArraySet.of();

    @Config(name = NoSurfaceExplosions.MOD_ID)
    public static class Data implements ConfigData {
        public int PROTECTION_DEPTH = 10;
        public boolean PROTECT_OCEAN_FLOOR = true;
        public List<String> DIMENSION_FILTER = List.of();

        public ObjectArraySet<ResourceLocation> getDimensionReslocs() {
            return DIMENSION_FILTER_RESLOCS;
        }

        @Override
        public void validatePostLoad() {
            PROTECTION_DEPTH = Math.max(PROTECTION_DEPTH, 0);
            updateDimFilterReslocs();
        }

        public void updateDimFilterReslocs() {
            DIMENSION_FILTER_RESLOCS.clear();
            for (String dimension : DIMENSION_FILTER) {
                var dimResLoc = ResourceLocation.tryParse(dimension);
                if (dimResLoc != null) DIMENSION_FILTER_RESLOCS.add(dimResLoc);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Client {
        public static Screen createConfigScreen(Screen parent) {
            var data = get();

            var config = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(literal("No Surface Explosions Config"));

            var entries = config.getOrCreateCategory(Component.empty());
            var entryBuilder = ConfigEntryBuilder.create();

            entries.addEntry(entryBuilder
                    .startIntField(literal("Protection Depth"), data.PROTECTION_DEPTH)
                    .setTooltip(literal("Range from the Surface in which Blocks are Protected from Explosions."))
                    .setSaveConsumer(v -> data.PROTECTION_DEPTH = v)
                    .setMin(0)
                    .build()
            );

            entries.addEntry(entryBuilder
                    .startBooleanToggle(literal("Protect Ocean Floor"), data.PROTECT_OCEAN_FLOOR)
                    .setTooltip(literal(
                            "Whether Ocean Floor is considered Surface.\n" +
                            "Disabling this Permits Ocean Floor Damage."
                    ))
                    .setSaveConsumer(v -> data.PROTECT_OCEAN_FLOOR = v)
                    .build()
            );

            entries.addEntry(entryBuilder
                    .startStrList(literal("Dimension Filter"), data.DIMENSION_FILTER)
                    .setTooltip(literal(
                            "Dimensions in which Protection applies.\n" +
                            "Leave empty to set all."
                    ))
                    .setSaveConsumer(v -> {
                        data.DIMENSION_FILTER = v;
                        data.updateDimFilterReslocs();
                    })
                    .setCellErrorSupplier(
                            dimension -> ResourceLocation.tryParse(dimension) == null
                                    ? Optional.of(literal("Expected Resource Location"))
                                    : Optional.empty()
                    )
                    .build()
            );

            config.setSavingRunnable(() -> AutoConfig.getConfigHolder(Data.class).save());
            return config.build();
        }
    }
}
