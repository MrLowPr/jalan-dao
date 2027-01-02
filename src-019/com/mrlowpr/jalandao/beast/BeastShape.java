package com.mrlowpr.jalandao.beast;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class BeastShape {
   public static final int TEXTURE_WIDTH = 256;
   public final List<BeastShape.Bone> bones = new ArrayList<>();
   public int textureHeight;

   BeastShape.Bone bone(String var1, BeastShape.Bone var2, float var3, float var4, float var5) {
      BeastShape.Bone var6 = new BeastShape.Bone(var1, var2, var3, var4, var5);
      this.bones.add(var6);
      return var6;
   }

   private BeastShape pack() {
      int var1 = 0;
      int var2 = 0;
      int var3 = 0;

      for (BeastShape.Bone var5 : this.bones) {
         for (BeastShape.Box var7 : var5.boxes) {
            int var8 = 2 * (var7.w + var7.d);
            int var9 = var7.d + var7.h;
            if (var1 + var8 > 256) {
               var1 = 0;
               var2 += var3;
               var3 = 0;
            }

            var7.u = var1;
            var7.v = var2;
            var1 += var8;
            var3 = Math.max(var3, var9);
         }
      }

      this.textureHeight = 64;

      while (this.textureHeight < var2 + var3) {
         this.textureHeight *= 2;
      }

      return this;
   }

   private BeastShape.Quad quad(
      int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, BeastShape.Pattern var12
   ) {
      BeastShape.Bone var13 = this.bone("body", null, 0.0F, (float)var4 + (float)var2 / 2.0F, 0.0F);
      var13.box(-var1 / 2, -var2 / 2, -var3 / 2, var1, var2, var3, var9, var12);
      BeastShape.Bone var14 = this.bone("head", var13, 0.0F, (float)var4 + (float)var2 * 0.75F, (float)var3 / 2.0F);
      var14.box(-var6 / 2, -var7 / 2, 0, var6, var7, var8, var9, var12);
      var14.box(-var6 / 2 + 1, 0, var8, 2, 2, 1, var11).box(var6 / 2 - 3, 0, var8, 2, 2, 1, var11);
      BeastShape.Bone var15 = this.bone("jaw", var14, 0.0F, (float)var4 + (float)var2 * 0.75F - (float)var7 / 2.0F, (float)var3 / 2.0F + 1.0F);
      var15.box(-var6 / 3, -2, 0, var6 / 3 * 2, 2, var8, var10);
      int var16 = var1 / 2 - var5 / 2;
      int var17 = var3 / 2 - var5 / 2 - 1;
      String[] var18 = new String[]{"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
      int[][] var19 = new int[][]{{-var16, var17}, {var16, var17}, {-var16, -var17}, {var16, -var17}};

      for (int var20 = 0; var20 < 4; var20++) {
         BeastShape.Bone var21 = this.bone(var18[var20], var13, (float)var19[var20][0], (float)(var4 + 1), (float)var19[var20][1]);
         var21.box(-var5 / 2, -var4 - 1, -var5 / 2, var5, var4 + 1, var5, var9, var12);
         var21.box(-var5 / 2, -var4 - 1, var5 / 2, var5, 2, 1, var10);
      }

      return new BeastShape.Quad(var13, var14, var15);
   }

   private void horns(BeastShape.Bone var1, int var2, int var3, int var4, int var5) {
      for (int var9 : new int[]{-1, 1}) {
         int var10 = var9 < 0 ? -var2 / 2 : var2 / 2 - 2;
         var1.box(var10, var3 / 2, 2, 2, var5, 2, var4);
         var1.box(var10 + var9 * 2, var3 / 2 + var5 - 2, 0, 2, 2, 3, var4);
      }
   }

   private void fangs(BeastShape.Bone var1, int var2, int var3, int var4) {
      var1.box(-3, -var2 / 2 - var4, var3 - 2, 1, var4, 1, 16052192).box(2, -var2 / 2 - var4, var3 - 2, 1, var4, 1, 16052192);
   }

   private BeastShape.Bone chain(
      String var1,
      BeastShape.Bone var2,
      float var3,
      float var4,
      float var5,
      int var6,
      int var7,
      float var8,
      int var9,
      float var10,
      int var11,
      int var12,
      BeastShape.Pattern var13
   ) {
      BeastShape.Bone var14 = var2;
      float var15 = var4;
      float var16 = var5;

      for (int var17 = 0; var17 < var6; var17++) {
         int var18 = Math.max(2, Math.round((float)var7 - (float)var17 * var8));
         BeastShape.Bone var19 = this.bone(var1 + var17, var14, var3, var15, var16);
         var19.box(-var18 / 2, -var18 / 2, -var9 - 1, var18, var18, var9 + 2, var11, var13);
         if (var12 >= 0) {
            var19.box(-var18 / 2 + 1, -var18 / 2 - 1, -var9, Math.max(1, var18 - 2), 1, var9, var12);
         }

         var14 = var19;
         var15 += var10;
         var16 -= (float)var9;
      }

      return var14;
   }

   private void ruff(BeastShape.Quad var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var10 : new int[]{-1, 1}) {
         BeastShape.Bone var11 = this.bone("ruff_" + var10, var1.body, (float)(var10 * var2), (float)var3, (float)var4)
            .turn(0.18F, (float)var10 * 0.31F, (float)var10 * 0.32F);
         var11.box(-2, -5, -8, 5, 10, 12, var5, BeastShape.Pattern.FUR);
         var11.box(-2, 2, -11, 5, 4, 8, var5, BeastShape.Pattern.FUR);
         var11.box(-1, 3, -13, 3, 4, 5, var6, BeastShape.Pattern.FUR);
      }
   }

   private void featherWings(BeastShape.Bone var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      for (int var11 : new int[]{-1, 1}) {
         String var12 = var11 < 0 ? "wing_l" : "wing_r";
         BeastShape.Bone var13 = this.bone(var12, var1, (float)(var11 * 5), (float)var2, (float)var3).turn(0.1F, 0.0F, (float)(-var11) * 0.19F);
         var13.box(var11 < 0 ? -12 : 0, -2, -6, 12, 5, 13, var4, BeastShape.Pattern.FUR);
         BeastShape.Bone var14 = this.bone(var12 + "tip", var13, (float)(var11 * 16), (float)(var2 + 1), (float)var3)
            .turn(0.0F, (float)(-var11) * 0.16F, (float)(-var11) * 0.13F);
         var14.box(var11 < 0 ? -11 : 0, -1, -5, 11, 4, 10, var5, BeastShape.Pattern.FUR);

         for (int var15 = 0; var15 < 6; var15++) {
            int var16 = 11 + Math.min(var15, 4) * 2 - (var15 == 5 ? 3 : 0);
            BeastShape.Bone var17 = this.bone("primary_" + var12 + var15, var14, (float)(var11 * (15 + var15 * 3)), (float)var2, (float)(var3 + 1))
               .turn(0.09F, (float)(-var11) * (0.14F + (float)var15 * 0.1F), (float)(-var11) * 0.09F);
            var17.box(-2, -1, -var16, 4, 2, var16 + 1, var4, BeastShape.Pattern.FUR);
            var17.box(-1, 1, -var16 + 2, 3, 1, var16 - 3, var5, BeastShape.Pattern.FUR);
            var17.box(-1, -1, -var16 - (var7 ? 5 : 3), 3, 2, var7 ? 7 : 5, var6);
         }
      }
   }

   public static boolean hasBlockbenchModel(BeastKind var0) {
      return switch (var0) {
         case ZHENLONG, QINGLONG, BAIHU, ZHUQUE, XUANWU, FENGHUANG -> true;
         default -> false;
      };
   }

   public static BeastShape of(BeastKind var0) {
      BeastShape var1 = new BeastShape();
      if (hasBlockbenchModel(var0)) {
         DivineBeastModels.add(var0, var1);
         return var1;
      } else {
         switch (var0) {
            case FENGLAN:
               var1.fenglan();
               break;
            case HEITI_HU:
               var1.heitiHu();
               break;
            case DUWU_MANG:
               var1.duwuMang();
               break;
            case XIANGYA_ZHU:
               var1.xiangyaZhu();
               break;
            case JIALONG:
               var1.jialong();
               break;
            case ZILEI_DIAO:
               var1.zileiDiao();
               break;
            case JIUWEI_YAOHU:
               var1.jiuwei();
               break;
            case JINSHA_XIE:
               var1.jinshaXie();
               break;
            case XUANBING_XIONG:
               var1.xuanbingXiong();
               break;
            case QILIN:
               var1.qilin();
               break;
            case TAOTIE:
               var1.taotie();
               break;
            case QIONGQI:
               var1.qiongqi();
               break;
            case TAOWU:
               var1.taowu();
               break;
            case HUNDUN:
               var1.hundun();
         }

         return var1.pack();
      }
   }

   private void fenglan() {
      int var1 = 10467012;
      int var2 = 5597562;
      int var3 = 9433318;
      BeastShape.Quad var4 = this.quad(10, 9, 18, 8, 3, 9, 7, 7, var1, var2, var3, BeastShape.Pattern.FUR);
      this.ruff(var4, 5, 17, 7, 13558247, 5796224);

      for (byte var5 = -6; var5 <= 3; var5 += 3) {
         var4.body.box(-1, 5, var5, 2, 3, 3, var3, BeastShape.Pattern.SCALES);
      }

      var4.head.box(-2, -3, 6, 4, 3, 4, var1).box(-1, -1, 10, 2, 2, 1, 2106408);
      var4.head.box(-4, 3, 1, 2, 4, 2, var2).box(2, 3, 1, 2, 4, 2, var2);
      var4.body.box(-5, -1, 1, 10, 6, 8, 13098214, BeastShape.Pattern.FUR);
      var4.body.box(-1, 4, -6, 2, 2, 10, var3);
      BeastShape.Bone var6 = this.bone("tail0", var4.body, 0.0F, 15.0F, -8.0F);
      var6.box(-2, -2, -8, 4, 4, 8, var1, BeastShape.Pattern.FUR);
      this.bone("tail1", var6, 0.0F, 15.0F, -16.0F).box(-2, -2, -6, 4, 4, 6, var3, BeastShape.Pattern.FUR);
   }

   private void heitiHu() {
      int var1 = 2368554;
      int var2 = 9080729;
      int var3 = 16756768;
      BeastShape.Quad var4 = this.quad(15, 12, 23, 9, 5, 13, 10, 8, var1, var2, var3, BeastShape.Pattern.STRIPES);
      this.ruff(var4, 7, 19, 8, 3752013, 10923186);

      for (int var8 : new int[]{-1, 1}) {
         BeastShape.Bone var9 = this.bone("armor_" + var8, var4.body, (float)(var8 * 7), 17.0F, 3.0F).turn(0.0F, 0.0F, (float)var8 * 0.23F);
         var9.box(-2, -4, -8, 4, 11, 13, 4541271, BeastShape.Pattern.SCALES);
         var9.box(-3, 3, -6, 6, 3, 8, var2, BeastShape.Pattern.SCALES);
      }

      var4.head.box(-3, -4, 8, 6, 4, 3, var2).box(-1, -1, 11, 2, 2, 1, 1052690);
      var4.head.box(-5, 4, 2, 3, 3, 2, var1).box(2, 4, 2, 3, 3, 2, var1);
      var4.head.box(-1, 2, 8, 2, 3, 1, var2);
      this.fangs(var4.head, 9, 9, 3);

      for (byte var10 = -8; var10 <= 6; var10 += 7) {
         var4.body.box(-5, 5, var10, 10, 2, 5, var2, BeastShape.Pattern.SCALES);
      }

      var4.body.box(-7, -2, 3, 14, 7, 6, 3816260, BeastShape.Pattern.STRIPES);
      BeastShape.Bone var11 = this.bone("tail0", var4.body, 0.0F, 18.0F, -10.0F);
      var11.box(-1, -1, -9, 3, 3, 9, var1, BeastShape.Pattern.STRIPES);
      this.bone("tail1", var11, 0.0F, 18.0F, -19.0F).box(-1, 0, -8, 3, 3, 8, var2, BeastShape.Pattern.STRIPES);
   }

   private void duwuMang() {
      int var1 = 4156218;
      int var2 = 12175226;
      int var3 = 9325504;
      BeastShape.Bone var4 = this.bone("body", null, 0.0F, 4.0F, 6.0F);
      var4.box(-4, -4, -6, 8, 8, 12, var1, BeastShape.Pattern.SCALES);
      BeastShape.Bone var5 = this.bone("neck", var4, 0.0F, 6.0F, 11.0F);
      var5.box(-3, -3, -3, 6, 12, 6, var1, BeastShape.Pattern.SCALES).box(-2, -3, 3, 4, 12, 1, var2);
      BeastShape.Bone var6 = this.bone("head", var5, 0.0F, 17.0F, 11.0F);
      var6.box(-5, -2, -3, 10, 6, 11, var1, BeastShape.Pattern.SCALES);
      var6.box(-4, 1, 8, 2, 2, 1, 15918394).box(2, 1, 8, 2, 2, 1, 15918394);
      var6.box(-2, 4, -1, 4, 1, 7, var3);
      this.fangs(var6, 4, 9, 3);
      BeastShape.Bone var7 = this.bone("jaw", var6, 0.0F, 15.0F, 10.0F);
      var7.box(-4, -2, 0, 8, 2, 8, var2).box(-1, 0, 8, 2, 0, 5, 12595274);
      this.chain("seg", var4, 0.0F, 4.0F, 0.0F, 8, 8, 0.7F, 7, 0.0F, var1, var2, BeastShape.Pattern.SCALES);

      for (int var8 = 0; var8 < 8; var8++) {
         BeastShape.Bone var9 = this.bones.get(this.bones.size() - 8 + var8);
         var9.ry = var8 < 3 ? 0.21F : -0.22F;
         var9.box(-1, Math.max(1, 4 - var8 / 2), -7, 2, Math.max(2, 5 - var8 / 2), 5, var3, BeastShape.Pattern.SCALES);
      }

      for (int var11 : new int[]{-1, 1}) {
         BeastShape.Bone var12 = this.bone("hood_" + var11, var5, (float)(var11 * 2), 15.0F, 11.0F).turn(0.13F, (float)var11 * 0.21F, (float)var11 * 0.23F);
         var12.box(var11 < 0 ? -5 : 0, -7, -3, 5, 9, 5, 5470279, BeastShape.Pattern.SCALES);
         var12.box(var11 < 0 ? -4 : 1, -5, 2, 3, 5, 1, var3, BeastShape.Pattern.SCALES);
      }
   }

   private void xiangyaZhu() {
      int var1 = 7031346;
      int var2 = 4008478;
      int var3 = 15853774;
      BeastShape.Quad var4 = this.quad(15, 12, 20, 6, 5, 12, 10, 8, var1, var2, 14696476, BeastShape.Pattern.FUR);
      var4.body.box(-8, -3, 1, 16, 11, 10, var1, BeastShape.Pattern.FUR);
      var4.body.box(-4, 6, 2, 8, 4, 7, var2, BeastShape.Pattern.FUR);

      for (int var8 : new int[]{-1, 1}) {
         this.bone("ivory_" + var8, var4.head, (float)(var8 * 5), 11.0F, 16.0F)
            .turn(-0.2F, (float)(-var8) * 0.23F, (float)var8 * 0.16F)
            .box(-2, -1, -1, 4, 3, 9, var3)
            .box(-1, 0, 6, 2, 5, 4, var3)
            .box(-1, 4, 8, 2, 5, 2, var3);
      }

      var4.head.box(-3, -4, 8, 6, 5, 3, 11565672).box(-2, -2, 11, 1, 2, 1, var2).box(1, -2, 11, 1, 2, 1, var2);

      for (int var14 : new int[]{-1, 1}) {
         int var9 = var14 < 0 ? -6 : 4;
         var4.head.box(var9, -5, 6, 2, 2, 7, var3).box(var9, -3, 11, 2, 5, 2, var3);
         var4.head.box(var14 < 0 ? -7 : 4, 3, 1, 3, 4, 1, var2);
      }

      for (byte var11 = -7; var11 <= 5; var11 += 3) {
         var4.body.box(-1, 5, var11, 2, 3, 2, var2);
      }

      this.bone("tail0", var4.body, 0.0F, 14.0F, -8.0F).box(-1, -5, -2, 2, 6, 2, var2);
   }

   private void jialong() {
      int var1 = 2911902;
      int var2 = 12575712;
      int var3 = 6279368;
      int var4 = 15262410;
      BeastShape.Bone var5 = this.bone("body", null, 0.0F, 10.0F, 4.0F);
      var5.box(-5, -5, -8, 10, 10, 16, var1, BeastShape.Pattern.SCALES).box(-4, -6, -7, 8, 1, 14, var2);
      var5.box(0, 5, -6, 1, 5, 12, var3);
      BeastShape.Bone var6 = this.bone("neck", var5, 0.0F, 12.0F, 11.0F);
      var6.box(-4, -3, -3, 8, 12, 8, var1, BeastShape.Pattern.SCALES).box(-3, -3, 5, 6, 11, 1, var2);
      BeastShape.Bone var7 = this.bone("head", var6, 0.0F, 23.0F, 12.0F);
      var7.box(-5, -3, -3, 10, 8, 9, var1, BeastShape.Pattern.SCALES).box(-4, -3, 6, 8, 5, 7, var1, BeastShape.Pattern.SCALES);
      var7.box(-5, 1, 6, 2, 2, 1, 16765498).box(3, 1, 6, 2, 2, 1, 16765498);
      var7.box(-7, -1, 11, 1, 1, 9, var3).box(6, -1, 11, 1, 1, 9, var3);
      var7.box(0, 5, -6, 1, 5, 9, var3);
      this.horns(var7, 8, 9, var4, 7);
      this.bone("jaw", var7, 0.0F, 20.0F, 14.0F).box(-4, -3, -2, 8, 2, 10, var2).box(-3, -1, 6, 1, 2, 1, var4).box(2, -1, 6, 1, 2, 1, var4);
      BeastShape.Bone var8 = this.chain("seg", var5, 0.0F, 10.0F, -8.0F, 7, 10, 0.9F, 8, -0.7F, var1, var2, BeastShape.Pattern.SCALES);
      var8.box(-8, -2, -13, 16, 4, 8, var3, BeastShape.Pattern.SCALES).box(-2, 1, -13, 4, 6, 8, var3);

      for (int var9 = 0; var9 < 7; var9++) {
         BeastShape.Bone var10 = this.bones.get(this.bones.size() - 7 + var9);
         var10.ry = var9 < 4 ? -0.19F : 0.2F;
         var10.box(-1, Math.max(1, 5 - var9 / 2), -8, 3, 4, 6, var3, BeastShape.Pattern.SCALES);
      }

      for (int var12 : new int[]{-1, 1}) {
         BeastShape.Bone var13 = this.bone("gill_" + var12, var7, (float)(var12 * 4), 23.0F, 12.0F).turn(0.09F, (float)var12 * 0.29F, (float)var12 * 0.19F);
         var13.box(var12 < 0 ? -6 : 0, -4, -10, 6, 8, 10, var3, BeastShape.Pattern.SCALES);
         var13.box(var12 < 0 ? -4 : 0, -2, -14, 4, 5, 7, var1, BeastShape.Pattern.SCALES);
      }

      this.legs(var5, 6, 5, 7, var1, var4);
   }

   private void legs(BeastShape.Bone var1, int var2, int var3, int var4, int var5, int var6) {
      String[] var7 = new String[]{"leg_a1", "leg_b1", "leg_b2", "leg_a2"};
      int[][] var8 = new int[][]{{-var2, var4}, {var2, var4}, {-var2, -var4}, {var2, -var4}};

      for (int var9 = 0; var9 < 4; var9++) {
         BeastShape.Bone var10 = this.bone(var7[var9], var1, (float)var8[var9][0], (float)(var3 + 2), (float)var8[var9][1]);
         var10.box(-2, -var3 - 2, -2, 4, var3 + 4, 4, var5, BeastShape.Pattern.SCALES);

         for (byte var11 = -2; var11 <= 1; var11 += 3) {
            var10.box(var11, -var3 - 2, 2, 1, 1, 3, var6);
         }
      }
   }

   private void zileiDiao() {
      int var1 = 7028648;
      int var2 = 13215487;
      int var3 = 16773754;
      int var4 = 15251500;
      BeastShape.Bone var5 = this.bone("body", null, 0.0F, 14.0F, 0.0F);
      var5.box(-5, -5, -8, 10, 10, 14, var1, BeastShape.Pattern.FUR).box(-4, -6, -4, 8, 2, 9, var2);
      BeastShape.Bone var6 = this.bone("head", var5, 0.0F, 19.0F, 6.0F);
      var6.box(-4, -2, -1, 8, 8, 8, var2, BeastShape.Pattern.FUR);
      var6.box(-3, 2, 7, 2, 2, 1, var3).box(1, 2, 7, 2, 2, 1, var3);
      var6.box(-2, -1, 7, 4, 3, 5, var4).box(-1, -3, 10, 2, 2, 2, var4);
      var6.box(-1, 6, -4, 2, 3, 7, var3).box(-1, 8, -8, 2, 2, 5, var3);
      this.featherWings(var5, 17, 1, var1, 4533112, var3, false);
      var5.box(-5, -6, 1, 10, 6, 8, var2, BeastShape.Pattern.FUR);

      for (int var10 : new int[]{-1, 1}) {
         this.bone("crest_" + var10, var6, (float)(var10 * 3), 24.0F, 6.0F)
            .turn(0.26F, (float)var10 * 0.27F, 0.0F)
            .box(-1, 0, -10, 3, 4, 10, var3)
            .box(-1, 2, -13, 2, 2, 4, var2);
      }

      BeastShape.Bone var13 = this.bone("tail0", var5, 0.0F, 14.0F, -8.0F);
      var13.box(-5, -1, -11, 10, 2, 11, var1, BeastShape.Pattern.FUR).box(-2, -1, -16, 4, 1, 6, var3);

      for (int var11 : new int[]{-1, 1}) {
         BeastShape.Bone var12 = this.bone(var11 < 0 ? "leg_a1" : "leg_b1", var5, (float)(var11 * 3), 10.0F, 0.0F);
         var12.box(-1, -10, -1, 2, 10, 2, var4).box(-2, -10, 1, 1, 1, 4, var4).box(1, -10, 1, 1, 1, 4, var4).box(0, -10, -4, 1, 1, 3, var4);
      }
   }

   private void jiuwei() {
      int var1 = 14242859;
      int var2 = 16183012;
      int var3 = 7329535;
      BeastShape.Quad var4 = this.quad(10, 9, 17, 9, 3, 10, 8, 6, var1, var2, var3, BeastShape.Pattern.FUR);
      this.ruff(var4, 5, 17, 7, var2, 11025703);
      var4.head.box(-2, -4, 6, 4, 3, 5, var2).box(-1, -2, 11, 2, 2, 1, 2365976);
      var4.head.box(-5, 4, 1, 3, 6, 2, var1).box(2, 4, 1, 3, 6, 2, var1).box(-4, 5, 3, 1, 3, 1, var2).box(3, 5, 3, 1, 3, 1, var2);
      var4.head.box(-1, 2, 6, 2, 2, 1, var3);
      var4.body.box(-4, -5, 3, 8, 6, 5, var2, BeastShape.Pattern.FUR);

      for (int var5 = 0; var5 < 9; var5++) {
         float var6 = (float)(var5 - 4) * 0.26F;
         float var7 = 0.35F + (float)(4 - Math.abs(var5 - 4)) * 0.14F;
         int var8 = 18 + (4 - Math.abs(var5 - 4)) * 3;
         BeastShape.Bone var9 = this.bone("tail" + var5, var4.body, (float)(var5 - 4) * 0.7F, 15.0F, -8.0F).turn(var7, var6, 0.0F);
         var9.box(-2, -2, -var8 + 5, 5, 5, var8 - 4, var1, BeastShape.Pattern.FUR);
         var9.box(-2, -2, -var8, 5, 5, 6, var2, BeastShape.Pattern.FUR).box(-1, -1, -var8 - 4, 3, 3, 5, var3, BeastShape.Pattern.FUR);
      }
   }

   private void jinshaXie() {
      int var1 = 14264622;
      int var2 = 9069591;
      int var3 = 15782522;
      int var4 = 13114910;
      BeastShape.Bone var5 = this.bone("body", null, 0.0F, 7.0F, 0.0F);
      var5.box(-8, -4, -11, 16, 8, 22, var1, BeastShape.Pattern.SCALES);

      for (byte var6 = -8; var6 <= 8; var6 += 4) {
         var5.box(-7, 4, var6, 14, 3, 4, var2, BeastShape.Pattern.SCALES);
         var5.box(-4, 6, var6 + 1, 8, 2, 2, var3, BeastShape.Pattern.SCALES);
      }

      for (byte var15 = -7; var15 <= 5; var15 += 6) {
         var5.box(-6, 3, var15, 12, 1, 4, var2);
      }

      BeastShape.Bone var16 = this.bone("head", var5, 0.0F, 7.0F, 9.0F);
      var16.box(-5, -3, 0, 10, 5, 5, var3, BeastShape.Pattern.SCALES);
      var16.box(-3, 2, 3, 2, 1, 2, var4).box(1, 2, 3, 2, 1, 2, var4).box(-3, -4, 5, 1, 2, 2, var2).box(2, -4, 5, 1, 2, 2, var2);

      for (int var10 : new int[]{-1, 1}) {
         BeastShape.Bone var11 = this.bone(var10 < 0 ? "claw_l" : "claw_r", var5, (float)(var10 * 7), 7.0F, 8.0F);
         var11.box(var10 < 0 ? -7 : 0, -1, -1, 7, 3, 3, var1).box(var10 < 0 ? -10 : 5, -1, 1, 5, 3, 8, var1);
         var11.box(var10 < 0 ? -14 : 4, -3, 8, 10, 7, 8, var3, BeastShape.Pattern.SCALES);
         var11.box(var10 < 0 ? -12 : 6, 4, 10, 6, 2, 5, var1, BeastShape.Pattern.SCALES);
         var11.box(var10 < 0 ? -14 : 12, -1, 15, 2, 4, 7, var2, BeastShape.Pattern.SCALES);
         var11.box(var10 < 0 ? -12 : 10, -1, 15, 2, 3, 6, var2).box(var10 < 0 ? -7 : 5, -1, 15, 2, 3, 6, var2);

         for (int var12 = 0; var12 < 4; var12++) {
            int var13 = 5 - var12 * 4;
            BeastShape.Bone var14 = this.bone(
               (var12 + (var10 > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + var12 + var10 : "leg_b" + var12 + var10, var5, (float)(var10 * 7), 7.0F, (float)var13
            );
            var14.box(var10 < 0 ? -7 : 0, -1, -1, 7, 2, 2, var2).box(var10 < 0 ? -8 : 6, -7, -1, 2, 8, 2, var1);
         }
      }

      BeastShape.Bone var17 = this.bone("sting0", var5, 0.0F, 9.0F, -9.0F);
      var17.box(-3, -2, -8, 6, 6, 9, var1, BeastShape.Pattern.SCALES);
      BeastShape.Bone var18 = this.bone("sting1", var17, 0.0F, 13.0F, -16.0F);
      var18.box(-3, -2, -3, 5, 10, 5, var1, BeastShape.Pattern.SCALES);
      BeastShape.Bone var19 = this.bone("sting2", var18, 0.0F, 22.0F, -14.0F);
      var19.box(-2, -2, -2, 5, 5, 9, var1, BeastShape.Pattern.SCALES);
      BeastShape.Bone var20 = this.bone("sting3", var19, 0.0F, 23.0F, -5.0F);
      var20.box(-2, -2, -1, 5, 5, 6, var2).box(-1, -6, 3, 2, 5, 2, var4);
   }

   private void xuanbingXiong() {
      int var1 = 14477810;
      int var2 = 8296622;
      int var3 = 8378101;
      BeastShape.Quad var4 = this.quad(19, 16, 23, 9, 6, 12, 10, 8, var1, var2, 3046358, BeastShape.Pattern.FUR);
      this.ruff(var4, 8, 20, 8, 12899813, 10270413);

      for (int var8 : new int[]{-1, 1}) {
         BeastShape.Bone var9 = this.bone("ice_" + var8, var4.body, (float)(var8 * 8), 23.0F, 4.0F).turn(0.1F, 0.0F, (float)var8 * 0.44F);
         var9.box(-3, -2, -4, 6, 9, 8, 6069452, BeastShape.Pattern.SCALES);
         var9.box(-2, 7, -3, 4, 9, 5, var3).box(-1, 16, -2, 2, 5, 3, 14612475);
      }

      var4.head.box(-3, -4, 7, 6, 5, 4, var2).box(-2, -1, 11, 4, 2, 1, 1844784);
      var4.head.box(-6, 3, 1, 3, 3, 2, var1).box(3, 3, 1, 3, 3, 2, var1);
      this.fangs(var4.head, 9, 8, 2);
      var4.body.box(-9, -3, 2, 18, 11, 9, var1, BeastShape.Pattern.FUR);
      int[][] var10 = new int[][]{{-5, -7, 5}, {3, -5, 8}, {-2, 0, 10}, {4, 4, 6}, {-7, 5, 7}, {1, -9, 4}};

      for (int[] var14 : var10) {
         var4.body.box(var14[0], 7, var14[1], 3, var14[2], 3, var3).box(var14[0] + 1, 7 + var14[2], var14[1] + 1, 1, 3, 1, 15268863);
      }

      this.bone("tail0", var4.body, 0.0F, 20.0F, -10.0F).box(-2, -2, -3, 4, 4, 3, var1, BeastShape.Pattern.FUR);
   }

   private void qilin() {
      int var1 = 4171898;
      int var2 = 15391136;
      int var3 = 15886875;
      int var4 = 16181168;
      int var5 = 5913122;
      BeastShape.Quad var6 = this.quad(12, 12, 20, 14, 4, 10, 9, 7, var1, var5, 16769370, BeastShape.Pattern.SCALES);
      this.ruff(var6, 6, 23, 9, 14387776, 10959411);

      for (int var10 : new int[]{-1, 1}) {
         BeastShape.Bone var11 = this.bone("antler_" + var10, var6.head, (float)(var10 * 3), 28.0F, 11.0F)
            .turn(0.2F, (float)var10 * 0.27F, (float)var10 * 0.19F);
         var11.box(-2, 0, -2, 4, 13, 4, var4).box(-1, 10, -7, 2, 4, 7, var4);
         var11.box(-1, 7, 0, 2, 8, 3, 15972966);
      }

      var6.body.box(-4, -6, -8, 8, 1, 16, var2);
      var6.body.box(-3, 4, 5, 6, 9, 5, var1, BeastShape.Pattern.SCALES).box(-1, 5, 2, 2, 11, 3, var3).box(-1, 5, -8, 2, 3, 10, var3);
      var6.head.box(-3, -4, 7, 6, 5, 5, var1, BeastShape.Pattern.SCALES).box(-3, -4, 12, 6, 2, 1, var2);
      var6.head.box(-6, -2, -2, 2, 8, 5, var3).box(4, -2, -2, 2, 8, 5, var3);
      var6.head.box(-6, 0, 9, 1, 1, 8, var4).box(5, 0, 9, 1, 1, 8, var4);

      for (int var18 : new int[]{-1, 1}) {
         int var19 = var18 < 0 ? -4 : 2;
         var6.head.box(var19, 4, 1, 2, 9, 2, var4).box(var19 + var18 * 3, 9, 1, 3, 2, 2, var4).box(var19 + var18 * 4, 11, 1, 2, 4, 2, var4);
         var6.head.box(var19, 10, -3, 2, 2, 4, var4);
      }

      for (BeastShape.Bone var16 : this.bones) {
         if (var16.name.startsWith("leg")) {
            var16.box(-2, -12, -2, 4, 3, 4, var3, BeastShape.Pattern.FUR).box(-2, -15, -2, 4, 3, 4, var5);
         }
      }

      BeastShape.Bone var14 = this.bone("tail0", var6.body, 0.0F, 21.0F, -9.0F);
      var14.box(-1, -1, -9, 2, 2, 9, var1, BeastShape.Pattern.SCALES);
      this.bone("tail1", var14, 0.0F, 21.0F, -18.0F).box(-3, -4, -8, 6, 8, 8, var3, BeastShape.Pattern.FUR);
   }

   private void taotie() {
      int var1 = 8018734;
      int var2 = 5012070;
      int var3 = 14199098;
      int var4 = 5902100;
      BeastShape.Quad var5 = this.quad(19, 14, 19, 8, 6, 24, 15, 11, var1, var2, 16722450, BeastShape.Pattern.SCALES);
      this.ruff(var5, 9, 18, 9, 6113078, 11305301);
      var5.jaw.turn(0.21F, 0.0F, 0.0F);

      for (int var9 : new int[]{-8, 8}) {
         this.bone("mask_" + var9, var5.head, (float)var9, 23.0F, 13.0F)
            .turn(0.0F, (float)var9 * 0.037F, (float)var9 * -0.03F)
            .box(-3, -7, -4, 6, 14, 7, var2, BeastShape.Pattern.SCALES)
            .box(-2, 1, 3, 4, 3, 2, var3)
            .box(-1, 1, 4, 2, 2, 2, 16409413);
      }

      var5.head.box(-11, -9, 0, 22, 2, 9, var4);

      for (byte var10 = -10; var10 <= 8; var10 += 3) {
         var5.head.box(var10, -10, 9, 2, 4, 2, 15853774);
      }

      var5.head.box(-9, 2, 10, 5, 4, 1, var3).box(4, 2, 10, 5, 4, 1, var3).box(-8, 3, 11, 3, 2, 1, 16722450).box(5, 3, 11, 3, 2, 1, 16722450);
      var5.head.box(-2, -5, 10, 4, 10, 2, var2);
      this.horns(var5.head, 20, 14, var3, 9);
      Iterator var11 = var5.jaw.boxes.iterator();
      if (var11.hasNext()) {
         BeastShape.Box var13 = (BeastShape.Box)var11.next();
         var5.jaw.boxes.set(0, new BeastShape.Box(-10, -8, 0, 20, 4, 11, var2, BeastShape.Pattern.SCALES));
      }

      for (byte var12 = -9; var12 <= 7; var12 += 4) {
         var5.jaw.box(var12, -4, 9, 2, 3, 2, 15853774);
      }

      var5.body.box(-10, 0, -2, 20, 9, 9, var1, BeastShape.Pattern.SCALES);
      this.bone("tail0", var5.body, 0.0F, 16.0F, -8.0F).box(-2, -2, -10, 4, 4, 10, var2, BeastShape.Pattern.SCALES);
   }

   private void qiongqi() {
      int var1 = 9314084;
      int var2 = 2757654;
      int var3 = 14273972;
      BeastShape.Quad var4 = this.quad(10, 10, 19, 9, 4, 10, 9, 8, var1, var2, 16769338, BeastShape.Pattern.STRIPES);
      var4.head.box(-3, -4, 8, 6, 4, 3, var2);
      var4.head.box(-5, 4, 2, 2, 4, 2, var2).box(3, 4, 2, 2, 4, 2, var2);
      this.horns(var4.head, 8, 9, var3, 6);
      this.fangs(var4.head, 9, 9, 4);
      this.featherWings(var4.body, 18, 2, var2, var1, var3, true);
      this.ruff(var4, 6, 19, 7, 7609642, 4203307);
      var4.body.box(-6, -5, 3, 12, 7, 9, var1, BeastShape.Pattern.STRIPES);

      for (byte var5 = -7; var5 <= 5; var5 += 4) {
         var4.body.box(-1, 5, var5, 2, 3, 2, var3);
      }

      BeastShape.Bone var6 = this.bone("tail0", var4.body, 0.0F, 17.0F, -9.0F);
      var6.box(-1, -1, -11, 3, 3, 11, var1, BeastShape.Pattern.STRIPES);
      this.bone("tail1", var6, 0.0F, 17.0F, -20.0F).box(-2, -2, -6, 5, 5, 6, var2).box(0, 0, -10, 1, 1, 4, var3);
   }

   private void taowu() {
      int var1 = 5984584;
      int var2 = 3024932;
      int var3 = 11897454;
      int var4 = 15590344;
      BeastShape.Quad var5 = this.quad(18, 14, 21, 10, 5, 13, 12, 8, var1, var2, 16719390, BeastShape.Pattern.FUR);
      this.ruff(var5, 8, 21, 9, 6707023, 2827816);

      for (int var9 : new int[]{-1, 1}) {
         BeastShape.Bone var10 = this.bone("mane_" + var9, var5.body, (float)(var9 * 8), 22.0F, 4.0F).turn(0.16F, 0.0F, (float)var9 * 0.3F);
         var10.box(-3, -5, -7, 7, 12, 13, var2, BeastShape.Pattern.FUR);
         var10.box(-2, 5, -8, 5, 7, 10, var1, BeastShape.Pattern.FUR);
      }

      var5.head.box(-4, -5, 8, 8, 8, 1, var3).box(-3, 0, 9, 2, 2, 1, 16719390).box(1, 0, 9, 2, 2, 1, 16719390);
      var5.head
         .box(-7, -9, -2, 3, 16, 8, var2, BeastShape.Pattern.FUR)
         .box(4, -9, -2, 3, 16, 8, var2, BeastShape.Pattern.FUR)
         .box(-5, 5, -2, 10, 4, 8, var2, BeastShape.Pattern.FUR);
      var5.head.box(-5, -6, 8, 2, 2, 6, var4).box(3, -6, 8, 2, 2, 6, var4).box(-5, -4, 12, 2, 5, 2, var4).box(3, -4, 12, 2, 5, 2, var4);
      var5.body.box(-8, -8, -6, 16, 6, 14, var2, BeastShape.Pattern.FUR).box(-8, 2, 1, 16, 7, 10, var1, BeastShape.Pattern.FUR);
      BeastShape.Bone var11 = this.bone("tail0", var5.body, 0.0F, 19.0F, -9.0F);
      var11.box(-3, -3, -13, 6, 6, 13, var1, BeastShape.Pattern.FUR);
      BeastShape.Bone var12 = this.bone("tail1", var11, 0.0F, 19.0F, -22.0F);
      var12.box(-2, -2, -12, 4, 4, 12, var2, BeastShape.Pattern.FUR);
      this.bone("tail2", var12, 0.0F, 19.0F, -34.0F).box(-4, -4, -7, 8, 8, 7, var2, BeastShape.Pattern.FUR);
   }

   private void hundun() {
      int var1 = 13206063;
      int var2 = 9391646;
      int var3 = 15029290;
      int var4 = 4860518;
      BeastShape.Bone var5 = this.bone("body", null, 0.0F, 17.0F, 0.0F);
      var5.box(-11, -9, -11, 22, 18, 22, var1, BeastShape.Pattern.FUR);
      var5.box(-13, -6, -8, 26, 12, 16, var1, BeastShape.Pattern.FUR).box(-8, -6, -13, 16, 12, 26, var1, BeastShape.Pattern.FUR);
      var5.box(-8, 9, -8, 16, 3, 16, var3, BeastShape.Pattern.FUR).box(-8, -11, -8, 16, 2, 16, var2);

      for (byte var6 = -8; var6 <= 8; var6 += 4) {
         var5.box(-10, 5, var6, 20, 5, 4, var1, BeastShape.Pattern.SCALES);
         var5.box(-5, 11, var6, 10, 3, 3, var6 % 8 == 0 ? var3 : var2, BeastShape.Pattern.SCALES);
      }

      for (int var9 : new int[]{-1, 1}) {
         for (int var10 = 0; var10 < 3; var10++) {
            BeastShape.Bone var11 = this.bone(
               (var10 + (var9 > 0 ? 1 : 0)) % 2 == 0 ? "leg_a" + var10 + var9 : "leg_b" + var10 + var9, var5, (float)(var9 * 9), 9.0F, (float)(8 - var10 * 8)
            );
            var11.box(-3, -9, -3, 6, 10, 6, var2, BeastShape.Pattern.FUR);
         }

         for (int var15 = 0; var15 < 2; var15++) {
            BeastShape.Bone var16 = this.bone(
               (var9 < 0 ? "wing_l" : "wing_r") + var15, var5, (float)(var9 * 12), (float)(23 - var15 * 5), (float)(4 - var15 * 9)
            );
            var16.turn(0.13F * (float)var15, (float)(-var9) * 0.22F * (float)var15, (float)(-var9) * (0.32F + (float)var15 * 0.16F));
            var16.box(var9 < 0 ? -16 + var15 * 4 : 0, 0, -4, 16 - var15 * 4, 4, 8, var4, BeastShape.Pattern.FUR);

            for (int var12 = 0; var12 < 4; var12++) {
               int var13 = var9 < 0 ? -18 + var12 * 4 : 14 - var12 * 4;
               var16.box(var13, -1, -11 + var12, 4, 3, 9, var4, BeastShape.Pattern.FUR);
               var16.box(var13, -1, -13 + var12, 4, 2, 3, var3, BeastShape.Pattern.SCALES);
            }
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

      private Bone(String var1, BeastShape.Bone var2, float var3, float var4, float var5) {
         this.name = var1;
         this.parent = var2;
         this.x = var3;
         this.y = var4;
         this.z = var5;
      }

      BeastShape.Bone box(int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
         return this.box(var1, var2, var3, var4, var5, var6, var7, BeastShape.Pattern.PLAIN);
      }

      BeastShape.Bone box(int var1, int var2, int var3, int var4, int var5, int var6, int var7, BeastShape.Pattern var8) {
         this.boxes.add(new BeastShape.Box(var1, var2, var3, var4, var5, var6, var7, var8));
         return this;
      }

      void texturedBox(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
         BeastShape.Box var9 = new BeastShape.Box(var1, var2, var3, var4, var5, var6, 16777215, BeastShape.Pattern.PLAIN);
         var9.u = var7;
         var9.v = var8;
         this.boxes.add(var9);
      }

      BeastShape.Bone turn(float var1, float var2, float var3) {
         this.rx = var1;
         this.ry = var2;
         this.rz = var3;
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

      Box(int var1, int var2, int var3, int var4, int var5, int var6, int var7, BeastShape.Pattern var8) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.w = var4;
         this.h = var5;
         this.d = var6;
         this.color = var7;
         this.pattern = var8;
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
