package com.mrlowpr.jalandao.beast;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class BeastShape {
   public static final int TEXTURE_WIDTH = 256;
   public final List<BeastShape.Bone> bones = new ArrayList<>();
   public int textureHeight;

   private BeastShape.Bone bone(String name, BeastShape.Bone parent, float x, float y, float z) {
      BeastShape.Bone bone = new BeastShape.Bone(name, parent, x, y, z);
      this.bones.add(bone);
      return bone;
   }

   private BeastShape pack() {
      int u = 0;
      int v = 0;
      int row = 0;

      for (BeastShape.Bone bone : this.bones) {
         for (BeastShape.Box box : bone.boxes) {
            int w = 2 * (box.w + box.d);
            int h = box.d + box.h;
            if (u + w > 256) {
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

      this.textureHeight = 64;

      while (this.textureHeight < v + row) {
         this.textureHeight *= 2;
      }

      return this;
   }

   private BeastShape.Quad quad(int bw, int bh, int bl, int legH, int legW, int hw, int hh, int hl, int color, int dark, int eye, BeastShape.Pattern pattern) {
      BeastShape.Bone body = this.bone("body", null, 0.0F, (float)legH + (float)bh / 2.0F, 0.0F);
      body.box(-bw / 2, -bh / 2, -bl / 2, bw, bh, bl, color, pattern);
      BeastShape.Bone head = this.bone("head", body, 0.0F, (float)legH + (float)bh * 0.75F, (float)bl / 2.0F);
      head.box(-hw / 2, -hh / 2, 0, hw, hh, hl, color, pattern);
      head.box(-hw / 2 + 1, 0, hl, 2, 2, 1, eye).box(hw / 2 - 3, 0, hl, 2, 2, 1, eye);
      BeastShape.Bone jaw = this.bone("jaw", head, 0.0F, (float)legH + (float)bh * 0.75F - (float)hh / 2.0F, (float)bl / 2.0F + 1.0F);
      jaw.box(-hw / 3, -2, 0, hw / 3 * 2, 2, hl, dark);
      int sx = bw / 2 - legW / 2;
      int sz = bl / 2 - legW / 2 - 1;
      String[] names = new String[]{"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
      int[][] at = new int[][]{{-sx, sz}, {sx, sz}, {-sx, -sz}, {sx, -sz}};

      for (int i = 0; i < 4; i++) {
         BeastShape.Bone leg = this.bone(names[i], body, (float)at[i][0], (float)(legH + 1), (float)at[i][1]);
         leg.box(-legW / 2, -legH - 1, -legW / 2, legW, legH + 1, legW, color, pattern);
         leg.box(-legW / 2, -legH - 1, legW / 2, legW, 2, 1, dark);
      }

      return new BeastShape.Quad(body, head, jaw);
   }

   private void horns(BeastShape.Bone head, int hw, int hh, int color, int length) {
      for (int side : new int[]{-1, 1}) {
         int x = side < 0 ? -hw / 2 : hw / 2 - 2;
         head.box(x, hh / 2, 2, 2, length, 2, color);
         head.box(x + side * 2, hh / 2 + length - 2, 0, 2, 2, 3, color);
      }
   }

   private void fangs(BeastShape.Bone head, int hh, int hl, int length) {
      head.box(-3, -hh / 2 - length, hl - 2, 1, length, 1, 16052192).box(2, -hh / 2 - length, hl - 2, 1, length, 1, 16052192);
   }

   private BeastShape.Bone chain(
      String name,
      BeastShape.Bone parent,
      float x,
      float y,
      float z,
      int count,
      int size,
      float shrink,
      int length,
      float rise,
      int color,
      int belly,
      BeastShape.Pattern pattern
   ) {
      BeastShape.Bone last = parent;
      float px = y;
      float pz = z;

      for (int i = 0; i < count; i++) {
         int s = Math.max(2, Math.round((float)size - (float)i * shrink));
         BeastShape.Bone seg = this.bone(name + i, last, x, px, pz);
         seg.box(-s / 2, -s / 2, -length - 1, s, s, length + 2, color, pattern);
         if (belly >= 0) {
            seg.box(-s / 2 + 1, -s / 2 - 1, -length, Math.max(1, s - 2), 1, length, belly);
         }

         last = seg;
         px += rise;
         pz -= (float)length;
      }

      return last;
   }

   private void wings(BeastShape.Bone body, int y, int z, int span, int chord, int color, int tip) {
      for (int side : new int[]{-1, 1}) {
         BeastShape.Bone wing = this.bone(side < 0 ? "wing_l" : "wing_r", body, (float)(side * 4), (float)y, (float)z);
         int half = span / 2;
         wing.box(side < 0 ? -half : 0, 0, -chord / 2, half, 2, chord, color, BeastShape.Pattern.FUR);
         BeastShape.Bone end = this.bone(side < 0 ? "wing_ltip" : "wing_rtip", wing, (float)(side * (4 + half)), (float)y, (float)z);
         end.box(side < 0 ? -half : 0, 0, -chord / 2, half, 1, chord - 3, color, BeastShape.Pattern.FUR);
         end.box(side < 0 ? -half - 4 : half, 0, -chord / 2, 4, 1, chord - 6, tip);
      }
   }

   public static BeastShape of(BeastKind kind) {
      BeastShape s = new BeastShape();
      switch (kind) {
         case FENGLAN:
            s.fenglan();
            break;
         case HEITI_HU:
            s.heitiHu();
            break;
         case DUWU_MANG:
            s.duwuMang();
            break;
         case XIANGYA_ZHU:
            s.xiangyaZhu();
            break;
         case JIALONG:
            s.jialong();
            break;
         case ZILEI_DIAO:
            s.zileiDiao();
            break;
         case JIUWEI_YAOHU:
            s.jiuwei();
            break;
         case JINSHA_XIE:
            s.jinshaXie();
            break;
         case XUANBING_XIONG:
            s.xuanbingXiong();
            break;
         case ZHENLONG:
            s.zhenlong();
            break;
         case FENGHUANG:
            s.fenghuang();
            break;
         case QILIN:
            s.qilin();
            break;
         case XUANWU:
            s.xuanwu();
            break;
         case TAOTIE:
            s.taotie();
            break;
         case QIONGQI:
            s.qiongqi();
            break;
         case TAOWU:
            s.taowu();
            break;
         case HUNDUN:
            s.hundun();
      }

      return s.pack();
   }

   private void fenglan() {
      int fur = 10467012;
      int dark = 5597562;
      int wind = 9433318;
      BeastShape.Quad q = this.quad(8, 8, 16, 8, 3, 8, 7, 6, fur, dark, wind, BeastShape.Pattern.FUR);
      q.head.box(-2, -3, 6, 4, 3, 4, fur).box(-1, -1, 10, 2, 2, 1, 2106408);
      q.head.box(-4, 3, 1, 2, 4, 2, dark).box(2, 3, 1, 2, 4, 2, dark);
      q.body.box(-5, -1, 1, 10, 6, 8, 13098214, BeastShape.Pattern.FUR);
      q.body.box(-1, 4, -6, 2, 2, 10, wind);
      BeastShape.Bone tail = this.bone("tail0", q.body, 0.0F, 15.0F, -8.0F);
      tail.box(-2, -2, -8, 4, 4, 8, fur, BeastShape.Pattern.FUR);
      this.bone("tail1", tail, 0.0F, 15.0F, -16.0F).box(-2, -2, -6, 4, 4, 6, wind, BeastShape.Pattern.FUR);
   }

   private void heitiHu() {
      int black = 2368554;
      int iron = 9080729;
      int eye = 16756768;
      BeastShape.Quad q = this.quad(12, 11, 20, 9, 4, 11, 9, 8, black, iron, eye, BeastShape.Pattern.STRIPES);
      q.head.box(-3, -4, 8, 6, 4, 3, iron).box(-1, -1, 11, 2, 2, 1, 1052690);
      q.head.box(-5, 4, 2, 3, 3, 2, black).box(2, 4, 2, 3, 3, 2, black);
      q.head.box(-1, 2, 8, 2, 3, 1, iron);
      this.fangs(q.head, 9, 9, 3);

      for (int z = -8; z <= 6; z += 7) {
         q.body.box(-5, 5, z, 10, 2, 5, iron, BeastShape.Pattern.SCALES);
      }

      q.body.box(-7, -2, 3, 14, 7, 6, 3816260, BeastShape.Pattern.STRIPES);
      BeastShape.Bone tail = this.bone("tail0", q.body, 0.0F, 18.0F, -10.0F);
      tail.box(-1, -1, -9, 3, 3, 9, black, BeastShape.Pattern.STRIPES);
      this.bone("tail1", tail, 0.0F, 18.0F, -19.0F).box(-1, 0, -8, 3, 3, 8, iron, BeastShape.Pattern.STRIPES);
   }

   private void duwuMang() {
      int green = 4156218;
      int belly = 12175226;
      int venom = 9325504;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 4.0F, 6.0F);
      body.box(-4, -4, -6, 8, 8, 12, green, BeastShape.Pattern.SCALES);
      BeastShape.Bone neck = this.bone("neck", body, 0.0F, 6.0F, 11.0F);
      neck.box(-3, -3, -3, 6, 12, 6, green, BeastShape.Pattern.SCALES).box(-2, -3, 3, 4, 12, 1, belly);
      BeastShape.Bone head = this.bone("head", neck, 0.0F, 17.0F, 11.0F);
      head.box(-5, -2, -3, 10, 6, 11, green, BeastShape.Pattern.SCALES);
      head.box(-4, 1, 8, 2, 2, 1, 15918394).box(2, 1, 8, 2, 2, 1, 15918394);
      head.box(-2, 4, -1, 4, 1, 7, venom);
      this.fangs(head, 4, 9, 3);
      BeastShape.Bone jaw = this.bone("jaw", head, 0.0F, 15.0F, 10.0F);
      jaw.box(-4, -2, 0, 8, 2, 8, belly).box(-1, 0, 8, 2, 0, 5, 12595274);
      this.chain("seg", body, 0.0F, 4.0F, 0.0F, 8, 8, 0.7F, 7, 0.0F, green, belly, BeastShape.Pattern.SCALES);

      for (int i = 0; i < 5; i += 2) {
         this.bones.get(this.bones.size() - 8 + i).box(-2, 2, -6, 4, 2, 4, venom);
      }
   }

   private void xiangyaZhu() {
      int hide = 7031346;
      int dark = 4008478;
      int ivory = 15853774;
      BeastShape.Quad q = this.quad(12, 11, 17, 6, 4, 10, 9, 8, hide, dark, 14696476, BeastShape.Pattern.FUR);
      q.head.box(-3, -4, 8, 6, 5, 3, 11565672).box(-2, -2, 11, 1, 2, 1, dark).box(1, -2, 11, 1, 2, 1, dark);

      for (int side : new int[]{-1, 1}) {
         int x = side < 0 ? -6 : 4;
         q.head.box(x, -5, 6, 2, 2, 7, ivory).box(x, -3, 11, 2, 5, 2, ivory);
         q.head.box(side < 0 ? -7 : 4, 3, 1, 3, 4, 1, dark);
      }

      for (int z = -7; z <= 5; z += 3) {
         q.body.box(-1, 5, z, 2, 3, 2, dark);
      }

      this.bone("tail0", q.body, 0.0F, 14.0F, -8.0F).box(-1, -5, -2, 2, 6, 2, dark);
   }

   private void jialong() {
      int blue = 2911902;
      int belly = 12575712;
      int fin = 6279368;
      int horn = 15262410;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 10.0F, 4.0F);
      body.box(-5, -5, -8, 10, 10, 16, blue, BeastShape.Pattern.SCALES).box(-4, -6, -7, 8, 1, 14, belly);
      body.box(0, 5, -6, 1, 5, 12, fin);
      BeastShape.Bone neck = this.bone("neck", body, 0.0F, 12.0F, 11.0F);
      neck.box(-4, -3, -3, 8, 12, 8, blue, BeastShape.Pattern.SCALES).box(-3, -3, 5, 6, 11, 1, belly);
      BeastShape.Bone head = this.bone("head", neck, 0.0F, 23.0F, 12.0F);
      head.box(-5, -3, -3, 10, 8, 9, blue, BeastShape.Pattern.SCALES).box(-4, -3, 6, 8, 5, 7, blue, BeastShape.Pattern.SCALES);
      head.box(-5, 1, 6, 2, 2, 1, 16765498).box(3, 1, 6, 2, 2, 1, 16765498);
      head.box(-7, -1, 11, 1, 1, 9, fin).box(6, -1, 11, 1, 1, 9, fin);
      head.box(0, 5, -6, 1, 5, 9, fin);
      this.horns(head, 8, 9, horn, 7);
      this.bone("jaw", head, 0.0F, 20.0F, 14.0F).box(-4, -3, -2, 8, 2, 10, belly).box(-3, -1, 6, 1, 2, 1, horn).box(2, -1, 6, 1, 2, 1, horn);
      this.chain("seg", body, 0.0F, 10.0F, -8.0F, 7, 9, 0.9F, 8, -0.9F, blue, belly, BeastShape.Pattern.SCALES).box(-6, -1, -14, 12, 2, 7, fin);
      this.legs(body, 6, 5, 7, blue, horn);
   }

   private void legs(BeastShape.Bone body, int x, int legH, int spread, int color, int claw) {
      String[] names = new String[]{"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
      int[][] at = new int[][]{{-x, spread}, {x, spread}, {-x, -spread}, {x, -spread}};

      for (int i = 0; i < 4; i++) {
         BeastShape.Bone leg = this.bone(names[i], body, (float)at[i][0], (float)(legH + 2), (float)at[i][1]);
         leg.box(-2, -legH - 2, -2, 4, legH + 4, 4, color, BeastShape.Pattern.SCALES);

         for (int t = -2; t <= 1; t += 3) {
            leg.box(t, -legH - 2, 2, 1, 1, 3, claw);
         }
      }
   }

   private void zileiDiao() {
      int violet = 7028648;
      int light = 13215487;
      int bolt = 16773754;
      int beak = 15251500;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 14.0F, 0.0F);
      body.box(-5, -5, -8, 10, 10, 14, violet, BeastShape.Pattern.FUR).box(-4, -6, -4, 8, 2, 9, light);
      BeastShape.Bone head = this.bone("head", body, 0.0F, 19.0F, 6.0F);
      head.box(-4, -2, -1, 8, 8, 8, light, BeastShape.Pattern.FUR);
      head.box(-3, 2, 7, 2, 2, 1, bolt).box(1, 2, 7, 2, 2, 1, bolt);
      head.box(-2, -1, 7, 4, 3, 5, beak).box(-1, -3, 10, 2, 2, 2, beak);
      head.box(-1, 6, -4, 2, 3, 7, bolt).box(-1, 8, -8, 2, 2, 5, bolt);
      this.wings(body, 17, 1, 44, 14, violet, bolt);
      BeastShape.Bone tail = this.bone("tail0", body, 0.0F, 14.0F, -8.0F);
      tail.box(-5, -1, -11, 10, 2, 11, violet, BeastShape.Pattern.FUR).box(-2, -1, -16, 4, 1, 6, bolt);

      for (int side : new int[]{-1, 1}) {
         BeastShape.Bone leg = this.bone(side < 0 ? "leg_a1" : "leg_b1", body, (float)(side * 3), 10.0F, 0.0F);
         leg.box(-1, -10, -1, 2, 10, 2, beak).box(-2, -10, 1, 1, 1, 4, beak).box(1, -10, 1, 1, 1, 4, beak).box(0, -10, -4, 1, 1, 3, beak);
      }
   }

   private void jiuwei() {
      int red = 14242859;
      int white = 16183012;
      int ember = 7329535;
      BeastShape.Quad q = this.quad(8, 8, 15, 9, 3, 9, 8, 6, red, white, ember, BeastShape.Pattern.FUR);
      q.head.box(-2, -4, 6, 4, 3, 5, white).box(-1, -2, 11, 2, 2, 1, 2365976);
      q.head.box(-5, 4, 1, 3, 6, 2, red).box(2, 4, 1, 3, 6, 2, red).box(-4, 5, 3, 1, 3, 1, white).box(3, 5, 3, 1, 3, 1, white);
      q.head.box(-1, 2, 6, 2, 2, 1, ember);
      q.body.box(-4, -5, 3, 8, 6, 5, white, BeastShape.Pattern.FUR);

      for (int i = 0; i < 9; i++) {
         float yaw = (float)(i - 4) * 0.3F;
         float pitch = 0.35F + (float)(i % 2) * 0.35F;
         BeastShape.Bone tail = this.bone("tail" + i, q.body, 0.0F, 15.0F, -7.0F);
         tail.box(-2, -2, -13, 4, 4, 13, red, BeastShape.Pattern.FUR).box(-2, -2, -19, 4, 4, 6, white, BeastShape.Pattern.FUR);
         tail.turn(pitch, yaw, 0.0F);
      }
   }

   private void jinshaXie() {
      int gold = 14264622;
      int dark = 9069591;
      int sand = 15782522;
      int eye = 13114910;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 7.0F, 0.0F);
      body.box(-7, -3, -9, 14, 6, 18, gold, BeastShape.Pattern.SCALES);

      for (int z = -7; z <= 5; z += 6) {
         body.box(-6, 3, z, 12, 1, 4, dark);
      }

      BeastShape.Bone head = this.bone("head", body, 0.0F, 7.0F, 9.0F);
      head.box(-5, -3, 0, 10, 5, 5, sand, BeastShape.Pattern.SCALES);
      head.box(-3, 2, 3, 2, 1, 2, eye).box(1, 2, 3, 2, 1, 2, eye).box(-3, -4, 5, 1, 2, 2, dark).box(2, -4, 5, 1, 2, 2, dark);

      for (int side : new int[]{-1, 1}) {
         BeastShape.Bone arm = this.bone(side < 0 ? "claw_l" : "claw_r", body, (float)(side * 7), 7.0F, 8.0F);
         arm.box(side < 0 ? -7 : 0, -1, -1, 7, 3, 3, gold).box(side < 0 ? -10 : 5, -1, 1, 5, 3, 8, gold);
         arm.box(side < 0 ? -12 : 5, -2, 9, 7, 5, 6, sand, BeastShape.Pattern.SCALES);
         arm.box(side < 0 ? -12 : 10, -1, 15, 2, 3, 6, dark).box(side < 0 ? -7 : 5, -1, 15, 2, 3, 6, dark);

         for (int i = 0; i < 4; i++) {
            int z = 5 - i * 4;
            BeastShape.Bone leg = this.bone(
               (i + (side > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + i + side : "leg_b" + i + side, body, (float)(side * 7), 7.0F, (float)z
            );
            leg.box(side < 0 ? -7 : 0, -1, -1, 7, 2, 2, dark).box(side < 0 ? -8 : 6, -7, -1, 2, 8, 2, gold);
         }
      }

      BeastShape.Bone t0 = this.bone("sting0", body, 0.0F, 9.0F, -9.0F);
      t0.box(-3, -2, -8, 6, 6, 9, gold, BeastShape.Pattern.SCALES);
      BeastShape.Bone t1 = this.bone("sting1", t0, 0.0F, 13.0F, -16.0F);
      t1.box(-3, -2, -3, 5, 10, 5, gold, BeastShape.Pattern.SCALES);
      BeastShape.Bone t2 = this.bone("sting2", t1, 0.0F, 22.0F, -14.0F);
      t2.box(-2, -2, -2, 5, 5, 9, gold, BeastShape.Pattern.SCALES);
      BeastShape.Bone t3 = this.bone("sting3", t2, 0.0F, 23.0F, -5.0F);
      t3.box(-2, -2, -1, 5, 5, 6, dark).box(-1, -6, 3, 2, 5, 2, eye);
   }

   private void xuanbingXiong() {
      int fur = 14477810;
      int dark = 8296622;
      int ice = 8378101;
      BeastShape.Quad q = this.quad(16, 14, 20, 9, 6, 10, 9, 7, fur, dark, 3046358, BeastShape.Pattern.FUR);
      q.head.box(-3, -4, 7, 6, 5, 4, dark).box(-2, -1, 11, 4, 2, 1, 1844784);
      q.head.box(-6, 3, 1, 3, 3, 2, fur).box(3, 3, 1, 3, 3, 2, fur);
      this.fangs(q.head, 9, 8, 2);
      q.body.box(-9, -3, 2, 18, 11, 9, fur, BeastShape.Pattern.FUR);
      int[][] crystals = new int[][]{{-5, -7, 5}, {3, -5, 8}, {-2, 0, 10}, {4, 4, 6}, {-7, 5, 7}, {1, -9, 4}};

      for (int[] c : crystals) {
         q.body.box(c[0], 7, c[1], 3, c[2], 3, ice).box(c[0] + 1, 7 + c[2], c[1] + 1, 1, 3, 1, 15268863);
      }

      this.bone("tail0", q.body, 0.0F, 20.0F, -10.0F).box(-2, -2, -3, 4, 4, 3, fur, BeastShape.Pattern.FUR);
   }

   private void zhenlong() {
      int gold = 15250466;
      int belly = 16180128;
      int mane = 14235678;
      int horn = 15986394;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 14.0F, 4.0F);
      body.box(-6, -6, -9, 12, 12, 18, gold, BeastShape.Pattern.SCALES).box(-5, -7, -8, 10, 1, 16, belly);

      for (int z = -8; z <= 6; z += 4) {
         body.box(-1, 6, z, 2, 4, 2, mane);
      }

      BeastShape.Bone neck = this.bone("neck", body, 0.0F, 17.0F, 12.0F);
      neck.box(-5, -4, -4, 10, 14, 10, gold, BeastShape.Pattern.SCALES).box(-4, -4, 6, 8, 13, 1, belly).box(-1, 0, -7, 2, 10, 3, mane);
      BeastShape.Bone head = this.bone("head", neck, 0.0F, 31.0F, 14.0F);
      head.box(-6, -4, -4, 12, 10, 10, gold, BeastShape.Pattern.SCALES).box(-5, -4, 6, 10, 6, 9, gold, BeastShape.Pattern.SCALES);
      head.box(-5, 2, 6, 3, 2, 1, 16726815).box(2, 2, 6, 3, 2, 1, 16726815);
      head.box(-8, -2, -5, 2, 9, 7, mane).box(6, -2, -5, 2, 9, 7, mane).box(-5, 6, -6, 10, 3, 6, mane);
      head.box(-9, 0, 12, 1, 1, 14, belly).box(8, 0, 12, 1, 1, 14, belly);
      this.horns(head, 10, 12, horn, 10);
      BeastShape.Bone jaw = this.bone("jaw", head, 0.0F, 27.0F, 17.0F);
      jaw.box(-4, -3, -2, 8, 3, 11, belly).box(-3, -8, -1, 6, 5, 3, mane);
      jaw.box(-4, 0, 7, 1, 2, 1, horn).box(3, 0, 7, 1, 2, 1, horn);
      BeastShape.Bone end = this.chain("seg", body, 0.0F, 14.0F, -9.0F, 10, 11, 0.85F, 9, 0.0F, gold, belly, BeastShape.Pattern.SCALES);
      end.box(-1, -6, -18, 2, 12, 10, mane);
      int first = this.bones.indexOf(end) - 9;

      for (int i = 0; i < 8; i += 2) {
         this.bones.get(first + i).box(-1, 4 - i / 3, -7, 2, 4, 4, mane);
      }

      this.legs(body, 8, 7, 7, gold, horn);
      BeastShape.Bone rear = this.bones.get(first + 5);

      for (int side : new int[]{-1, 1}) {
         BeastShape.Bone leg = this.bone(side < 0 ? "leg_a3" : "leg_b3", rear, (float)(side * 5), 11.0F, rear.z - 4.0F);
         leg.box(-2, -6, -2, 4, 8, 4, gold, BeastShape.Pattern.SCALES).box(-2, -7, 2, 1, 1, 3, horn).box(1, -7, 2, 1, 1, 3, horn);
      }
   }

   private void fenghuang() {
      int red = 14236188;
      int orange = 16091679;
      int gold = 16766023;
      int teal = 2602405;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 18.0F, 0.0F);
      body.box(-4, -5, -7, 8, 10, 13, red, BeastShape.Pattern.FUR).box(-3, -6, -2, 6, 3, 8, gold);
      BeastShape.Bone neck = this.bone("neck", body, 0.0F, 22.0F, 6.0F);
      neck.box(-2, -2, -2, 4, 11, 4, orange, BeastShape.Pattern.FUR);
      BeastShape.Bone head = this.bone("head", neck, 0.0F, 32.0F, 7.0F);
      head.box(-3, -2, -3, 6, 6, 7, red, BeastShape.Pattern.FUR);
      head.box(-3, 1, 4, 1, 2, 1, teal).box(2, 1, 4, 1, 2, 1, teal);
      head.box(-1, -1, 4, 2, 3, 5, gold);

      for (int i = -1; i <= 1; i++) {
         head.box(i * 2, 4, -4 - Math.abs(i), 1, 6 - Math.abs(i), 2, gold);
      }

      this.wings(body, 21, 1, 48, 15, orange, gold);
      int[] colors = new int[]{red, orange, gold, teal, orange};

      for (int i = 0; i < 5; i++) {
         BeastShape.Bone tail = this.bone("tail" + i, body, 0.0F, 17.0F, -7.0F);
         tail.box(-1, 0, -18, 3, 1, 18, colors[i], BeastShape.Pattern.FUR).box(-2, 0, -30, 5, 1, 12, colors[(i + 1) % 5], BeastShape.Pattern.FUR);
         tail.box(-3, 0, -36, 7, 1, 6, colors[(i + 3) % 5]);
         tail.turn(-0.15F - (float)(i % 2) * 0.2F, (float)(i - 2) * 0.28F, 0.0F);
      }

      for (int side : new int[]{-1, 1}) {
         BeastShape.Bone leg = this.bone(side < 0 ? "leg_a1" : "leg_b1", body, (float)(side * 2), 13.0F, 0.0F);
         leg.box(-1, -13, -1, 2, 13, 2, gold).box(-2, -13, 1, 1, 1, 4, gold).box(1, -13, 1, 1, 1, 4, gold);
      }
   }

   private void qilin() {
      int jade = 4171898;
      int belly = 15391136;
      int flame = 15886875;
      int horn = 16181168;
      int hoof = 5913122;
      BeastShape.Quad q = this.quad(10, 10, 18, 14, 3, 8, 8, 7, jade, hoof, 16769370, BeastShape.Pattern.SCALES);
      q.body.box(-4, -6, -8, 8, 1, 16, belly);
      q.body.box(-3, 4, 5, 6, 9, 5, jade, BeastShape.Pattern.SCALES).box(-1, 5, 2, 2, 11, 3, flame).box(-1, 5, -8, 2, 3, 10, flame);
      q.head.box(-3, -4, 7, 6, 5, 5, jade, BeastShape.Pattern.SCALES).box(-3, -4, 12, 6, 2, 1, belly);
      q.head.box(-6, -2, -2, 2, 8, 5, flame).box(4, -2, -2, 2, 8, 5, flame);
      q.head.box(-6, 0, 9, 1, 1, 8, horn).box(5, 0, 9, 1, 1, 8, horn);

      for (int side : new int[]{-1, 1}) {
         int x = side < 0 ? -4 : 2;
         q.head.box(x, 4, 1, 2, 9, 2, horn).box(x + side * 3, 9, 1, 3, 2, 2, horn).box(x + side * 4, 11, 1, 2, 4, 2, horn);
         q.head.box(x, 10, -3, 2, 2, 4, horn);
      }

      for (BeastShape.Bone bone : this.bones) {
         if (bone.name.startsWith("leg")) {
            bone.box(-2, -12, -2, 4, 3, 4, flame, BeastShape.Pattern.FUR).box(-2, -15, -2, 4, 3, 4, hoof);
         }
      }

      BeastShape.Bone tail = this.bone("tail0", q.body, 0.0F, 21.0F, -9.0F);
      tail.box(-1, -1, -9, 2, 2, 9, jade, BeastShape.Pattern.SCALES);
      this.bone("tail1", tail, 0.0F, 21.0F, -18.0F).box(-3, -4, -8, 6, 8, 8, flame, BeastShape.Pattern.FUR);
   }

   private void xuanwu() {
      int shell = 1976876;
      int ridge = 3108450;
      int skin = 3756106;
      int belly = 9412218;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 10.0F, 0.0F);
      body.box(-12, -4, -13, 24, 5, 26, belly, BeastShape.Pattern.SCALES);
      body.box(-14, 1, -15, 28, 5, 30, shell, BeastShape.Pattern.SCALES).box(-11, 6, -12, 22, 5, 24, shell, BeastShape.Pattern.SCALES);
      body.box(-7, 11, -8, 14, 4, 16, shell, BeastShape.Pattern.SCALES);

      for (int x = -8; x <= 5; x += 6) {
         for (int z = -9; z <= 6; z += 7) {
            body.box(x, 11, z, 3, Math.abs(x + 1) < 5 ? 6 : 3, 3, ridge);
         }
      }

      BeastShape.Bone head = this.bone("head", body, 0.0F, 11.0F, 15.0F);
      head.box(-3, -3, -2, 6, 6, 7, skin, BeastShape.Pattern.SCALES).box(-4, -3, 5, 8, 8, 9, skin, BeastShape.Pattern.SCALES);
      head.box(-4, 2, 14, 2, 2, 1, 16733474).box(2, 2, 14, 2, 2, 1, 16733474).box(-2, -3, 14, 4, 2, 2, ridge);
      this.bone("jaw", head, 0.0F, 8.0F, 20.0F).box(-3, -2, 0, 6, 2, 8, belly);
      this.legs(body, 13, 6, 10, skin, 14998720);
      BeastShape.Bone s0 = this.bone("seg0", body, 0.0F, 17.0F, -14.0F);
      s0.box(-2, -3, -2, 4, 4, 14, 5216858, BeastShape.Pattern.SCALES);
      BeastShape.Bone s1 = this.bone("neck", s0, 0.0F, 17.0F, -2.0F);
      s1.box(-2, -1, -2, 4, 13, 4, 5216858, BeastShape.Pattern.SCALES);
      BeastShape.Bone snake = this.bone("tail0", s1, 0.0F, 29.0F, -1.0F);
      snake.box(-3, -2, -3, 6, 5, 10, 5216858, BeastShape.Pattern.SCALES)
         .box(-3, 1, 7, 2, 1, 1, 16769072)
         .box(1, 1, 7, 2, 1, 1, 16769072)
         .box(-1, -2, 7, 2, 0, 4, 12595274);
   }

   private void taotie() {
      int bronze = 8018734;
      int green = 5012070;
      int gold = 14199098;
      int mouth = 5902100;
      BeastShape.Quad q = this.quad(16, 12, 16, 8, 6, 22, 14, 10, bronze, green, 16722450, BeastShape.Pattern.SCALES);
      q.head.box(-11, -9, 0, 22, 2, 9, mouth);

      for (int x = -10; x <= 8; x += 3) {
         q.head.box(x, -10, 9, 2, 4, 2, 15853774);
      }

      q.head.box(-9, 2, 10, 5, 4, 1, gold).box(4, 2, 10, 5, 4, 1, gold).box(-8, 3, 11, 3, 2, 1, 16722450).box(5, 3, 11, 3, 2, 1, 16722450);
      q.head.box(-2, -5, 10, 4, 10, 2, green);
      this.horns(q.head, 20, 14, gold, 9);
      Iterator var8 = q.jaw.boxes.iterator();
      if (var8.hasNext()) {
         BeastShape.Box box = (BeastShape.Box)var8.next();
         q.jaw.boxes.set(0, new BeastShape.Box(-10, -8, 0, 20, 4, 11, green, BeastShape.Pattern.SCALES));
      }

      for (int x = -9; x <= 7; x += 4) {
         q.jaw.box(x, -4, 9, 2, 3, 2, 15853774);
      }

      q.body.box(-10, 0, -2, 20, 9, 9, bronze, BeastShape.Pattern.SCALES);
      this.bone("tail0", q.body, 0.0F, 16.0F, -8.0F).box(-2, -2, -10, 4, 4, 10, green, BeastShape.Pattern.SCALES);
   }

   private void qiongqi() {
      int hide = 9314084;
      int dark = 2757654;
      int bone = 14273972;
      BeastShape.Quad q = this.quad(10, 10, 19, 9, 4, 10, 9, 8, hide, dark, 16769338, BeastShape.Pattern.STRIPES);
      q.head.box(-3, -4, 8, 6, 4, 3, dark);
      q.head.box(-5, 4, 2, 2, 4, 2, dark).box(3, 4, 2, 2, 4, 2, dark);
      this.horns(q.head, 8, 9, bone, 6);
      this.fangs(q.head, 9, 9, 4);
      this.wings(q.body, 18, 2, 40, 13, dark, hide);

      for (int z = -7; z <= 5; z += 4) {
         q.body.box(-1, 5, z, 2, 3, 2, bone);
      }

      BeastShape.Bone tail = this.bone("tail0", q.body, 0.0F, 17.0F, -9.0F);
      tail.box(-1, -1, -11, 3, 3, 11, hide, BeastShape.Pattern.STRIPES);
      this.bone("tail1", tail, 0.0F, 17.0F, -20.0F).box(-2, -2, -6, 5, 5, 6, dark).box(0, 0, -10, 1, 1, 4, bone);
   }

   private void taowu() {
      int hair = 5984584;
      int dark = 3024932;
      int face = 11897454;
      int ivory = 15590344;
      BeastShape.Quad q = this.quad(14, 12, 19, 10, 5, 11, 11, 8, hair, dark, 16719390, BeastShape.Pattern.FUR);
      q.head.box(-4, -5, 8, 8, 8, 1, face).box(-3, 0, 9, 2, 2, 1, 16719390).box(1, 0, 9, 2, 2, 1, 16719390);
      q.head
         .box(-7, -9, -2, 3, 16, 8, dark, BeastShape.Pattern.FUR)
         .box(4, -9, -2, 3, 16, 8, dark, BeastShape.Pattern.FUR)
         .box(-5, 5, -2, 10, 4, 8, dark, BeastShape.Pattern.FUR);
      q.head.box(-5, -6, 8, 2, 2, 6, ivory).box(3, -6, 8, 2, 2, 6, ivory).box(-5, -4, 12, 2, 5, 2, ivory).box(3, -4, 12, 2, 5, 2, ivory);
      q.body.box(-8, -8, -6, 16, 6, 14, dark, BeastShape.Pattern.FUR).box(-8, 2, 1, 16, 7, 10, hair, BeastShape.Pattern.FUR);
      BeastShape.Bone tail = this.bone("tail0", q.body, 0.0F, 19.0F, -9.0F);
      tail.box(-3, -3, -13, 6, 6, 13, hair, BeastShape.Pattern.FUR);
      BeastShape.Bone mid = this.bone("tail1", tail, 0.0F, 19.0F, -22.0F);
      mid.box(-2, -2, -12, 4, 4, 12, dark, BeastShape.Pattern.FUR);
      this.bone("tail2", mid, 0.0F, 19.0F, -34.0F).box(-4, -4, -7, 8, 8, 7, dark, BeastShape.Pattern.FUR);
   }

   private void hundun() {
      int skin = 13206063;
      int dim = 9391646;
      int red = 15029290;
      int wing = 4860518;
      BeastShape.Bone body = this.bone("body", null, 0.0F, 17.0F, 0.0F);
      body.box(-11, -9, -11, 22, 18, 22, skin, BeastShape.Pattern.FUR);
      body.box(-13, -6, -8, 26, 12, 16, skin, BeastShape.Pattern.FUR).box(-8, -6, -13, 16, 12, 26, skin, BeastShape.Pattern.FUR);
      body.box(-8, 9, -8, 16, 3, 16, red, BeastShape.Pattern.FUR).box(-8, -11, -8, 16, 2, 16, dim);

      for (int side : new int[]{-1, 1}) {
         for (int i = 0; i < 3; i++) {
            BeastShape.Bone leg = this.bone(
               (i + (side > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + i + side : "leg_b" + i + side, body, (float)(side * 9), 9.0F, (float)(8 - i * 8)
            );
            leg.box(-3, -9, -3, 6, 10, 6, dim, BeastShape.Pattern.FUR);
         }

         for (int i = 0; i < 2; i++) {
            BeastShape.Bone w = this.bone((side < 0 ? "wing_l" : "wing_r") + i, body, (float)(side * 12), (float)(23 - i * 5), (float)(4 - i * 9));
            w.box(side < 0 ? -16 + i * 4 : 0, 0, -4, 16 - i * 4, 1, 8, wing, BeastShape.Pattern.FUR);
         }
      }
   }

   public static final class Bone {
      public final String name;
      public final BeastShape.Bone parent;
      public final float x;
      public final float y;
      public final float z;
      public float rx;
      public float ry;
      public float rz;
      public final List<BeastShape.Box> boxes = new ArrayList<>();

      private Bone(String name, BeastShape.Bone parent, float x, float y, float z) {
         this.name = name;
         this.parent = parent;
         this.x = x;
         this.y = y;
         this.z = z;
      }

      BeastShape.Bone box(int bx, int by, int bz, int w, int h, int d, int color) {
         return this.box(bx, by, bz, w, h, d, color, BeastShape.Pattern.PLAIN);
      }

      BeastShape.Bone box(int bx, int by, int bz, int w, int h, int d, int color, BeastShape.Pattern pattern) {
         this.boxes.add(new BeastShape.Box(bx, by, bz, w, h, d, color, pattern));
         return this;
      }

      BeastShape.Bone turn(float pitch, float yaw, float roll) {
         this.rx = pitch;
         this.ry = yaw;
         this.rz = roll;
         return this;
      }
   }

   public static final class Box {
      public final int x;
      public final int y;
      public final int z;
      public final int w;
      public final int h;
      public final int d;
      public final int color;
      public final BeastShape.Pattern pattern;
      public int u;
      public int v;

      Box(int x, int y, int z, int w, int h, int d, int color, BeastShape.Pattern pattern) {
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

   public static enum Pattern {
      PLAIN,
      FUR,
      STRIPES,
      SCALES;
   }

   private static record Quad(BeastShape.Bone body, BeastShape.Bone head, BeastShape.Bone jaw) {
   }
}
