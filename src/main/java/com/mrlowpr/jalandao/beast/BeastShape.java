package com.mrlowpr.jalandao.beast;

import java.util.ArrayList;
import java.util.List;

/**
 * Bentuk 3D monster sebagai tulang dan kubus. Koordinat: x kanan, y atas (tanah = 0), z ke depan,
 * satuan piksel model. Murni Java, dipakai client untuk model dan alat untuk melukis teksturnya.
 * Nama tulang menentukan animasinya: leg_a/leg_b, head, jaw, tail, seg, wing_l/wing_r, claw.
 */
public final class BeastShape {
    public enum Pattern {PLAIN, FUR, STRIPES, SCALES}

    /** u, v adalah tempat kubus di tekstur. */
    public static final class Box {
        public final int x, y, z, w, h, d, color;
        public final Pattern pattern;
        public int u, v;

        Box(int x, int y, int z, int w, int h, int d, int color, Pattern pattern) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
            this.color = color;
            this.pattern = pattern;
        }
    }

    public static final class Bone {
        public final String name;
        public final Bone parent;
        /** Titik putar, mutlak. */
        public final float x, y, z;
        /** Putaran diam (radian, konvensi ModelPart). */
        public float rx, ry, rz;
        public final List<Box> boxes = new ArrayList<>();

        private Bone(String name, Bone parent, float x, float y, float z) {
            this.name = name;
            this.parent = parent;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        Bone box(int bx, int by, int bz, int w, int h, int d, int color) {
            return box(bx, by, bz, w, h, d, color, Pattern.PLAIN);
        }

        Bone box(int bx, int by, int bz, int w, int h, int d, int color, Pattern pattern) {
            boxes.add(new Box(bx, by, bz, w, h, d, color, pattern));
            return this;
        }

        Bone turn(float pitch, float yaw, float roll) {
            rx = pitch;
            ry = yaw;
            rz = roll;
            return this;
        }
    }

    public static final int TEXTURE_WIDTH = 256;

    public final List<Bone> bones = new ArrayList<>();
    public int textureHeight;

    private Bone bone(String name, Bone parent, float x, float y, float z) {
        Bone bone = new Bone(name, parent, x, y, z);
        bones.add(bone);
        return bone;
    }

    /** Menyusun semua kubus di tekstur, baris demi baris. */
    private BeastShape pack() {
        int u = 0, v = 0, row = 0;
        for (Bone bone : bones) {
            for (Box box : bone.boxes) {
                int w = 2 * (box.w + box.d);
                int h = box.d + box.h;
                if (u + w > TEXTURE_WIDTH) {
                    u = 0;
                    v += row;
                    row = 0;
                }
                box.u = u;
                box.v = v;
                u += w;
                row = Math.max(row, h);
            }
        }
        textureHeight = 64;
        while (textureHeight < v + row) textureHeight *= 2;
        return this;
    }

    // ---------- kerangka bersama ----------

    private record Quad(Bone body, Bone head, Bone jaw) {}

    /** Hewan berkaki empat: badan, kepala dengan rahang dan mata, empat kaki. */
    private Quad quad(int bw, int bh, int bl, int legH, int legW, int hw, int hh, int hl,
                      int color, int dark, int eye, Pattern pattern) {
        Bone body = bone("body", null, 0, legH + bh / 2f, 0);
        body.box(-bw / 2, -bh / 2, -bl / 2, bw, bh, bl, color, pattern);
        Bone head = bone("head", body, 0, legH + bh * .75f, bl / 2f);
        head.box(-hw / 2, -hh / 2, 0, hw, hh, hl, color, pattern);
        head.box(-hw / 2 + 1, 0, hl, 2, 2, 1, eye).box(hw / 2 - 3, 0, hl, 2, 2, 1, eye);
        Bone jaw = bone("jaw", head, 0, legH + bh * .75f - hh / 2f, bl / 2f + 1);
        jaw.box(-hw / 3, -2, 0, hw / 3 * 2, 2, hl, dark);
        int sx = bw / 2 - legW / 2;
        int sz = bl / 2 - legW / 2 - 1;
        String[] names = {"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
        int[][] at = {{-sx, sz}, {sx, sz}, {-sx, -sz}, {sx, -sz}};
        for (int i = 0; i < 4; i++) {
            Bone leg = bone(names[i], body, at[i][0], legH + 1, at[i][1]);
            leg.box(-legW / 2, -legH - 1, -legW / 2, legW, legH + 1, legW, color, pattern);
            leg.box(-legW / 2, -legH - 1, legW / 2, legW, 2, 1, dark);
        }
        return new Quad(body, head, jaw);
    }

    private void horns(Bone head, int hw, int hh, int color, int length) {
        for (int side : new int[]{-1, 1}) {
            int x = side < 0 ? -hw / 2 : hw / 2 - 2;
            head.box(x, hh / 2, 2, 2, length, 2, color);
            head.box(x + side * 2, hh / 2 + length - 2, 0, 2, 2, 3, color);
        }
    }

    private void fangs(Bone head, int hh, int hl, int length) {
        head.box(-3, -hh / 2 - length, hl - 2, 1, length, 1, 0xF4EFE0).box(2, -hh / 2 - length, hl - 2, 1, length, 1, 0xF4EFE0);
    }

    /** Rantai ruas yang makin ke belakang (atau ke atas) makin kecil. */
    private Bone chain(String name, Bone parent, float x, float y, float z, int count, int size, float shrink,
                       int length, float rise, int color, int belly, Pattern pattern) {
        Bone last = parent;
        float px = y, pz = z;
        for (int i = 0; i < count; i++) {
            int s = Math.max(2, Math.round(size - i * shrink));
            Bone seg = bone(name + i, last, x, px, pz);
            seg.box(-s / 2, -s / 2, -length - 1, s, s, length + 2, color, pattern);
            if (belly >= 0) seg.box(-s / 2 + 1, -s / 2 - 1, -length, Math.max(1, s - 2), 1, length, belly);
            last = seg;
            px += rise;
            pz -= length;
        }
        return last;
    }

    private void wings(Bone body, int y, int z, int span, int chord, int color, int tip) {
        for (int side : new int[]{-1, 1}) {
            Bone wing = bone(side < 0 ? "wing_l" : "wing_r", body, side * 4, y, z);
            int half = span / 2;
            wing.box(side < 0 ? -half : 0, 0, -chord / 2, half, 2, chord, color, Pattern.FUR);
            Bone end = bone(side < 0 ? "wing_ltip" : "wing_rtip", wing, side * (4 + half), y, z);
            end.box(side < 0 ? -half : 0, 0, -chord / 2, half, 1, chord - 3, color, Pattern.FUR);
            end.box(side < 0 ? -half - 4 : half, 0, -chord / 2, 4, 1, chord - 6, tip);
        }
    }

    // ---------- tiap monster ----------

    public static BeastShape of(BeastKind kind) {
        BeastShape s = new BeastShape();
        switch (kind) {
            case FENGLAN -> s.fenglan();
            case HEITI_HU -> s.heitiHu();
            case DUWU_MANG -> s.duwuMang();
            case XIANGYA_ZHU -> s.xiangyaZhu();
            case JIALONG -> s.jialong();
            case ZILEI_DIAO -> s.zileiDiao();
            case JIUWEI_YAOHU -> s.jiuwei();
            case JINSHA_XIE -> s.jinshaXie();
            case XUANBING_XIONG -> s.xuanbingXiong();
            case ZHENLONG -> s.zhenlong();
            case FENGHUANG -> s.fenghuang();
            case QILIN -> s.qilin();
            case XUANWU -> s.xuanwu();
            case TAOTIE -> s.taotie();
            case QIONGQI -> s.qiongqi();
            case TAOWU -> s.taowu();
            case HUNDUN -> s.hundun();
        }
        return s.pack();
    }

    private void fenglan() {
        int fur = 0x9FB6C4, dark = 0x55697A, wind = 0x8FF0E6;
        Quad q = quad(8, 8, 16, 8, 3, 8, 7, 6, fur, dark, wind, Pattern.FUR);
        q.head.box(-2, -3, 6, 4, 3, 4, fur).box(-1, -1, 10, 2, 2, 1, 0x202428);
        q.head.box(-4, 3, 1, 2, 4, 2, dark).box(2, 3, 1, 2, 4, 2, dark);
        q.body.box(-5, -1, 1, 10, 6, 8, 0xC7DCE6, Pattern.FUR);
        q.body.box(-1, 4, -6, 2, 2, 10, wind);
        Bone tail = bone("tail0", q.body, 0, 15, -8);
        tail.box(-2, -2, -8, 4, 4, 8, fur, Pattern.FUR);
        bone("tail1", tail, 0, 15, -16).box(-2, -2, -6, 4, 4, 6, wind, Pattern.FUR);
    }

    private void heitiHu() {
        int black = 0x24242A, iron = 0x8A8F99, eye = 0xFFB020;
        Quad q = quad(12, 11, 20, 9, 4, 11, 9, 8, black, iron, eye, Pattern.STRIPES);
        q.head.box(-3, -4, 8, 6, 4, 3, iron).box(-1, -1, 11, 2, 2, 1, 0x101012);
        q.head.box(-5, 4, 2, 3, 3, 2, black).box(2, 4, 2, 3, 3, 2, black);
        q.head.box(-1, 2, 8, 2, 3, 1, iron);
        fangs(q.head, 9, 9, 3);
        for (int z = -8; z <= 6; z += 7) q.body.box(-5, 5, z, 10, 2, 5, iron, Pattern.SCALES);
        q.body.box(-7, -2, 3, 14, 7, 6, 0x3A3B44, Pattern.STRIPES);
        Bone tail = bone("tail0", q.body, 0, 18, -10);
        tail.box(-1, -1, -9, 3, 3, 9, black, Pattern.STRIPES);
        bone("tail1", tail, 0, 18, -19).box(-1, 0, -8, 3, 3, 8, iron, Pattern.STRIPES);
    }

    private void duwuMang() {
        int green = 0x3F6B3A, belly = 0xB9C77A, venom = 0x8E4BC0;
        Bone body = bone("body", null, 0, 4, 6);
        body.box(-4, -4, -6, 8, 8, 12, green, Pattern.SCALES);
        Bone neck = bone("neck", body, 0, 6, 11);
        neck.box(-3, -3, -3, 6, 12, 6, green, Pattern.SCALES).box(-2, -3, 3, 4, 12, 1, belly);
        Bone head = bone("head", neck, 0, 17, 11);
        head.box(-5, -2, -3, 10, 6, 11, green, Pattern.SCALES);
        head.box(-4, 1, 8, 2, 2, 1, 0xF2E53A).box(2, 1, 8, 2, 2, 1, 0xF2E53A);
        head.box(-2, 4, -1, 4, 1, 7, venom);
        fangs(head, 4, 9, 3);
        Bone jaw = bone("jaw", head, 0, 15, 10);
        jaw.box(-4, -2, 0, 8, 2, 8, belly).box(-1, 0, 8, 2, 0, 5, 0xC0304A);
        chain("seg", body, 0, 4, 0, 8, 8, .7f, 7, 0, green, belly, Pattern.SCALES);
        for (int i = 0; i < 5; i += 2) bones.get(bones.size() - 8 + i).box(-2, 2, -6, 4, 2, 4, venom);
    }

    private void xiangyaZhu() {
        int hide = 0x6B4A32, dark = 0x3D2A1E, ivory = 0xF1E8CE;
        Quad q = quad(12, 11, 17, 6, 4, 10, 9, 8, hide, dark, 0xE0401C, Pattern.FUR);
        q.head.box(-3, -4, 8, 6, 5, 3, 0xB07A68).box(-2, -2, 11, 1, 2, 1, dark).box(1, -2, 11, 1, 2, 1, dark);
        for (int side : new int[]{-1, 1}) {
            int x = side < 0 ? -6 : 4;
            q.head.box(x, -5, 6, 2, 2, 7, ivory).box(x, -3, 11, 2, 5, 2, ivory);
            q.head.box(side < 0 ? -7 : 4, 3, 1, 3, 4, 1, dark);
        }
        for (int z = -7; z <= 5; z += 3) q.body.box(-1, 5, z, 2, 3, 2, dark);
        bone("tail0", q.body, 0, 14, -8).box(-1, -5, -2, 2, 6, 2, dark);
    }

    private void jialong() {
        int blue = 0x2C6E9E, belly = 0xBFE3E0, fin = 0x5FD0C8, horn = 0xE8E2CA;
        Bone body = bone("body", null, 0, 10, 4);
        body.box(-5, -5, -8, 10, 10, 16, blue, Pattern.SCALES).box(-4, -6, -7, 8, 1, 14, belly);
        body.box(0, 5, -6, 1, 5, 12, fin);
        Bone neck = bone("neck", body, 0, 12, 11);
        neck.box(-4, -3, -3, 8, 12, 8, blue, Pattern.SCALES).box(-3, -3, 5, 6, 11, 1, belly);
        Bone head = bone("head", neck, 0, 23, 12);
        head.box(-5, -3, -3, 10, 8, 9, blue, Pattern.SCALES).box(-4, -3, 6, 8, 5, 7, blue, Pattern.SCALES);
        head.box(-5, 1, 6, 2, 2, 1, 0xFFD23A).box(3, 1, 6, 2, 2, 1, 0xFFD23A);
        head.box(-7, -1, 11, 1, 1, 9, fin).box(6, -1, 11, 1, 1, 9, fin);
        head.box(0, 5, -6, 1, 5, 9, fin);
        horns(head, 8, 9, horn, 7);
        bone("jaw", head, 0, 20, 14).box(-4, -3, -2, 8, 2, 10, belly).box(-3, -1, 6, 1, 2, 1, horn).box(2, -1, 6, 1, 2, 1, horn);
        chain("seg", body, 0, 10, -8, 7, 9, .9f, 8, -.9f, blue, belly, Pattern.SCALES).box(-6, -1, -14, 12, 2, 7, fin);
        legs(body, 6, 5, 7, blue, horn);
    }

    /** Dua pasang kaki pendek bercakar untuk naga. */
    private void legs(Bone body, int x, int legH, int spread, int color, int claw) {
        String[] names = {"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
        int[][] at = {{-x, spread}, {x, spread}, {-x, -spread}, {x, -spread}};
        for (int i = 0; i < 4; i++) {
            Bone leg = bone(names[i], body, at[i][0], legH + 2, at[i][1]);
            leg.box(-2, -legH - 2, -2, 4, legH + 4, 4, color, Pattern.SCALES);
            for (int t = -2; t <= 1; t += 3) leg.box(t, -legH - 2, 2, 1, 1, 3, claw);
        }
    }

    private void zileiDiao() {
        int violet = 0x6B3FA8, light = 0xC9A6FF, bolt = 0xFFF27A, beak = 0xE8B82C;
        Bone body = bone("body", null, 0, 14, 0);
        body.box(-5, -5, -8, 10, 10, 14, violet, Pattern.FUR).box(-4, -6, -4, 8, 2, 9, light);
        Bone head = bone("head", body, 0, 19, 6);
        head.box(-4, -2, -1, 8, 8, 8, light, Pattern.FUR);
        head.box(-3, 2, 7, 2, 2, 1, bolt).box(1, 2, 7, 2, 2, 1, bolt);
        head.box(-2, -1, 7, 4, 3, 5, beak).box(-1, -3, 10, 2, 2, 2, beak);
        head.box(-1, 6, -4, 2, 3, 7, bolt).box(-1, 8, -8, 2, 2, 5, bolt);
        wings(body, 17, 1, 44, 14, violet, bolt);
        Bone tail = bone("tail0", body, 0, 14, -8);
        tail.box(-5, -1, -11, 10, 2, 11, violet, Pattern.FUR).box(-2, -1, -16, 4, 1, 6, bolt);
        for (int side : new int[]{-1, 1}) {
            Bone leg = bone(side < 0 ? "leg_a1" : "leg_b1", body, side * 3, 10, 0);
            leg.box(-1, -10, -1, 2, 10, 2, beak).box(-2, -10, 1, 1, 1, 4, beak).box(1, -10, 1, 1, 1, 4, beak).box(0, -10, -4, 1, 1, 3, beak);
        }
    }

    private void jiuwei() {
        int red = 0xD9542B, white = 0xF6EEE4, ember = 0x6FD6FF;
        Quad q = quad(8, 8, 15, 9, 3, 9, 8, 6, red, white, ember, Pattern.FUR);
        q.head.box(-2, -4, 6, 4, 3, 5, white).box(-1, -2, 11, 2, 2, 1, 0x241A18);
        q.head.box(-5, 4, 1, 3, 6, 2, red).box(2, 4, 1, 3, 6, 2, red).box(-4, 5, 3, 1, 3, 1, white).box(3, 5, 3, 1, 3, 1, white);
        q.head.box(-1, 2, 6, 2, 2, 1, ember);
        q.body.box(-4, -5, 3, 8, 6, 5, white, Pattern.FUR);
        for (int i = 0; i < 9; i++) {
            float yaw = (i - 4) * .3f;
            float pitch = .35f + (i % 2) * .35f;
            Bone tail = bone("tail" + i, q.body, 0, 15, -7);
            tail.box(-2, -2, -13, 4, 4, 13, red, Pattern.FUR).box(-2, -2, -19, 4, 4, 6, white, Pattern.FUR);
            tail.turn(pitch, yaw, 0);
        }
    }

    private void jinshaXie() {
        int gold = 0xD9A92E, dark = 0x8A6417, sand = 0xF0D27A, eye = 0xC81E1E;
        Bone body = bone("body", null, 0, 7, 0);
        body.box(-7, -3, -9, 14, 6, 18, gold, Pattern.SCALES);
        for (int z = -7; z <= 5; z += 6) body.box(-6, 3, z, 12, 1, 4, dark);
        Bone head = bone("head", body, 0, 7, 9);
        head.box(-5, -3, 0, 10, 5, 5, sand, Pattern.SCALES);
        head.box(-3, 2, 3, 2, 1, 2, eye).box(1, 2, 3, 2, 1, 2, eye).box(-3, -4, 5, 1, 2, 2, dark).box(2, -4, 5, 1, 2, 2, dark);
        for (int side : new int[]{-1, 1}) {
            Bone arm = bone(side < 0 ? "claw_l" : "claw_r", body, side * 7, 7, 8);
            arm.box(side < 0 ? -7 : 0, -1, -1, 7, 3, 3, gold).box(side < 0 ? -10 : 5, -1, 1, 5, 3, 8, gold);
            arm.box(side < 0 ? -12 : 5, -2, 9, 7, 5, 6, sand, Pattern.SCALES);
            arm.box(side < 0 ? -12 : 10, -1, 15, 2, 3, 6, dark).box(side < 0 ? -7 : 5, -1, 15, 2, 3, 6, dark);
            for (int i = 0; i < 4; i++) {
                int z = 5 - i * 4;
                Bone leg = bone((i + (side > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + i + side : "leg_b" + i + side, body, side * 7, 7, z);
                leg.box(side < 0 ? -7 : 0, -1, -1, 7, 2, 2, dark).box(side < 0 ? -8 : 6, -7, -1, 2, 8, 2, gold);
            }
        }
        Bone t0 = bone("sting0", body, 0, 9, -9);
        t0.box(-3, -2, -8, 6, 6, 9, gold, Pattern.SCALES);
        Bone t1 = bone("sting1", t0, 0, 13, -16);
        t1.box(-3, -2, -3, 5, 10, 5, gold, Pattern.SCALES);
        Bone t2 = bone("sting2", t1, 0, 22, -14);
        t2.box(-2, -2, -2, 5, 5, 9, gold, Pattern.SCALES);
        Bone t3 = bone("sting3", t2, 0, 23, -5);
        t3.box(-2, -2, -1, 5, 5, 6, dark).box(-1, -6, 3, 2, 5, 2, eye);
    }

    private void xuanbingXiong() {
        int fur = 0xDCE9F2, dark = 0x7E98AE, ice = 0x7FD6F5;
        Quad q = quad(16, 14, 20, 9, 6, 10, 9, 7, fur, dark, 0x2E7BD6, Pattern.FUR);
        q.head.box(-3, -4, 7, 6, 5, 4, dark).box(-2, -1, 11, 4, 2, 1, 0x1C2630);
        q.head.box(-6, 3, 1, 3, 3, 2, fur).box(3, 3, 1, 3, 3, 2, fur);
        fangs(q.head, 9, 8, 2);
        q.body.box(-9, -3, 2, 18, 11, 9, fur, Pattern.FUR);
        int[][] crystals = {{-5, -7, 5}, {3, -5, 8}, {-2, 0, 10}, {4, 4, 6}, {-7, 5, 7}, {1, -9, 4}};
        for (int[] c : crystals) q.body.box(c[0], 7, c[1], 3, c[2], 3, ice).box(c[0] + 1, 7 + c[2], c[1] + 1, 1, 3, 1, 0xE8FBFF);
        bone("tail0", q.body, 0, 20, -10).box(-2, -2, -3, 4, 4, 3, fur, Pattern.FUR);
    }

    private void zhenlong() {
        int gold = 0xE8B422, belly = 0xF6E3A0, mane = 0xD9381E, horn = 0xF3EEDA;
        Bone body = bone("body", null, 0, 14, 4);
        body.box(-6, -6, -9, 12, 12, 18, gold, Pattern.SCALES).box(-5, -7, -8, 10, 1, 16, belly);
        for (int z = -8; z <= 6; z += 4) body.box(-1, 6, z, 2, 4, 2, mane);
        Bone neck = bone("neck", body, 0, 17, 12);
        neck.box(-5, -4, -4, 10, 14, 10, gold, Pattern.SCALES).box(-4, -4, 6, 8, 13, 1, belly).box(-1, 0, -7, 2, 10, 3, mane);
        Bone head = bone("head", neck, 0, 31, 14);
        head.box(-6, -4, -4, 12, 10, 10, gold, Pattern.SCALES).box(-5, -4, 6, 10, 6, 9, gold, Pattern.SCALES);
        head.box(-5, 2, 6, 3, 2, 1, 0xFF3B1F).box(2, 2, 6, 3, 2, 1, 0xFF3B1F);
        head.box(-8, -2, -5, 2, 9, 7, mane).box(6, -2, -5, 2, 9, 7, mane).box(-5, 6, -6, 10, 3, 6, mane);
        head.box(-9, 0, 12, 1, 1, 14, belly).box(8, 0, 12, 1, 1, 14, belly);
        horns(head, 10, 12, horn, 10);
        Bone jaw = bone("jaw", head, 0, 27, 17);
        jaw.box(-4, -3, -2, 8, 3, 11, belly).box(-3, -8, -1, 6, 5, 3, mane);
        jaw.box(-4, 0, 7, 1, 2, 1, horn).box(3, 0, 7, 1, 2, 1, horn);
        Bone end = chain("seg", body, 0, 14, -9, 10, 11, .85f, 9, 0, gold, belly, Pattern.SCALES);
        end.box(-1, -6, -18, 2, 12, 10, mane);
        int first = bones.indexOf(end) - 9;
        for (int i = 0; i < 8; i += 2) bones.get(first + i).box(-1, 4 - i / 3, -7, 2, 4, 4, mane);
        legs(body, 8, 7, 7, gold, horn);
        Bone rear = bones.get(first + 5);
        for (int side : new int[]{-1, 1}) {
            Bone leg = bone(side < 0 ? "leg_a3" : "leg_b3", rear, side * 5, 11, rear.z - 4);
            leg.box(-2, -6, -2, 4, 8, 4, gold, Pattern.SCALES).box(-2, -7, 2, 1, 1, 3, horn).box(1, -7, 2, 1, 1, 3, horn);
        }
    }

    private void fenghuang() {
        int red = 0xD93A1C, orange = 0xF58A1F, gold = 0xFFD447, teal = 0x27B5A5;
        Bone body = bone("body", null, 0, 18, 0);
        body.box(-4, -5, -7, 8, 10, 13, red, Pattern.FUR).box(-3, -6, -2, 6, 3, 8, gold);
        Bone neck = bone("neck", body, 0, 22, 6);
        neck.box(-2, -2, -2, 4, 11, 4, orange, Pattern.FUR);
        Bone head = bone("head", neck, 0, 32, 7);
        head.box(-3, -2, -3, 6, 6, 7, red, Pattern.FUR);
        head.box(-3, 1, 4, 1, 2, 1, teal).box(2, 1, 4, 1, 2, 1, teal);
        head.box(-1, -1, 4, 2, 3, 5, gold);
        for (int i = -1; i <= 1; i++) head.box(i * 2, 4, -4 - Math.abs(i), 1, 6 - Math.abs(i), 2, gold);
        wings(body, 21, 1, 48, 15, orange, gold);
        int[] colors = {red, orange, gold, teal, orange};
        for (int i = 0; i < 5; i++) {
            Bone tail = bone("tail" + i, body, 0, 17, -7);
            tail.box(-1, 0, -18, 3, 1, 18, colors[i], Pattern.FUR).box(-2, 0, -30, 5, 1, 12, colors[(i + 1) % 5], Pattern.FUR);
            tail.box(-3, 0, -36, 7, 1, 6, colors[(i + 3) % 5]);
            tail.turn(-.15f - (i % 2) * .2f, (i - 2) * .28f, 0);
        }
        for (int side : new int[]{-1, 1}) {
            Bone leg = bone(side < 0 ? "leg_a1" : "leg_b1", body, side * 2, 13, 0);
            leg.box(-1, -13, -1, 2, 13, 2, gold).box(-2, -13, 1, 1, 1, 4, gold).box(1, -13, 1, 1, 1, 4, gold);
        }
    }

    private void qilin() {
        int jade = 0x3FA87A, belly = 0xEAD9A0, flame = 0xF26A1B, horn = 0xF6E7B0, hoof = 0x5A3A22;
        Quad q = quad(10, 10, 18, 14, 3, 8, 8, 7, jade, hoof, 0xFFE15A, Pattern.SCALES);
        q.body.box(-4, -6, -8, 8, 1, 16, belly);
        q.body.box(-3, 4, 5, 6, 9, 5, jade, Pattern.SCALES).box(-1, 5, 2, 2, 11, 3, flame).box(-1, 5, -8, 2, 3, 10, flame);
        q.head.box(-3, -4, 7, 6, 5, 5, jade, Pattern.SCALES).box(-3, -4, 12, 6, 2, 1, belly);
        q.head.box(-6, -2, -2, 2, 8, 5, flame).box(4, -2, -2, 2, 8, 5, flame);
        q.head.box(-6, 0, 9, 1, 1, 8, horn).box(5, 0, 9, 1, 1, 8, horn);
        for (int side : new int[]{-1, 1}) {
            int x = side < 0 ? -4 : 2;
            q.head.box(x, 4, 1, 2, 9, 2, horn).box(x + side * 3, 9, 1, 3, 2, 2, horn).box(x + side * 4, 11, 1, 2, 4, 2, horn);
            q.head.box(x, 10, -3, 2, 2, 4, horn);
        }
        for (Bone bone : bones) if (bone.name.startsWith("leg")) {
            bone.box(-2, -12, -2, 4, 3, 4, flame, Pattern.FUR).box(-2, -15, -2, 4, 3, 4, hoof);
        }
        Bone tail = bone("tail0", q.body, 0, 21, -9);
        tail.box(-1, -1, -9, 2, 2, 9, jade, Pattern.SCALES);
        bone("tail1", tail, 0, 21, -18).box(-3, -4, -8, 6, 8, 8, flame, Pattern.FUR);
    }

    private void xuanwu() {
        int shell = 0x1E2A2C, ridge = 0x2F6E62, skin = 0x39504A, belly = 0x8F9E7A;
        Bone body = bone("body", null, 0, 10, 0);
        body.box(-12, -4, -13, 24, 5, 26, belly, Pattern.SCALES);
        body.box(-14, 1, -15, 28, 5, 30, shell, Pattern.SCALES).box(-11, 6, -12, 22, 5, 24, shell, Pattern.SCALES);
        body.box(-7, 11, -8, 14, 4, 16, shell, Pattern.SCALES);
        for (int x = -8; x <= 5; x += 6) for (int z = -9; z <= 6; z += 7) body.box(x, 11, z, 3, Math.abs(x + 1) < 5 ? 6 : 3, 3, ridge);
        Bone head = bone("head", body, 0, 11, 15);
        head.box(-3, -3, -2, 6, 6, 7, skin, Pattern.SCALES).box(-4, -3, 5, 8, 8, 9, skin, Pattern.SCALES);
        head.box(-4, 2, 14, 2, 2, 1, 0xFF5522).box(2, 2, 14, 2, 2, 1, 0xFF5522).box(-2, -3, 14, 4, 2, 2, ridge);
        bone("jaw", head, 0, 8, 20).box(-3, -2, 0, 6, 2, 8, belly);
        legs(body, 13, 6, 10, skin, 0xE4DCC0);
        // ular yang melilit punggung
        Bone s0 = bone("seg0", body, 0, 17, -14);
        s0.box(-2, -3, -2, 4, 4, 14, 0x4F9A5A, Pattern.SCALES);
        Bone s1 = bone("neck", s0, 0, 17, -2);
        s1.box(-2, -1, -2, 4, 13, 4, 0x4F9A5A, Pattern.SCALES);
        Bone snake = bone("tail0", s1, 0, 29, -1);
        snake.box(-3, -2, -3, 6, 5, 10, 0x4F9A5A, Pattern.SCALES).box(-3, 1, 7, 2, 1, 1, 0xFFE030).box(1, 1, 7, 2, 1, 1, 0xFFE030)
                .box(-1, -2, 7, 2, 0, 4, 0xC0304A);
    }

    private void taotie() {
        int bronze = 0x7A5B2E, green = 0x4C7A66, gold = 0xD8A93A, mouth = 0x5A0F14;
        Quad q = quad(16, 12, 16, 8, 6, 22, 14, 10, bronze, green, 0xFF2A12, Pattern.SCALES);
        q.head.box(-11, -9, 0, 22, 2, 9, mouth);
        for (int x = -10; x <= 8; x += 3) q.head.box(x, -10, 9, 2, 4, 2, 0xF1E8CE);
        q.head.box(-9, 2, 10, 5, 4, 1, gold).box(4, 2, 10, 5, 4, 1, gold).box(-8, 3, 11, 3, 2, 1, 0xFF2A12).box(5, 3, 11, 3, 2, 1, 0xFF2A12);
        q.head.box(-2, -5, 10, 4, 10, 2, green);
        horns(q.head, 20, 14, gold, 9);
        for (Box box : q.jaw.boxes) {
            q.jaw.boxes.set(0, new Box(-10, -8, 0, 20, 4, 11, green, Pattern.SCALES));
            break;
        }
        for (int x = -9; x <= 7; x += 4) q.jaw.box(x, -4, 9, 2, 3, 2, 0xF1E8CE);
        q.body.box(-10, 0, -2, 20, 9, 9, bronze, Pattern.SCALES);
        bone("tail0", q.body, 0, 16, -8).box(-2, -2, -10, 4, 4, 10, green, Pattern.SCALES);
    }

    private void qiongqi() {
        int hide = 0x8E1F24, dark = 0x2A1416, bone = 0xD9CDB4;
        Quad q = quad(10, 10, 19, 9, 4, 10, 9, 8, hide, dark, 0xFFE13A, Pattern.STRIPES);
        q.head.box(-3, -4, 8, 6, 4, 3, dark);
        q.head.box(-5, 4, 2, 2, 4, 2, dark).box(3, 4, 2, 2, 4, 2, dark);
        horns(q.head, 8, 9, bone, 6);
        fangs(q.head, 9, 9, 4);
        wings(q.body, 18, 2, 40, 13, dark, hide);
        for (int z = -7; z <= 5; z += 4) q.body.box(-1, 5, z, 2, 3, 2, bone);
        Bone tail = this.bone("tail0", q.body, 0, 17, -9);
        tail.box(-1, -1, -11, 3, 3, 11, hide, Pattern.STRIPES);
        this.bone("tail1", tail, 0, 17, -20).box(-2, -2, -6, 5, 5, 6, dark).box(0, 0, -10, 1, 1, 4, bone);
    }

    private void taowu() {
        int hair = 0x5B5148, dark = 0x2E2824, face = 0xB58A6E, ivory = 0xEDE3C8;
        Quad q = quad(14, 12, 19, 10, 5, 11, 11, 8, hair, dark, 0xFF1E1E, Pattern.FUR);
        q.head.box(-4, -5, 8, 8, 8, 1, face).box(-3, 0, 9, 2, 2, 1, 0xFF1E1E).box(1, 0, 9, 2, 2, 1, 0xFF1E1E);
        q.head.box(-7, -9, -2, 3, 16, 8, dark, Pattern.FUR).box(4, -9, -2, 3, 16, 8, dark, Pattern.FUR).box(-5, 5, -2, 10, 4, 8, dark, Pattern.FUR);
        q.head.box(-5, -6, 8, 2, 2, 6, ivory).box(3, -6, 8, 2, 2, 6, ivory).box(-5, -4, 12, 2, 5, 2, ivory).box(3, -4, 12, 2, 5, 2, ivory);
        q.body.box(-8, -8, -6, 16, 6, 14, dark, Pattern.FUR).box(-8, 2, 1, 16, 7, 10, hair, Pattern.FUR);
        Bone tail = bone("tail0", q.body, 0, 19, -9);
        tail.box(-3, -3, -13, 6, 6, 13, hair, Pattern.FUR);
        Bone mid = bone("tail1", tail, 0, 19, -22);
        mid.box(-2, -2, -12, 4, 4, 12, dark, Pattern.FUR);
        bone("tail2", mid, 0, 19, -34).box(-4, -4, -7, 8, 8, 7, dark, Pattern.FUR);
    }

    private void hundun() {
        int skin = 0xC9822F, dim = 0x8F4E1E, red = 0xE5542A, wing = 0x4A2A66;
        Bone body = bone("body", null, 0, 17, 0);
        body.box(-11, -9, -11, 22, 18, 22, skin, Pattern.FUR);
        body.box(-13, -6, -8, 26, 12, 16, skin, Pattern.FUR).box(-8, -6, -13, 16, 12, 26, skin, Pattern.FUR);
        body.box(-8, 9, -8, 16, 3, 16, red, Pattern.FUR).box(-8, -11, -8, 16, 2, 16, dim);
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < 3; i++) {
                Bone leg = bone((i + (side > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + i + side : "leg_b" + i + side, body, side * 9, 9, 8 - i * 8);
                leg.box(-3, -9, -3, 6, 10, 6, dim, Pattern.FUR);
            }
            for (int i = 0; i < 2; i++) {
                Bone w = bone((side < 0 ? "wing_l" : "wing_r") + i, body, side * 12, 23 - i * 5, 4 - i * 9);
                w.box(side < 0 ? -16 + i * 4 : 0, 0, -4, 16 - i * 4, 1, 8, wing, Pattern.FUR);
            }
        }
    }
}
