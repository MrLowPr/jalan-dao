package com.mrlowpr.jalandao.worldgen.map;

import com.mrlowpr.jalandao.path.SectLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Peta dunia: dua kekaisaran, delapan benua, sepuluh kerajaan, permukimannya, dan jalan yang
 * menghubungkan semuanya dengan sekte. Murni Java supaya bisa diuji sendiri.
 */
public final class MapPlan {
    public enum Kind {
        VILLAGE(96, "Desa"), TOWN(192, "Kota Distrik"), CITY(320, "Kota Prefektur"), CAPITAL(640, "Ibu Kota");

        public final int size;
        public final String label;

        Kind(int size, String label) {
            this.size = size;
            this.label = label;
        }
    }

    public record Settlement(String name, String continent, String empire, Kind kind, int x, int z) {
        public int minX() {
            return x - kind.size / 2;
        }

        public int minZ() {
            return z - kind.size / 2;
        }

        public boolean contains(int bx, int bz) {
            return bx >= minX() && bz >= minZ() && bx < minX() + kind.size && bz < minZ() + kind.size;
        }

        public String title() {
            return kind.label + " " + name + " · " + continent + " · " + empire;
        }
    }

    public record Segment(int x1, int z1, int x2, int z2) {}

    public static final String YUAN = "Great Yuan Empire";
    public static final String TANG = "Great Tang Empire";

    public static final List<Settlement> SETTLEMENTS = build();

    private MapPlan() {}

    private static List<Settlement> build() {
        List<Settlement> out = new ArrayList<>();
        out.add(new Settlement("Yuan", "Shenzhou", YUAN, Kind.CAPITAL, 0, -2200));
        out.add(new Settlement("Tang", "Leize", TANG, Kind.CAPITAL, 0, -10500));
        // kerajaan agung berpusat di kota prefektur, kerajaan kecil di kota distrik
        kingdom(out, "Tianyang", "Shenzhou", YUAN, Kind.CITY, 1600, -1400);
        kingdom(out, "Yunmeng", "Shenzhou", YUAN, Kind.TOWN, -1500, 1300);
        kingdom(out, "Canglan", "Qinglong", YUAN, Kind.CITY, 4300, 0);
        kingdom(out, "Chiyang", "Chiyan", YUAN, Kind.CITY, 0, 4300);
        kingdom(out, "Huayun", "Xuanbing", YUAN, Kind.TOWN, 0, -4500);
        kingdom(out, "Qingfeng", "Jinsha", YUAN, Kind.TOWN, -4300, 0);
        kingdom(out, "Ximen", "Fenglan", TANG, Kind.CITY, -3200, -10200);
        kingdom(out, "Beixue", "Houtu", TANG, Kind.CITY, 3200, -10200);
        kingdom(out, "Hanbing", "Leize", TANG, Kind.TOWN, -1100, -12200);
        kingdom(out, "Tieyan", "Leize", TANG, Kind.TOWN, 1100, -12200);
        return List.copyOf(out);
    }

    private static void kingdom(List<Settlement> out, String name, String continent, String empire, Kind seat, int x, int z) {
        out.add(new Settlement(name, continent, empire, seat, x, z));
        out.add(new Settlement(name + " Timur", continent, empire, Kind.VILLAGE, x + 520, z + 340));
        out.add(new Settlement(name + " Barat", continent, empire, Kind.VILLAGE, x - 520, z + 340));
    }

    public static Settlement settlementAt(int x, int z) {
        for (Settlement s : SETTLEMENTS) if (s.contains(x, z)) return s;
        return null;
    }

    /** Jalan: kursi kerajaan ke ibu kota kekaisarannya, desa ke kursinya, sekte ke permukiman terdekat. */
    public static List<Segment> roads(long seed) {
        List<Segment> out = new ArrayList<>();
        Settlement yuan = SETTLEMENTS.get(0);
        Settlement tang = SETTLEMENTS.get(1);
        link(out, yuan.x(), yuan.z(), yuan, tang);
        Settlement seat = null;
        for (Settlement s : SETTLEMENTS.subList(2, SETTLEMENTS.size())) {
            if (s.kind() != Kind.VILLAGE) {
                seat = s;
                link(out, s.x(), s.z(), s, s.empire().equals(YUAN) ? yuan : tang);
            } else {
                link(out, s.x(), s.z(), s, seat);
            }
        }
        for (SectLayout.Place sect : SectLayout.all(seed)) {
            Settlement near = null;
            for (Settlement s : SETTLEMENTS) {
                if (near == null || distance(s, sect) < distance(near, sect)) near = s;
            }
            // keluar dari gerbang selatan sekte dulu
            int gx = sect.x();
            int gz = sect.z() + 48;
            out.add(new Segment(gx, sect.z() + 30, gx, gz));
            link(out, gx, gz, null, near);
        }
        return out;
    }

    private static double distance(Settlement s, SectLayout.Place p) {
        return Math.hypot(s.x() - p.x(), s.z() - p.z());
    }

    /** Menyambung sebuah titik ke gerbang permukiman yang menghadapnya. */
    private static void link(List<Segment> out, int x, int z, Settlement from, Settlement to) {
        if (from != null) {
            int[] start = gate(from, to.x(), to.z());
            x = start[0];
            z = start[1];
        }
        int[] end = gate(to, x, z);
        out.add(new Segment(x, z, end[0], end[1]));
    }

    private static int[] gate(Settlement s, int towardX, int towardZ) {
        int dx = towardX - s.x();
        int dz = towardZ - s.z();
        int half = s.kind().size / 2;
        if (Math.abs(dx) > Math.abs(dz)) return new int[]{s.x() + (dx > 0 ? half : -half - 1), s.z()};
        return new int[]{s.x(), s.z() + (dz > 0 ? half : -half - 1)};
    }
}
