package com.mrlowpr.jalandao.worldgen.map;

import com.mrlowpr.jalandao.path.SectLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class MapPlan {
   public static final String YUAN = "Great Yuan Empire";
   public static final String TANG = "Great Tang Empire";
   public static final List<MapPlan.Settlement> SETTLEMENTS = build();

   private MapPlan() {
   }

   private static List<MapPlan.Settlement> build() {
      ArrayList var0 = new ArrayList();
      var0.add(new MapPlan.Settlement("Yuan", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.CAPITAL, 0, -2200));
      var0.add(new MapPlan.Settlement("Tang", "Leize", "Great Tang Empire", MapPlan.Kind.CAPITAL, 0, -10500));
      kingdom(var0, "Tianyang", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.CITY, 1600, -1400);
      kingdom(var0, "Yunmeng", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.TOWN, -1500, 1300);
      kingdom(var0, "Canglan", "Qinglong", "Great Yuan Empire", MapPlan.Kind.CITY, 4300, 0);
      kingdom(var0, "Chiyang", "Chiyan", "Great Yuan Empire", MapPlan.Kind.CITY, 0, 4300);
      kingdom(var0, "Huayun", "Xuanbing", "Great Yuan Empire", MapPlan.Kind.TOWN, 0, -4500);
      kingdom(var0, "Qingfeng", "Jinsha", "Great Yuan Empire", MapPlan.Kind.TOWN, -4300, 0);
      kingdom(var0, "Ximen", "Fenglan", "Great Tang Empire", MapPlan.Kind.CITY, -3200, -10200);
      kingdom(var0, "Beixue", "Houtu", "Great Tang Empire", MapPlan.Kind.CITY, 3200, -10200);
      kingdom(var0, "Hanbing", "Leize", "Great Tang Empire", MapPlan.Kind.TOWN, -1100, -12200);
      kingdom(var0, "Tieyan", "Leize", "Great Tang Empire", MapPlan.Kind.TOWN, 1100, -12200);
      return List.copyOf(var0);
   }

   private static void kingdom(List<MapPlan.Settlement> var0, String var1, String var2, String var3, MapPlan.Kind var4, int var5, int var6) {
      var0.add(new MapPlan.Settlement(var1, var2, var3, var4, var5, var6));
      var0.add(new MapPlan.Settlement(var1 + " Timur", var2, var3, MapPlan.Kind.VILLAGE, var5 + 520, var6 + 340));
      var0.add(new MapPlan.Settlement(var1 + " Barat", var2, var3, MapPlan.Kind.VILLAGE, var5 - 520, var6 + 340));
   }

   public static MapPlan.Settlement settlementAt(int var0, int var1) {
      for (MapPlan.Settlement var3 : SETTLEMENTS) {
         if (var3.contains(var0, var1)) {
            return var3;
         }
      }

      return null;
   }

   public static List<MapPlan.Segment> roads(long var0, Function<SectLayout.Place, Coast.Gate> var2) {
      ArrayList var3 = new ArrayList();
      MapPlan.Settlement var4 = SETTLEMENTS.get(0);
      MapPlan.Settlement var5 = SETTLEMENTS.get(1);
      link(var3, var4.x(), var4.z(), var4, var5);
      MapPlan.Settlement var6 = null;

      for (MapPlan.Settlement var8 : SETTLEMENTS.subList(2, SETTLEMENTS.size())) {
         if (var8.kind() != MapPlan.Kind.VILLAGE) {
            var6 = var8;
            link(var3, var8.x(), var8.z(), var8, var8.empire().equals("Great Yuan Empire") ? var4 : var5);
         } else {
            link(var3, var8.x(), var8.z(), var8, var6);
         }
      }

      for (SectLayout.Place var10 : SectLayout.all(var0)) {
         sectRoad(var3, var10, (Coast.Gate)var2.apply(var10));
      }

      return var3;
   }

   private static void sectRoad(List<MapPlan.Segment> var0, SectLayout.Place var1, Coast.Gate var2) {
      Coast.Facing var3 = var2.facing();
      int var4 = 32 + Math.max(16, var2.bridge() + 24);
      int var5 = var1.x() + var3.x(0, var4);
      int var6 = var1.z() + var3.z(0, var4);
      var0.add(new MapPlan.Segment(var1.x() + var3.x(0, 30), var1.z() + var3.z(0, 30), var5, var6));
      MapPlan.Settlement var7 = null;

      for (MapPlan.Settlement var9 : SETTLEMENTS) {
         if (var7 == null || distance(var9, var1) < distance(var7, var1)) {
            var7 = var9;
         }
      }

      int[] var14 = gate(var7, var5, var6);
      if (crosses(var1, var5, var6, var14[0], var14[1])) {
         int var16 = (var14[0] - var1.x()) * var3.x(1, 0) + (var14[1] - var1.z()) * var3.z(1, 0) < 0 ? -1 : 1;
         int var10 = var1.x() + var3.x(var16 * 56, var4);
         int var11 = var1.z() + var3.z(var16 * 56, var4);
         var0.add(new MapPlan.Segment(var5, var6, var10, var11));
         var5 = var10;
         var6 = var11;
         var14 = gate(var7, var10, var11);
         if (crosses(var1, var10, var11, var14[0], var14[1])) {
            int var12 = var1.x() + var3.x(var16 * 56, -56);
            int var13 = var1.z() + var3.z(var16 * 56, -56);
            var0.add(new MapPlan.Segment(var10, var11, var12, var13));
            var5 = var12;
            var6 = var13;
         }
      }

      link(var0, var5, var6, null, var7);
   }

   private static boolean crosses(SectLayout.Place var0, int var1, int var2, int var3, int var4) {
      int var5 = (int)Math.hypot((double)(var3 - var1), (double)(var4 - var2)) / 4 + 1;

      for (int var6 = 0; var6 <= var5; var6++) {
         if (Math.abs(var1 + (var3 - var1) * var6 / var5 - var0.x()) <= 38 && Math.abs(var2 + (var4 - var2) * var6 / var5 - var0.z()) <= 38) {
            return true;
         }
      }

      return false;
   }

   private static double distance(MapPlan.Settlement var0, SectLayout.Place var1) {
      return Math.hypot((double)(var0.x() - var1.x()), (double)(var0.z() - var1.z()));
   }

   private static void link(List<MapPlan.Segment> var0, int var1, int var2, MapPlan.Settlement var3, MapPlan.Settlement var4) {
      if (var3 != null) {
         int[] var5 = gate(var3, var4.x(), var4.z());
         var1 = var5[0];
         var2 = var5[1];
      }

      int[] var6 = gate(var4, var1, var2);
      var0.add(new MapPlan.Segment(var1, var2, var6[0], var6[1]));
   }

   private static int[] gate(MapPlan.Settlement var0, int var1, int var2) {
      int var3 = var1 - var0.x();
      int var4 = var2 - var0.z();
      int var5 = var0.kind().size / 2;
      return Math.abs(var3) > Math.abs(var4)
         ? new int[]{var0.x() + (var3 > 0 ? var5 : -var5 - 1), var0.z()}
         : new int[]{var0.x(), var0.z() + (var4 > 0 ? var5 : -var5 - 1)};
   }

   public static enum Kind {
      VILLAGE(96, "Desa"),
      TOWN(192, "Kota Distrik"),
      CITY(320, "Kota Prefektur"),
      CAPITAL(640, "Ibu Kota");

      public final int size;
      public final String label;

      private Kind(int var3, String var4) {
         this.size = var3;
         this.label = var4;
      }
   }

   public static record Segment(int x1, int z1, int x2, int z2) {
   }

   public static record Settlement(String name, String continent, String empire, MapPlan.Kind kind, int x, int z) {
      public int minX() {
         return this.x - this.kind.size / 2;
      }

      public int minZ() {
         return this.z - this.kind.size / 2;
      }

      public boolean contains(int var1, int var2) {
         return var1 >= this.minX() && var2 >= this.minZ() && var1 < this.minX() + this.kind.size && var2 < this.minZ() + this.kind.size;
      }

      public String title() {
         return this.kind.label + " " + this.name + " · " + this.continent + " · " + this.empire;
      }
   }
}
