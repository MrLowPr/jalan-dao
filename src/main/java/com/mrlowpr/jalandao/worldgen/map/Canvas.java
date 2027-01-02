package com.mrlowpr.jalandao.worldgen.map;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Papan gambar 3D sebuah halaman sekte. x ke timur, z ke selatan (gerbang), y=0 lantai. Murni Java. */
public final class Canvas {
    public static final int WIDTH = 49;
    public static final int DEPTH = 65;

    public record Pos(int x, int y, int z) {}

    public record Npc(Pos pos, String kind) {}

    /** Bahan satu gaya bangunan. roof adalah nama genteng tanpa akhiran, mis. "jade". */
    public record Style(String floor, String wall, String pillar, String roof, String base, String lamp) {
        public String tile() {
            return "jalandao:" + roof + "_tile";
        }

        public String stairs(String facing) {
            return tile() + "_stairs[facing=" + facing + "]";
        }
    }

    /** Isi ruangan. */
    public enum Room {HALL, STUDY, BEDS, ALCHEMY, ARMORY, SHRINE, KITCHEN, TREASURE}

    public final Map<Pos, String> blocks = new LinkedHashMap<>();
    public final Map<Pos, String> loot = new LinkedHashMap<>();
    public final List<Npc> npcs = new ArrayList<>();

    public void set(int x, int y, int z, String block) {
        if (x < 0 || x >= WIDTH || z < 0 || z >= DEPTH || y < 0) return;
        blocks.put(new Pos(x, y, z), block.indexOf(':') < 0 ? "jalandao:" + block : block);
    }

    public void clear(int x, int y, int z) {
        blocks.remove(new Pos(x, y, z));
    }

