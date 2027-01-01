package com.mrlowpr.jalandao.worldgen;

/** Lima wilayah dunia menurut posisi. Murni Java supaya bisa diuji sendiri. */
public enum Region {
    CENTRAL, NORTH, SOUTH, EAST, WEST;

    /** Jari-jari Central Plains dalam blok, diukur dari titik 0,0. */
    public static final int CENTER_RADIUS = 1500;

    public String nameKey() {
        return "region.jalandao." + name().toLowerCase(java.util.Locale.ROOT);
    }

    public static Region at(int x, int z) {
        // batas dibuat berkelok supaya tidak tampak seperti garis penggaris
        double bx = x + 120 * Math.sin(z / 170.0) + 50 * Math.sin(z / 47.0);
        double bz = z + 120 * Math.sin(x / 190.0) + 50 * Math.sin(x / 53.0);
        if (bx * bx + bz * bz <= (double) CENTER_RADIUS * CENTER_RADIUS) return CENTRAL;
        if (Math.abs(bx) > Math.abs(bz)) return bx > 0 ? EAST : WEST;
        return bz < 0 ? NORTH : SOUTH;
    }
}
