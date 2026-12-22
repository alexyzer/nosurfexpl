package alexyzer.nosurfexpl.mixin;

import alexyzer.nosurfexpl.NoSurfaceExplosionsConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.minecraft.world.level.Explosion.BlockInteraction.TRIGGER_BLOCK;
import static net.minecraft.world.level.levelgen.Heightmap.Types.*;

@Mixin(Explosion.class)
@SuppressWarnings("ToArrayCallWithZeroLengthArrayArgument")
public abstract class ExplosionMixin {
    @Shadow
    @Mutable
    private @Final Explosion.BlockInteraction blockInteraction;

    @Shadow
    private @Final Level level;

    @Shadow
    private @Final ObjectArrayList<BlockPos> toBlow;

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Explosion$BlockInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/Holder;)V",
            at = @At("TAIL")
    )
    private void setSurfaceExplosionParams(
            Level level, @Nullable Entity source, @Nullable DamageSource damageSource, @Nullable ExplosionDamageCalculator damageCalculator,
            double x, double y, double z, float radius, boolean fire, Explosion.BlockInteraction blockInteraction,
            ParticleOptions smallExplosionParticles, ParticleOptions largeExplosionParticles, Holder<SoundEvent> explosionSound,
            CallbackInfo ci
    ) {
        var config = NoSurfaceExplosionsConfig.get();
        if (nosurfexpl$shouldSkip(config)) return;

        // Only apply to surface explosions
        if (!nosurfexpl$isBelowSurface(Mth.floor(x), Mth.floor(y), Mth.floor(z), config))
            this.blockInteraction = Explosion.BlockInteraction.KEEP;
    }

    @Inject(
            method = "finalizeExplosion",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;shuffle(Ljava/util/List;Lnet/minecraft/util/RandomSource;)V")
    )
    private void excludeSurfaceBlocks(CallbackInfo ci) {
        var config = NoSurfaceExplosionsConfig.get();
        if (nosurfexpl$shouldSkip(config)) return;

        var positions = toBlow.toArray(new BlockPos[toBlow.size()]);
        toBlow.clear();
        for (BlockPos pos : positions) {
            if (nosurfexpl$isBelowSurface(pos.getX(), pos.getY(), pos.getZ(), config))
                toBlow.add(pos);
        }
    }

    @Unique
    private boolean nosurfexpl$isBelowSurface(int x, int y, int z, NoSurfaceExplosionsConfig.Data config) {
        var height = this.level.getHeight(MOTION_BLOCKING_NO_LEAVES, x, z);
        if (config.PROTECT_OCEAN_FLOOR)
            height = Math.min(height, this.level.getHeight(OCEAN_FLOOR, x, z));

        return (height - y) > config.PROTECTION_DEPTH;
    }

    @Unique
    private boolean nosurfexpl$shouldSkip(NoSurfaceExplosionsConfig.Data config) {
        // Inapplicable in roofed dimensions
        if (level.dimensionType().hasCeiling()) return true;
        // Keep Wind Charge explosions
        if (blockInteraction == TRIGGER_BLOCK) return true;
        // Apply Dimension Filter
        var filter = config.getDimensionReslocs();
        return !(filter.isEmpty() || filter.contains(level.dimension().location()));
    }
}
