package com.mrlowpr.jalandao.worldgen.map;

/**
 * Bentuk permukiman, dihitung per kolom supaya kota sebesar apa pun bisa dibuat chunk demi chunk.
 * Tinggi 0 adalah lantai dasar. Murni Java.
 */
public final class CityShape {
    public interface Out {
        void set(int y, String block);

        default void npc(int y, String kind) {}
    }

    private static final int CELL = 20;

    private static final String PAVE = "jalandao:courtyard_stone";
    private static final String BRICK = "jalandao:dao_bricks";
    private static final String CARVED = "jalandao:carved_dao_stone";
    private static final String WALL = "jalandao:cloud_wall";
    private static final String PILLAR = "jalandao:crimson_pillar";
    private static final String PLANK = "jalandao:crimson_planks";
    private static final String SOIL = "jalandao:spirit_soil";
    private static final String LANTERN = "jalandao:dao_lantern";
    private static final String MAT = "jalandao:meditation_mat";
    private static final String SHELF = "jalandao:scroll_shelf";
    private static final String CHEST = "jalandao:dao_chest";

    private CityShape() {}

    /** Kolom (lx, lz) dihitung dari sudut barat laut permukiman. */
    public static void column(MapPlan.Settlement s, int lx, int lz, Out out) {
        int size = s.kind().size;
        int u = lx - size / 2;
        int v = lz - size / 2;
        boolean west = u < 0;
        boolean north = v < 0;
        int au = west ? -u - 1 : u;
        int av = north ? -v - 1 : v;
        boolean village = s.kind() == MapPlan.Kind.VILLAGE;
        int street = village ? 3 : 5;
        int half = size / 2;

        // tembok dan gerbang
        int edge = Math.max(au, av);
        if (edge >= half - 3) {
            out.set(0, BRICK);
            wall(village, Math.min(au, av), edge - (half - 3), au > av, west, north, out);
            return;
        }
        // balai pusat di utara persimpangan
        int hw = switch (s.kind()) { case CAPITAL -> 96; case CITY -> 52; case TOWN -> 36; case VILLAGE -> 18; };
        int hd = switch (s.kind()) { case CAPITAL -> 72; case CITY -> 40; case TOWN -> 28; case VILLAGE -> 14; };
        if (north && au < hw / 2 + 4 && av >= street && av < hd + 12) {
            palace(s, u + hw / 2, av - 8, hw, hd, au, av, out);
            return;
        }
        // jalan utama
        if (au < street || av < street) {
            out.set(0, au < street - 1 && av < street - 1 ? PAVE : "jalandao:polished_dao_stone");
            int along = Math.max(au, av);
            if (Math.min(au, av) == street - 1 && along % 16 == 8) lamp(out, 1);
            return;
        }
        // petak rumah
        int a = au - street;
        int b = av - street;
        int i = a / CELL;
        int j = b / CELL;
        boolean fits = street + (i + 1) * CELL <= half - 5 && street + (j + 1) * CELL <= half - 5
                && !(north && street + i * CELL < hw / 2 + 4 && street + j * CELL < hd + 12);
        int p = a % CELL - 2;
        int q = b % CELL - 2;
        if (!fits || p < 0 || p > 15 || q < 0 || q > 15) {
            out.set(0, fits ? PAVE : SOIL);
            return;
        }
        int mix = i * 73856093 ^ j * 19349663 ^ ((west ? 1 : 0) + (north ? 2 : 0) + 1) * 83492791 ^ s.x() * 31 + s.z();
        mix = (mix ^ mix >>> 16) * 0x45D9F3B;
        int hash = Math.floorMod(mix ^ mix >>> 16, 100);
        Lot lot = new Lot(p, q, west, north, out);
        boolean resident = Math.floorMod(mix >>> 8, village ? 2 : 9) == 0;
        if (hash < 55) {
            house(lot);
            if (resident && p == 4 && q == 5) out.npc(1, hash % 2 == 0 ? "petani" : "pemburu");
        } else if (hash < 72) {
            shop(lot);
            if (resident && p == 7 && q == 7) out.npc(1, new String[]{"pedagang", "tabib", "pandai_artefak"}[hash % 3]);
        } else if (hash < 84) {
            inn(lot);
            if (resident && p == 10 && q == 5) out.npc(1, hash % 2 == 0 ? "pengembara" : "pendekar");
        } else {
            garden(lot);
        }
    }

    private static void wall(boolean village, int along, int depth, boolean eastWest, boolean west, boolean north, Out out) {
        int gate = village ? 3 : 5;
        if (along < gate) {
            // gerbang: terbuka, beratap di atasnya
            out.set(0, PAVE);
            if (!village) {
                out.set(7, PLANK);
                out.set(8, "jalandao:jade_tile");
                if (depth == 1) out.set(9, "jalandao:jade_tile");
            }
            return;
        }
        if (along == gate) {
            for (int y = 1; y <= (village ? 3 : 8); y++) out.set(y, PILLAR);
            out.set(village ? 4 : 9, LANTERN);
            return;
        }
        if (village) {
            if (depth == 1) out.set(1, BRICK);
            return;
        }
        for (int y = 1; y <= 5; y++) out.set(y, y == 5 ? CARVED : BRICK);
        if (depth != 1 && along % 2 == 0) out.set(6, BRICK);
    }

