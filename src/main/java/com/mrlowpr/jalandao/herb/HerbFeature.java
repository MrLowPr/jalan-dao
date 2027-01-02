package com.mrlowpr.jalandao.herb;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Rumpun tanaman obat saat chunk pegunungan dibuat. */
public class HerbFeature extends Feature<NoneFeatureConfiguration> {
    public HerbFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // kira-kira satu dari tiga chunk pegunungan
        if (context.chunkGenerator() instanceof FlatLevelSource || context.random().nextInt(3) != 0) return false;
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        int wanted = 1 + context.random().nextInt(2);
        int grown = 0;
        for (int attempt = 0; attempt < 12 && grown < wanted; attempt++) {
            if (HerbGrowth.grow(context.level(), minX + context.random().nextInt(16),
                    minZ + context.random().nextInt(16), context.random())) grown++;
        }
        return grown > 0;
    }
}