    public String get(int x, int y, int z) {
        return blocks.get(new Pos(x, y, z));
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) set(x, y, z, block);
            }
        }
    }

    public void chest(int x, int y, int z, String table) {
        set(x, y, z, "dao_chest");
        loot.put(new Pos(x, y, z), table);
    }

    public void npc(int x, int y, int z, String kind) {
        clear(x, y, z);
        clear(x, y + 1, z);
        npcs.add(new Npc(new Pos(x, y, z), kind));
    }

    public void lamp(int x, int y, int z, Style s) {
        set(x, y + 1, z, s.pillar);
        set(x, y + 2, z, s.pillar);
        set(x, y + 3, z, s.lamp);
    }

    public void tree(int x, int y, int z) {
        for (int dy = 1; dy <= 4; dy++) set(x, y + dy, z, "blossom_trunk");
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d = Math.abs(dx) + Math.abs(dz);
                if (d <= 3) set(x + dx, y + 4, z + dz, "spirit_leaves[persistent=true]");
                if (d <= 2) set(x + dx, y + 5, z + dz, "spirit_leaves[persistent=true]");
            }
        }
    }

    public void bamboo(int x, int y, int z, int height) {
        for (int dy = 1; dy <= height; dy++) set(x, y + dy, z, "bamboo_pillar");
        set(x, y + height + 1, z, "spirit_leaves[persistent=true]");
    }

    /** Kolam bertepi. */
    public void pond(int x1, int z1, int x2, int z2, int y, String rim) {
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
                set(x, y, z, edge ? rim : "minecraft:water");
            }
        }
    }

    /** Teras batu padat setinggi height di atas y, dengan tangga di sisi selatan. */
    public void terrace(int x1, int z1, int x2, int z2, int y, int height, String side, String top) {
        fill(x1, y + 1, z1, x2, y + height, z2, side);
        fill(x1, y + height, z1, x2, y + height, z2, top);
        int mid = (x1 + x2) / 2;
        for (int step = 0; step < height; step++) {
            int z = z2 + height - step;
            for (int x = mid - 2; x <= mid + 2; x++) {
                fill(x, y + 1, z, x, y + step, z, side);
                set(x, y + step + 1, z, "dao_brick_stairs[facing=north]");
            }
        }
    }

    // ---------- atap ----------

    /** Atap limas berjenjang dari persegi (x1..x2, z1..z2), dimulai pada tinggi y. */
    public void roof(int x1, int z1, int x2, int z2, int y, int layers, Style s) {
        for (int layer = 0; layer < layers; layer++) {
            int ax = x1 + layer, bx = x2 - layer, az = z1 + layer, bz = z2 - layer;
            if (ax > bx || az > bz) return;
            boolean last = layer == layers - 1;
            for (int x = ax; x <= bx; x++) {
                for (int z = az; z <= bz; z++) {
                    boolean edgeX = x == ax || x == bx;
                    boolean edgeZ = z == az || z == bz;
                    if (last || edgeX && edgeZ) set(x, y + layer, z, s.tile());
                    else if (edgeZ) set(x, y + layer, z, s.stairs(z == az ? "south" : "north"));
                    else if (edgeX) set(x, y + layer, z, s.stairs(x == ax ? "east" : "west"));
                }
            }
        }
        // ujung atap melengkung naik
        for (int x : new int[]{x1, x2}) for (int z : new int[]{z1, z2}) set(x, y + 1, z, s.tile());
    }

    /** Atap pelana memanjang timur-barat. */
    public void gable(int x1, int z1, int x2, int z2, int y, Style s) {
        for (int layer = 0; z1 + layer <= z2 - layer; layer++) {
            int az = z1 + layer, bz = z2 - layer;
            for (int x = x1; x <= x2; x++) {
                if (az == bz) set(x, y + layer, az, s.tile());
                else {
                    set(x, y + layer, az, s.stairs("south"));
                    set(x, y + layer, bz, s.stairs("north"));
                }
            }
            for (int z = az + 1; z < bz; z++) {
                set(x1 + 1, y + layer, z, s.wall);
                set(x2 - 1, y + layer, z, s.wall);
            }
        }
    }

    public static boolean inside(int dx, int dz, int r, int shape) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        return switch (shape) {
            case 0 -> dx * dx + dz * dz <= r * r + r;                    // bulat
            case 8 -> ax <= r && az <= r && ax + az <= r + r / 2;        // segi delapan
            case 6 -> az <= r && ax + az / 2 <= r;                       // segi enam
            default -> ax <= r && az <= r;                               // persegi
        };
    }

    public void disc(int cx, int y, int cz, int r, int shape, String block) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) if (inside(dx, dz, r, shape)) set(cx + dx, y, cz + dz, block);
        }
    }

    public void dome(int cx, int y, int cz, int r, int shape, Style s) {
        for (int layer = 0; r - layer * 2 >= 0; layer++) disc(cx, y + layer, cz, r - layer * 2, shape, s.tile());
        set(cx, y + r / 2 + 1, cz, s.lamp);
    }

    // ---------- bangunan berruang ----------

    /** Kerangka setempat: u sepanjang muka bangunan, v masuk dari pintu. */
    private record Frame(int x1, int z1, int x2, int z2, char door) {
        int width() {
            return door == 'S' || door == 'N' ? x2 - x1 + 1 : z2 - z1 + 1;
        }

        int depth() {
            return door == 'S' || door == 'N' ? z2 - z1 + 1 : x2 - x1 + 1;
        }

        int x(int u, int v) {
            return switch (door) { case 'S', 'N' -> x1 + u; case 'E' -> x2 - v; default -> x1 + v; };
        }

        int z(int u, int v) {
            return switch (door) { case 'S' -> z2 - v; case 'N' -> z1 + v; default -> z1 + u; };
        }

        String inward() {
            return switch (door) { case 'S' -> "north"; case 'N' -> "south"; case 'E' -> "west"; default -> "east"; };
        }
    }

    /**
     * Bangunan persegi. Tiap lantai punya ruang depan dan dua ruang belakang, diisi menurut rooms
     * (tiga per lantai). Lantai atas dicapai lewat tangga di sisi kiri.
     */
    public void house(int x1, int z1, int x2, int z2, int y, int floors, char door, Style s, Room... rooms) {
        Frame f = new Frame(x1, z1, x2, z2, door);
        int w = f.width(), d = f.depth();
        int height = 5;
        for (int floor = 0; floor < floors; floor++) {
            int base = y + floor * height;
            int back = d / 2 + 1;
            for (int u = 0; u < w; u++) {
                for (int v = 0; v < d; v++) {
                    int x = f.x(u, v), z = f.z(u, v);
                    boolean edge = u == 0 || v == 0 || u == w - 1 || v == d - 1;
                    set(x, base, z, edge ? s.base : s.floor);
                    for (int dy = 1; dy < height; dy++) clear(x, base + dy, z);
                    if (edge) {
                        boolean post = (u == 0 || u == w - 1) && (v == 0 || v == d - 1 || v == back)
                                || (v == 0 || v == d - 1) && u % 5 == 0;
                        boolean doorway = floor == 0 && v == 0 && Math.abs(u - w / 2) <= 1;
                        for (int dy = 1; dy < height; dy++) {
                            if (post) set(x, base + dy, z, s.pillar);
                            else if (doorway && dy <= 3) continue;
                            else if (dy == 2 && (u + v) % 3 == 1) continue;
                            else set(x, base + dy, z, s.wall);
                        }
                    }
                }
            }
            // sekat: dinding ruang belakang dengan dua pintu, dan pemisah kiri-kanan
            for (int u = 1; u < w - 1; u++) {
                for (int dy = 1; dy < height; dy++) {
                    boolean gap = dy <= 3 && (u == w / 4 + 1 || u == w - 2 - w / 4);
                    if (!gap) set(f.x(u, back), base + dy, f.z(u, back), s.wall);
                }
            }
            for (int v = back + 1; v < d - 1; v++) {
                for (int dy = 1; dy < height; dy++) set(f.x(w / 2, v), base + dy, f.z(w / 2, v), s.wall);
            }
            furnish(f, 2, 2, w - 3, back - 2, base, room(rooms, floor * 3), s);
            furnish(f, 1, back + 1, w / 2 - 1, d - 2, base, room(rooms, floor * 3 + 1), s);
            furnish(f, w / 2 + 1, back + 1, w - 2, d - 2, base, room(rooms, floor * 3 + 2), s);
        }
        for (int floor = 0; floor + 1 < floors; floor++) {
            // tangga lima anak sepanjang dinding kiri ruang depan
            int base = y + floor * height;
            for (int step = 1; step <= height; step++) {
                int x = f.x(1, step), z = f.z(1, step);
                for (int dy = step + 1; dy <= step + 3; dy++) clear(x, base + dy, z);
                set(x, base + step, z, s.stairs(f.inward()));
            }
        }
        int top = y + floors * height;
        for (int floor = 1; floor < floors; floor++) {
            // tepi atap di antara lantai
            int eave = y + floor * height;
            for (int x = x1 - 1; x <= x2 + 1; x++) {
                set(x, eave, z1 - 1, s.stairs("south"));
                set(x, eave, z2 + 1, s.stairs("north"));
            }
            for (int z = z1; z <= z2; z++) {
                set(x1 - 1, eave, z, s.stairs("east"));
                set(x2 + 1, eave, z, s.stairs("west"));
            }
        }
        roof(x1 - 1, z1 - 1, x2 + 1, z2 + 1, top, Math.min(5, Math.min(x2 - x1, z2 - z1) / 2 + 2), s);
    }

    private static Room room(Room[] rooms, int index) {
        return rooms[index % rooms.length];
    }

    private void furnish(Frame f, int u1, int v1, int u2, int v2, int y, Room room, Style s) {
        if (u2 < u1 || v2 < v1) return;
        int mid = (u1 + u2) / 2;
        for (int u = u1; u <= u2; u++) {
            for (int v = v1; v <= v2; v++) {
                int x = f.x(u, v), z = f.z(u, v);
                boolean far = v == v2;
                boolean side = u == u1 || u == u2;
                boolean corner = side && (v == v1 || far);
                String item = switch (room) {
                    case HALL -> corner ? s.lamp : far && u == mid ? "gilded_plaque"
                            : (u - u1) % 3 == 1 && (v - v1) % 3 == 1 ? "meditation_mat" : null;
                    case STUDY -> far ? "scroll_shelf" : side && v % 2 == 0 ? "scroll_shelf"
                            : u == mid && v == (v1 + v2) / 2 ? "carved_dao_stone" : null;
                    case BEDS -> side && (v - v1) % 2 == 0 ? "meditation_mat" : far && u == mid ? s.lamp : null;
                    case ALCHEMY -> far && (u - u1) % 2 == 0 ? "alchemy_furnace" : corner ? s.lamp : null;
                    case ARMORY -> side && v % 2 == 0 ? "crimson_fence" : far && u % 2 == 0 ? "crimson_fence" : null;
                    case SHRINE -> far && Math.abs(u - mid) <= 1 ? "gilded_plaque" : corner ? "spirit_crystal"
                            : u == mid && v == v2 - 2 ? "meditation_mat" : null;
                    case KITCHEN -> far ? (u % 2 == 0 ? "alchemy_furnace" : "crimson_planks")
                            : u == mid && v % 2 == 0 ? "carved_dao_stone" : null;
                    case TREASURE -> corner ? "spirit_crystal" : null;
                };
                if (item != null) set(x, y + 1, z, item);
            }
        }
        if (room == Room.ALCHEMY) {
            for (int u = u1; u <= u2; u++) for (int v = v1; v <= v2; v++) set(f.x(u, v), y, f.z(u, v), "alchemy_floor");
        }
        if (room == Room.TREASURE) chest(f.x(mid, v2), y + 1, f.z(mid, v2), "sekte_pusaka");
        else if (room == Room.BEDS || room == Room.ARMORY) chest(f.x(mid, v2), y + 1, f.z(mid, v2), "sekte");
    }

    /** Menara bertingkat (bulat, segi enam, atau delapan), tiap lantai dua ruang dan satu tangga. */
    public void tower(int cx, int cz, int r, int y, int floors, int shape, Style s, Room... rooms) {
        int height = 5;
        for (int floor = 0; floor < floors; floor++) {
            int base = y + floor * height;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (!inside(dx, dz, r, shape)) continue;
                    boolean edge = !inside(dx + 1, dz, r, shape) || !inside(dx - 1, dz, r, shape)
                            || !inside(dx, dz + 1, r, shape) || !inside(dx, dz - 1, r, shape);
                    set(cx + dx, base, cz + dz, edge ? s.base : s.floor);
                    for (int dy = 1; dy < height; dy++) {
                        clear(cx + dx, base + dy, cz + dz);
                        if (edge) {
                            if (floor == 0 && dz > 0 && Math.abs(dx) <= 1 && dy <= 3) continue;
                            if (dy == 2 && Math.floorMod(dx + dz, 3) == 0) continue;
                            set(cx + dx, base + dy, cz + dz, Math.abs(dx) == Math.abs(dz) ? s.pillar : s.wall);
                        } else if (dz == -1 && !(dy <= 3 && Math.abs(dx) <= 1)) {
                            set(cx + dx, base + dy, cz + dz, s.wall);
                        }
                    }
                }
            }
            disc(cx, base + height, cz, r + 1, shape, s.tile());
            Room room = room(rooms, floor);
            // ruang belakang sesuai fungsi, ruang depan untuk meditasi
            int back = -r + 2;
            set(cx, base + 1, cz + back, switch (room) {
                case STUDY -> "scroll_shelf";
                case ALCHEMY, KITCHEN -> "alchemy_furnace";
                case ARMORY -> "crimson_fence";
                case BEDS, HALL -> "meditation_mat";
                default -> "gilded_plaque";
            });
            set(cx - 1, base + 1, cz + back, room == Room.STUDY ? "scroll_shelf" : s.lamp);
            set(cx + 1, base + 1, cz + back, room == Room.STUDY ? "scroll_shelf" : s.lamp);
            if (room == Room.TREASURE) chest(cx + 2, base + 1, cz - 2, "sekte_pusaka");
            set(cx, base + 1, cz + 2, "meditation_mat");
        }
        // tangga di sisi timur ruang depan, dipasang setelah semua lantai
        for (int floor = 0; floor + 1 < floors; floor++) {
            int base = y + floor * height;
            int x = cx + (floor % 2 == 0 ? r - 2 : -(r - 2));
            for (int step = 1; step <= height; step++) {
                int z = cz - 1 + Math.min(r - 1, height) - step + 1;
                for (int dy = step + 1; dy <= step + 3; dy++) clear(x, base + dy, z);
                set(x, base + step, z, s.stairs("north"));
            }
        }
        dome(cx, y + floors * height + 1, cz, r, shape, s);
    }
}
