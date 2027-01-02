package com.mrlowpr.jalandao.worldgen.map;

import com.mrlowpr.jalandao.path.SectLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class RoadLayout {
   public static final double CORE_HALF = 2.5;
   public static final double CURB_HALF = 3.5;
   public static final double VERGE_HALF = 5.2;
   public static final double POST_OFFSET = 4.5;
   public static final double MILESTONE_OFFSET = 4.4;
   public static final double TREE_OFFSET = 6.5;
   public static final double TREE_MIN_ROAD_CLEARANCE = 5.2;
   public static final int TREE_CANOPY_RADIUS = 2;
   public static final int TREE_SPACING = 12;
   public static final int LANTERN_SPACING = 24;
   public static final int MILESTONE_SPACING = 48;

   private RoadLayout() {
   }

   public static RoadLayout.Metric measure(MapPlan.Segment var0, int var1, int var2) {
      double var3 = (double)(var0.x2() - var0.x1());
      double var5 = (double)(var0.z2() - var0.z1());
      double var7 = Math.max(1.0, var3 * var3 + var5 * var5);
      double var9 = Math.sqrt(var7);
      double var11 = Math.max(0.0, Math.min(1.0, ((double)(var1 - var0.x1()) * var3 + (double)(var2 - var0.z1()) * var5) / var7));
      double var13 = (double)var0.x1() + var11 * var3;
      double var15 = (double)var0.z1() + var11 * var5;
      double var17 = (double)var1 - var13;
      double var19 = (double)var2 - var15;
      double var21 = -var5 / var9;
      double var23 = var3 / var9;
      int var25 = var17 * var21 + var19 * var23 >= 0.0 ? 1 : -1;
      return new RoadLayout.Metric(Math.hypot(var17, var19), var11 * var9, var9, var21, var23, var25);
   }

   public static String facingTowardRoad(double var0, double var2, int var4) {
      double var5 = -var0 * (double)var4;
      double var7 = -var2 * (double)var4;
      if (Math.abs(var5) >= Math.abs(var7)) {
         return var5 > 0.0 ? "east" : "west";
      } else {
         return var7 > 0.0 ? "south" : "north";
      }
   }

   public static boolean clearOfSites(int var0, int var1, List<SectLayout.Place> var2, Function<SectLayout.Place, Coast.Facing> var3, int var4) {
      for (MapPlan.Settlement var6 : MapPlan.SETTLEMENTS) {
         int var7 = var6.kind().size / 2 + var4;
         if (Math.abs(var0 - var6.x()) <= var7 && Math.abs(var1 - var6.z()) <= var7) {
            return false;
         }
      }

      for (SectLayout.Place var11 : var2) {
         boolean var12 = ((Coast.Facing)var3.apply(var11)).sideways();
         int var8 = (var12 ? 32 : 24) + var4;
         int var9 = (var12 ? 24 : 32) + var4;
         if (Math.abs(var0 - var11.x()) <= var8 && Math.abs(var1 - var11.z()) <= var9) {
            return false;
         }
      }

      return true;
   }

   public static boolean clearOfAllRoads(int var0, int var1, List<MapPlan.Segment> var2, double var3) {
      for (MapPlan.Segment var6 : var2) {
         if (measure(var6, var0, var1).dist() < var3) {
            return false;
         }
      }

      return true;
   }

   public static List<RoadLayout.TreeSpot> treesForChunk(
      List<MapPlan.Segment> var0, List<MapPlan.Segment> var1, List<SectLayout.Place> var2, Function<SectLayout.Place, Coast.Facing> var3, int var4, int var5
   ) {
      ArrayList var6 = new ArrayList();
      byte var7 = 2;

      for (MapPlan.Segment var9 : var0) {
         double var10 = (double)(var9.x2() - var9.x1());
         double var12 = (double)(var9.z2() - var9.z1());
         double var14 = Math.hypot(var10, var12);
         if (!(var14 < 16.0)) {
            double var16 = var10 / var14;
            double var18 = var12 / var14;
            double var20 = -var18;
            double var22 = var16;
            double var24 = (double)(var4 + 8 - var9.x1()) * var16 + (double)(var5 + 8 - var9.z1()) * var18;
            int var26 = Math.max(0, (int)Math.floor((var24 - 28.0 - 8.0) / 12.0));
            int var27 = (int)Math.ceil((var24 + 28.0 - 8.0) / 12.0);

            for (int var28 = var26; var28 <= var27; var28++) {
               double var29 = 8.0 + (double)(var28 * 12);
               if (var29 > var14 - 8.0) {
                  break;
               }

               for (int var34 : new int[]{-1, 1}) {
                  int var35 = (int)Math.round((double)var9.x1() + var16 * var29 + var20 * (double)var34 * 6.5);
                  int var36 = (int)Math.round((double)var9.z1() + var18 * var29 + var22 * (double)var34 * 6.5);
                  if (var35 + var7 >= var4
                     && var35 - var7 <= var4 + 15
                     && var36 + var7 >= var5
                     && var36 - var7 <= var5 + 15
                     && clearOfSites(var35, var36, var2, var3, 3)
                     && clearOfAllRoads(var35, var36, var1, 5.2)) {
                     int var37 = mix(var35, var36);
                     int var38 = 4 + Math.floorMod(var37, 3);
                     var6.add(new RoadLayout.TreeSpot(var35, var36, var38, var34, var37));
                  }
               }
            }
         }
      }

      return var6;
   }

   public static List<RoadLayout.PropSpot> propsForChunk(
      List<MapPlan.Segment> var0, List<MapPlan.Segment> var1, List<SectLayout.Place> var2, Function<SectLayout.Place, Coast.Facing> var3, int var4, int var5
   ) {
      ArrayList var6 = new ArrayList();

      for (MapPlan.Segment var8 : var0) {
         double var9 = (double)(var8.x2() - var8.x1());
         double var11 = (double)(var8.z2() - var8.z1());
         double var13 = Math.hypot(var9, var11);
         if (!(var13 < 20.0)) {
            double var15 = var9 / var13;
            double var17 = var11 / var13;
            double var19 = -var17;
            double var21 = var15;
            double var23 = (double)(var4 + 8 - var8.x1()) * var15 + (double)(var5 + 8 - var8.z1()) * var17;
            int var25 = Math.max(0, (int)Math.floor((var23 - 28.0 - 14.0) / 24.0));
            int var26 = (int)Math.ceil((var23 + 28.0 - 14.0) / 24.0);

            for (int var27 = var25; var27 <= var26; var27++) {
               double var28 = 14.0 + (double)(var27 * 24);
               if (var28 > var13 - 10.0) {
                  break;
               }

               int var30 = (var27 & 1) == 0 ? 1 : -1;
               int var31 = (int)Math.round((double)var8.x1() + var15 * var28 + var19 * (double)var30 * 4.5);
               int var32 = (int)Math.round((double)var8.z1() + var17 * var28 + var21 * (double)var30 * 4.5);
               if (var31 >= var4
                  && var31 <= var4 + 15
                  && var32 >= var5
                  && var32 <= var5 + 15
                  && clearOfSites(var31, var32, var2, var3, 1)
                  && clearOfAllRoads(var31, var32, var1, 4.0)) {
                  var6.add(new RoadLayout.PropSpot(var31, var32, facingTowardRoad(var19, var21, var30), true, false, var30));
               }
            }

            int var35 = Math.max(0, (int)Math.floor((var23 - 28.0 - 26.0) / 48.0));
            int var36 = (int)Math.ceil((var23 + 28.0 - 26.0) / 48.0);

            for (int var29 = var35; var29 <= var36; var29++) {
               double var37 = 26.0 + (double)(var29 * 48);
               if (var37 > var13 - 14.0) {
                  break;
               }

               byte var38 = 1;
               int var33 = (int)Math.round((double)var8.x1() + var15 * var37 + var19 * (double)var38 * 4.4);
               int var34 = (int)Math.round((double)var8.z1() + var17 * var37 + var21 * (double)var38 * 4.4);
               if (var33 >= var4
                  && var33 <= var4 + 15
                  && var34 >= var5
                  && var34 <= var5 + 15
                  && clearOfSites(var33, var34, var2, var3, 2)
                  && clearOfAllRoads(var33, var34, var1, 3.9)) {
                  var6.add(new RoadLayout.PropSpot(var33, var34, facingTowardRoad(var19, var21, var38), false, true, var38));
               }
            }
         }
      }

      return var6;
   }

   public static boolean hasLeaf(int var0, int var1, int var2, int var3, int var4) {
      int var6 = Math.abs(var0) + Math.abs(var2);
      if (var1 == var3 - 1) {
         return var6 <= 3 && (Math.abs(var0) != 2 || Math.abs(var2) != 2);
      } else if (var1 != var3) {
         return var1 == var3 + 1 ? var6 <= 1 : false;
      } else {
         return var6 <= 3 && (var6 <= 2 || Math.floorMod(var4 + var0 * 7 + var2 * 13, 3) != 0);
      }
   }

   private static int mix(int var0, int var1) {
      int var2 = var0 * 374761393 + var1 * 668265263;
      var2 = (var2 ^ var2 >>> 13) * 1274126177;
      return var2 ^ var2 >>> 16;
   }

   public static record Metric(double dist, double along, double length, double nx, double nz, int side) {
   }

   public static record PropSpot(int x, int z, String facing, boolean lantern, boolean milestone, int side) {
   }

   public static record TreeSpot(int x, int z, int height, int side, int seed) {
   }
}
