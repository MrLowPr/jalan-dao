package com.mrlowpr.jalandao.worldgen.map;

/** Arah gerbang sekte: selalu menghadap daratan. Murni Java supaya bisa diuji sendiri. */
public final class Coast {
    public interface Water {
        boolean at(int x, int z);
    }

    /** Arah gerbang. Denah aslinya menghadap selatan (+z); arah lain adalah putarannya. */
    public enum Facing {
        SOUTH, NORTH, EAST, WEST;

        public int x(int dx, int dz) {
            return switch (this) { case SOUTH -> dx; case NORTH -> -dx; case EAST -> dz; case WEST -> -dz; };
        }

        public int z(int dx, int dz) {
            return switch (this) { case SOUTH -> dz; case NORTH -> -dz; case EAST -> -dx; case WEST -> dx; };
        }

        public boolean sideways() {
            return this == EAST || this == WEST;
        }

        /** Memutar sifat "facing=..." pada teks blok. */
        public String turn(String block) {
            int at = block.indexOf("facing=");
            if (at < 0 || this == SOUTH) return block;
            int start = at + 7;
            int end = start;
            while (end < block.length() && Character.isLetter(block.charAt(end))) end++;
            int dx = 0;
            int dz = 0;
            switch (block.substring(start, end)) {
                case "south" -> dz = 1;
                case "north" -> dz = -1;
                case "east" -> dx = 1;
                case "west" -> dx = -1;
                default -> {
                    return block;
                }
            }
            int nx = x(dx, dz);
            int nz = z(dx, dz);
            String name = nz > 0 ? "south" : nz < 0 ? "north" : nx > 0 ? "east" : "west";
            return block.substring(0, start) + name + block.substring(end);
        }
    }

    /** @param bridge jarak air dari gerbang sampai daratan; 0 bila gerbang sudah di darat */
    public record Gate(Facing facing, int bridge) {}

    private static final int HALF_DEPTH = Canvas.DEPTH / 2;
    private static final int LIMIT = 768;

    private Coast() {}

    public static Gate choose(int cx, int cz, Water water) {
        Facing best = Facing.SOUTH;
        int shortest = Integer.MAX_VALUE;
        for (Facing facing : Facing.values()) {
            for (int d = 8; d <= LIMIT && d < shortest; d += 16) {
                if (!dry(cx, cz, facing, d, water) || !dry(cx, cz, facing, d + 24, water)) continue;
                best = facing;
                shortest = d;
            }
            if (shortest == 8) break;
        }
        return new Gate(best, shortest == Integer.MAX_VALUE || shortest == 8 ? 0 : shortest);
    }

    private static boolean dry(int cx, int cz, Facing facing, int d, Water water) {
        return !water.at(cx + facing.x(0, HALF_DEPTH + d), cz + facing.z(0, HALF_DEPTH + d));
    }
}
