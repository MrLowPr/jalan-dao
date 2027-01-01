package com.mrlowpr.jalandao.mixin;

import com.mrlowpr.jalandao.worldgen.Region;
import com.mrlowpr.jalandao.worldgen.RegionBiomes;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/** Mengganti bioma permukaan menurut wilayah. Nether tidak terpengaruh karena namanya tidak ada di tabel. */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {
    @Unique
    private volatile Map<String, Holder<Biome>> jalandao$byName;

    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("RETURN"), cancellable = true)
    private void jalandao$regional(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        Holder<Biome> original = cir.getReturnValue();
        String name = jalandao$name(original);
        if (name == null) return;
        // koordinat bioma dalam satuan 4 blok
        String wanted = RegionBiomes.replace(name, Region.at(x << 2, z << 2));
        if (wanted.equals(name)) return;
        Map<String, Holder<Biome>> map = jalandao$byName;
        if (map == null) {
            Map<String, Holder<Biome>> built = new HashMap<>();
            for (Holder<Biome> holder : ((BiomeSource) (Object) this).possibleBiomes()) {
                String key = jalandao$name(holder);
                if (key != null) built.put(key, holder);
            }
            jalandao$byName = map = built;
        }
        // hanya bioma yang memang milik sumber ini, supaya urutan fitur world generation tetap sah
        Holder<Biome> replacement = map.get(wanted);
        if (replacement != null) cir.setReturnValue(replacement);
    }

    @Unique
    private static String jalandao$name(Holder<Biome> holder) {
        return holder.unwrapKey()
                .filter(key -> key.location().getNamespace().equals("minecraft"))
                .map(key -> key.location().getPath())
                .orElse(null);
    }
}
