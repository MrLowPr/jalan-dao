package com.mrlowpr.jalandao.worldgen.map;

import com.mrlowpr.jalandao.path.SectLayout;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Arah gerbang tiap sekte dan jaringan jalan untuk dunia yang sedang dimuat. Dihitung dari generator
 * (bukan dari chunk), jadi pembangun kota dan pembangun sekte selalu mendapat jawaban yang sama.
 */
public final class SectSites {
    public record Plan(long seed, List<SectLayout.Place> sects, Map<Integer, Coast.Gate> gates,
                       List<MapPlan.Segment> roads) {
        public Coast.Facing facing(SectLayout.Place place) {
            return gates.get(place.index()).facing();
        }
    }

    private static final Map<String, BlockState> STATES = new ConcurrentHashMap<>();
    private static volatile Plan plan;

    private SectSites() {}

    public static Plan of(ServerLevel level) {
        Plan current = plan;
        if (current != null && current.seed() == level.getSeed()) return current;
        synchronized (SectSites.class) {
            if (plan != null && plan.seed() == level.getSeed()) return plan;
            var generator = level.getChunkSource().getGenerator();
            var random = level.getChunkSource().randomState();
            Coast.Water water = (x, z) -> generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random)
                    < level.getSeaLevel();
            List<SectLayout.Place> sects = SectLayout.all(level.getSeed());
            Map<Integer, Coast.Gate> gates = new ConcurrentHashMap<>();
            for (SectLayout.Place sect : sects) gates.put(sect.index(), Coast.choose(sect.x(), sect.z(), water));
            List<MapPlan.Segment> roads = MapPlan.roads(level.getSeed(), sect -> gates.get(sect.index()));
            plan = new Plan(level.getSeed(), sects, gates, roads);
            return plan;
        }
    }

    public static BlockState state(String text) {
        return STATES.computeIfAbsent(text, key -> {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), key, false).blockState();
            } catch (CommandSyntaxException error) {
                throw new IllegalStateException("blok peta tidak dikenal: " + key, error);
            }
        });
    }

    public static void clear() {
        plan = null;
    }
}
