package com.mrlowpr.jalandao.path;

import com.mrlowpr.jalandao.worldgen.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Letak 28 sekte: jumlah per wilayah pasti, posisinya tetap untuk satu seed. Murni Java. */
public final class SectLayout {
    /** @param x pusat rencana; halaman sebenarnya digeser sedikit ke tanah yang rata */
    public record Place(int index, String name, Region region, int x, int z) {}

    private static final String[][] NAMES = {
            {"Azure Sword Sect", "Jade Peak Sect", "White Lotus Temple", "Golden Vajra Monastery", "Serene Cloud Pavilion",
                    "Spring Willow Sect", "Nine Bamboo Hall", "Clear Pond Academy", "Morning Dew Sect", "Harmony Dao Palace"},
            {"Frost Moon Sect", "Black Bone Hall", "Snow Pine Temple", "Glacier Sword Sect"},
            {"Thousand Poison Valley", "Blood Moon Sect", "Emerald Serpent Hall", "Southern Flame Sect",
                    "Mist Marsh Temple", "Wild Beast Fortress", "Jungle Shadow Sect"},
            {"Free Shadow Sect", "Sand Buddha Temple", "Crimson Dune Fortress"},
            {"Blossom Rain Sect", "Rising Sun Pavilion", "Tide Listening Temple", "Flying Crane Sect"}};
    /** Urutan wilayah sesuai NAMES. */
    private static final Region[] ORDER = {Region.CENTRAL, Region.NORTH, Region.SOUTH, Region.WEST, Region.EAST};

    private SectLayout() {}

    public static List<Place> all(long seed) {
        List<Place> out = new ArrayList<>(28);
        Random random = new Random(seed ^ 0x5EC7L);
        double turn = random.nextDouble() * Math.PI * 2;
        for (int r = 0; r < ORDER.length; r++) {
            Region region = ORDER[r];
            int count = NAMES[r].length;
            for (int i = 0; i < count; i++) {
                double angle;
                double radius;
                if (region == Region.CENTRAL) {
                    angle = turn + i * Math.PI * 2 / count;
                    radius = i % 2 == 0 ? 450 : 950;
                } else {
                    double axis = switch (region) {
                        case NORTH -> -Math.PI / 2;
                        case SOUTH -> Math.PI / 2;
                        case WEST -> Math.PI;
                        default -> 0;
                    };
                    angle = axis + Math.toRadians(-32 + 64.0 * i / (count - 1));
                    radius = i % 2 == 0 ? 2100 : 2800;
                }
                radius += random.nextInt(81) - 40;
                out.add(new Place(out.size(), NAMES[r][i], region,
                        (int) Math.round(Math.cos(angle) * radius), (int) Math.round(Math.sin(angle) * radius)));
            }
        }
        return out;
    }
}