    private static void lamp(Out out, int y) {
        out.set(y, PILLAR);
        out.set(y + 1, PILLAR);
        out.set(y + 2, LANTERN);
    }

    /** Petak 16×16; q=0 menghadap jalan utama. Petak di barat dan utara adalah cermin. */
    private record Lot(int p, int q, boolean west, boolean north, Out out) {
        void set(int y, String block) {
            out.set(y, block);
        }

        /** Atap limas dari tepi persegi (x1..x2, z1..z2). */
        void roof(int x1, int z1, int x2, int z2, int y, String tile) {
            if (p < x1 || p > x2 || q < z1 || q > z2) return;
            int dx = Math.min(p - x1, x2 - p);
            int dz = Math.min(q - z1, z2 - q);
            int layer = Math.min(Math.min(dx, dz), 4);
            if (layer == 4) {
                out.set(y + 4, tile);
                return;
            }
            String facing = dz <= dx ? ((q - z1 <= z2 - q) != north ? "south" : "north")
                    : ((p - x1 <= x2 - p) != west ? "east" : "west");
            out.set(y + layer, dx == dz ? tile : tile + "_stairs[facing=" + facing + "]");
        }
    }

    /** Dinding luar dengan tiang, jendela, dan (opsional) pintu di sisi jalan. */
    private static boolean shell(Lot t, int floor, int height, boolean door) {
        int p = t.p;
        int q = t.q;
        if (p < 1 || p > 14 || q < 2 || q > 13) return false;
        boolean edge = p == 1 || p == 14 || q == 2 || q == 13;
        t.set(floor, edge ? BRICK : PLANK);
        if (!edge) return true;
        boolean post = (p == 1 || p == 14) && (q == 2 || q == 13 || q == 8) || (q == 2 || q == 13) && (p == 5 || p == 10);
        for (int y = 1; y <= height; y++) {
            if (post) t.set(floor + y, PILLAR);
            else if (door && q == 2 && (p == 7 || p == 8) && y <= 3) continue;
            else if (y == 2 && (p == 3 || p == 12 || q == 5 || q == 11)) continue;
            else t.set(floor + y, WALL);
        }
        return false;
    }

    /** Rumah: ruang tamu di depan, dua kamar di belakang. */
    private static void house(Lot t) {
        if (shell(t, 0, 4, true)) {
            int p = t.p;
            int q = t.q;
            if (q == 8 && p != 4 && p != 11 || p == 7 && q > 8) {
                for (int y = 1; y <= 4; y++) t.set(y, WALL);
            } else if ((p == 2 || p == 13) && q == 3) {
                t.set(1, LANTERN);
            } else if (p == 12 && q == 6) {
                t.set(1, CHEST);
            } else if (q == 11 && (p == 3 || p == 11)) {
                t.set(1, MAT);
            } else if (q == 12 && (p == 5 || p == 9)) {
                t.set(1, SHELF);
            } else if (p == 7 && q == 5) {
                t.set(1, CARVED);
            }
        }
        t.roof(0, 1, 15, 14, 5, "jalandao:jade_tile");
    }

    /** Toko: etalase terbuka, meja dagang, dan gudang belakang. */
    private static void shop(Lot t) {
        int p = t.p;
        int q = t.q;
        if (q == 2 && p > 1 && p < 14) {
            t.set(0, BRICK);
            if (p == 5 || p == 10) for (int y = 1; y <= 4; y++) t.set(y, PILLAR);
            if (p == 3 || p == 12) t.set(4, LANTERN);
            if (p == 3 || p == 12) t.set(5, PLANK);
        } else if (shell(t, 0, 4, false)) {
            if (q == 5 && p >= 4 && p <= 11) {
                t.set(1, CARVED);
            } else if (q == 9 && p != 3) {
                for (int y = 1; y <= 4; y++) t.set(y, WALL);
            } else if (q == 12 && p >= 3 && p <= 12) {
                t.set(1, SHELF);
                t.set(2, SHELF);
            } else if (q == 10 && (p == 5 || p == 10)) {
                t.set(1, CHEST);
            }
        }
        t.roof(0, 1, 15, 14, 5, "jalandao:crimson_tile");
    }

