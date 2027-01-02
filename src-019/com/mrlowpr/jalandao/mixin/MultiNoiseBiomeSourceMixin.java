package com.mrlowpr.jalandao.mixin;

import com.mrlowpr.jalandao.worldgen.Region;
import com.mrlowpr.jalandao.worldgen.RegionBiomes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.Climate.Sampler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MultiNoiseBiomeSource.class})
public abstract class MultiNoiseBiomeSourceMixin {
   @Unique
   private volatile Map<String, Holder<Biome>> jalandao$byName;

   @Inject(
      method = {"getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void jalandao$regional(int var1, int var2, int var3, Sampler var4, CallbackInfoReturnable<Holder<Biome>> var5) {
      Holder var6 = (Holder)var5.getReturnValue();
      String var7 = jalandao$name(var6);
      if (var7 != null) {
         String var8 = RegionBiomes.replace(var7, Region.at(var1 << 2, var3 << 2));
         if (!var8.equals(var7)) {
            Object var9 = this.jalandao$byName;
            if (var9 == null) {
               HashMap var10 = new HashMap();

               for (Holder var12 : ((BiomeSource)this).possibleBiomes()) {
                  String var13 = jalandao$name(var12);
                  if (var13 != null) {
                     var10.put(var13, var12);
                  }
               }

               var9 = var10;
               this.jalandao$byName = var10;
            }

            Holder var14 = (Holder)var9.get(var8);
            if (var14 != null) {
               var5.setReturnValue(var14);
            }
         }
      }
   }

   @Unique
   private static String jalandao$name(Holder<Biome> var0) {
      return var0.unwrapKey().filter(var0x -> var0x.location().getNamespace().equals("minecraft")).map(var0x -> var0x.location().getPath()).orElse(null);
   }
}
