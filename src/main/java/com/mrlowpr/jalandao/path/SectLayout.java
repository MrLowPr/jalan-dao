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
            {"Mount Hua Sect", "Wudang Sect", "Shaolin Temple", "Beggar Sect", "Serene Cloud Pavilion",
                    "Spring Willow Sect", "High Heaven Pavilion", "Clear Pond Academy", "Taiyi Sect", "Sword God Sect"},
            {"Northern Heavenly Sword Sect", "Heaven Mystic Sect", "Snow Pine Temple", "Glacier Sword Sect"},
            {"Heavenly Demon Sect", "Tang Clan", "Emerald Serpent Hall", "Southern Flame Sect",
                    "Mist Marsh Temple", "Wild Beast Fortress", "Jungle Shadow Sect"},
            {"Kunlun Sect", "Sand Buddha Temple", "Crimson Dune Fortress"},
            {"Misty Cloud Sect", "Gusu Lan Sect", "Tide Listening Temple", "Flying Crane Sect"}};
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
                    radius = i % 2 == 0 ? 1300 : 3400;
                } else {
                    double axis = switch (region) {
                        case NORTH -> -Math.PI / 2;
                        case SOUTH -> Math.PI / 2;
                        case WEST -> Math.PI;
                        default -> 0;
                    };
                    angle = axis + Math.toRadians(-32 + 64.0 * i / (count - 1));
                    radius = i % 2 == 0 ? 7200 : 8400;
                }
                radius += random.nextInt(81) - 40;
                out.add(new Place(out.size(), NAMES[r][i], region,
                        (int) Math.round(Math.cos(angle) * radius), (int) Math.round(Math.sin(angle) * radius)));
            }
        }
        return out;
    }
}