    /** Penginapan dua lantai: aula bawah, empat kamar di atas. */
    private static void inn(Lot t) {
        int p = t.p;
        int q = t.q;
        boolean stairwell = p == 2 && q >= 5 && q <= 8;
        if (shell(t, 0, 4, true)) {
            if ((p == 5 || p == 10) && (q == 6 || q == 10)) t.set(1, CARVED);
            if (p == 13 && (q == 3 || q == 12)) t.set(1, LANTERN);
            if (p == 2 && q >= 5 && q <= 8) t.set(q - 4, stairs(t.north));
        }
        if (p >= 1 && p <= 14 && q >= 2 && q <= 13) {
            if (p == 1 || p == 14 || q == 2 || q == 13) {
                boolean post = (p == 1 || p == 14) && (q == 2 || q == 13) || (q == 2 || q == 13) && (p == 5 || p == 10);
                for (int y = 5; y <= 9; y++) {
                    if (post) t.set(y, PILLAR);
                    else if (y != 7 || p % 3 != 0 && q % 3 != 0) t.set(y, y == 5 ? PLANK : WALL);
                }
            } else {
                if (p == 2 && q == 9) t.set(5, stairs(t.north));
                else if (!stairwell) t.set(5, PLANK);
                boolean divider = p == 7 && q != 5 && q != 11 || q == 8 && p != 2 && p != 4 && p != 11;
                if (divider) for (int y = 6; y <= 9; y++) t.set(y, WALL);
                else if ((p == 12 || p == 4) && (q == 4 || q == 11)) t.set(6, MAT);
                else if (p == 13 && (q == 3 || q == 12)) t.set(6, LANTERN);
            }
        }
        t.roof(0, 1, 15, 14, 10, "jalandao:jade_tile");
    }

    private static String stairs(boolean north) {
        return "jalandao:crimson_tile_stairs[facing=" + (north ? "north" : "south") + "]";
    }

    private static void garden(Lot t) {
        int p = t.p;
        int q = t.q;
        t.set(0, SOIL);
        if (p >= 3 && p <= 9 && q >= 3 && q <= 9) {
            t.set(0, p == 3 || p == 9 || q == 3 || q == 9 ? "jalandao:jade_slate" : "minecraft:water");
        }
        int dx = Math.abs(p - 12);
        int dz = Math.abs(q - 12);
        if (dx + dz <= 3) {
            if (dx + dz <= 2) t.set(5, "jalandao:spirit_leaves[persistent=true]");
            t.set(4, "jalandao:spirit_leaves[persistent=true]");
        }
        if (dx == 0 && dz == 0) for (int y = 1; y <= 4; y++) t.set(y, "jalandao:blossom_trunk");
    }

    /**
     * Balai pusat (istana, kantor prefektur, balai distrik, atau kuil desa): aula utama di depan,
     * dua kamar samping, dan ruang dalam di belakang. x menuju timur, z menuju utara dari pintu depan.
     */
    private static void palace(MapPlan.Settlement s, int x, int z, int w, int d, int au, int av, Out out) {
        if (x < 0 || x >= w || z < 0 || z >= d) {
            out.set(0, au % 6 == 0 || av % 6 == 0 ? "jalandao:polished_dao_stone" : PAVE);
            return;
        }
        int height = s.kind() == MapPlan.Kind.CAPITAL ? 10 : s.kind() == MapPlan.Kind.VILLAGE ? 4 : 7;
        int side = w / 4;
        int back = d * 2 / 3;
        boolean edge = x == 0 || x == w - 1 || z == 0 || z == d - 1;
        out.set(0, edge ? CARVED : PLANK);
        boolean divider = !edge && (x == side || x == w - 1 - side) && !(z > d / 4 && z < d / 4 + 4)
                || !edge && z == back && x > side && x < w - 1 - side && Math.abs(x - w / 2) > 2;
        if (edge || divider) {
            for (int y = 1; y <= height; y++) {
                if (edge && (x % 6 == 0 || z % 6 == 0 || x == w - 1 || z == d - 1)) out.set(y, PILLAR);
                else if (z == 0 && Math.abs(x - w / 2) <= 2 && y <= 4) continue;
                else if (edge && y == 3 && (x + z) % 3 == 0) continue;
                else out.set(y, WALL);
            }
        } else if (x > side && x < w - 1 - side && (x - side) % 7 == 3 && z % 7 == 4 && z < back) {
            for (int y = 1; y <= height; y++) out.set(y, y == height ? LANTERN : PILLAR);
        } else if (z == back + (d - back) / 2 && x == w / 2) {
            out.set(1, "jalandao:gilded_plaque");
            out.set(2, "jalandao:gilded_plaque");
        } else if (z == d - 2 && x > side && x < w - 1 - side) {
            out.set(1, SHELF);
            out.set(2, SHELF);
        } else if ((x < side || x > w - 1 - side) && x % 5 == 2 && z % 6 == 3) {
            out.set(1, z > d / 2 ? CHEST : MAT);
        } else if ((x == 2 || x == w - 3) && z % 8 == 2) {
            out.set(1, LANTERN);
        }
        if (z == 4 && Math.abs(x - w / 2) == 5) out.npc(1, "penjaga");
        if (z == back + 2 && x == w / 2 && s.kind() != MapPlan.Kind.VILLAGE) out.npc(1, "tetua");
        // atap limas berlapis
        int dx = Math.min(x, w - 1 - x);
        int dz = Math.min(z, d - 1 - z);
        int layer = Math.min(Math.min(dx, dz) / 2, 6);
        out.set(height + 1 + layer, "jalandao:jade_tile");
        if (layer > 0 && Math.min(dx, dz) % 2 == 0) out.set(height + layer, "jalandao:jade_tile");
    }
}
