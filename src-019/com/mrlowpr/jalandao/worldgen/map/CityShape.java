package com.mrlowpr.jalandao.worldgen.map;

public final class CityShape {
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

   private CityShape() {
   }

   public static void column(MapPlan.Settlement var0, int var1, int var2, CityShape.Out var3) {
      int var4 = var0.kind().size;
      int var5 = var1 - var4 / 2;
      int var6 = var2 - var4 / 2;
      boolean var7 = var5 < 0;
      boolean var8 = var6 < 0;
      int var9 = var7 ? -var5 - 1 : var5;
      int var10 = var8 ? -var6 - 1 : var6;
      boolean var11 = var0.kind() == MapPlan.Kind.VILLAGE;
      int var12 = var11 ? 3 : 5;
      int var13 = var4 / 2;
      int var14 = Math.max(var9, var10);
      if (var14 >= var13 - 3) {
         var3.set(0, "jalandao:dao_bricks");
         wall(var11, Math.min(var9, var10), var14 - (var13 - 3), var9 > var10, var7, var8, var3);
      } else {
         byte var15 = switch (var0.kind()) {
            case CAPITAL -> 96;
            case CITY -> 52;
            case TOWN -> 36;
            case VILLAGE -> 18;
         };

         byte var16 = switch (var0.kind()) {
            case CAPITAL -> 72;
            case CITY -> 40;
            case TOWN -> 28;
            case VILLAGE -> 14;
         };
         if (var8 && var9 < var15 / 2 + 4 && var10 >= var12 && var10 < var16 + 12) {
            palace(var0, var5 + var15 / 2, var10 - 8, var15, var16, var9, var10, var3);
         } else if (var9 >= var12 && var10 >= var12) {
            int var28 = var9 - var12;
            int var18 = var10 - var12;
            int var19 = var28 / 20;
            int var20 = var18 / 20;
            boolean var21 = var12 + (var19 + 1) * 20 <= var13 - 5
               && var12 + (var20 + 1) * 20 <= var13 - 5
               && (!var8 || var12 + var19 * 20 >= var15 / 2 + 4 || var12 + var20 * 20 >= var16 + 12);
            int var22 = var28 % 20 - 2;
            int var23 = var18 % 20 - 2;
            if (var21 && var22 >= 0 && var22 <= 15 && var23 >= 0 && var23 <= 15) {
               int var24 = var19 * 73856093 ^ var20 * 19349663 ^ ((var7 ? 1 : 0) + (var8 ? 2 : 0) + 1) * 83492791 ^ var0.x() * 31 + var0.z();
               var24 = (var24 ^ var24 >>> 16) * 73244475;
               int var25 = Math.floorMod(var24 ^ var24 >>> 16, 100);
               CityShape.Lot var26 = new CityShape.Lot(var22, var23, var7, var8, var3);
               boolean var27 = Math.floorMod(var24 >>> 8, var11 ? 2 : 9) == 0;
               if (var25 < 55) {
                  house(var26);
                  if (var27 && var22 == 4 && var23 == 5) {
                     var3.npc(1, var25 % 2 == 0 ? "petani" : "pemburu");
                  }
               } else if (var25 < 72) {
                  shop(var26);
                  if (var27 && var22 == 7 && var23 == 7) {
                     var3.npc(1, new String[]{"pedagang", "tabib", "pandai_artefak"}[var25 % 3]);
                  }
               } else if (var25 < 84) {
                  inn(var26);
                  if (var27 && var22 == 10 && var23 == 5) {
                     var3.npc(1, var25 % 2 == 0 ? "pengembara" : "pendekar");
                  }
               } else {
                  garden(var26);
               }
            } else {
               var3.set(0, var21 ? "jalandao:courtyard_stone" : "jalandao:spirit_soil");
            }
         } else {
            var3.set(0, var9 < var12 - 1 && var10 < var12 - 1 ? "jalandao:courtyard_stone" : "jalandao:polished_dao_stone");
            int var17 = Math.max(var9, var10);
            if (Math.min(var9, var10) == var12 - 1 && var17 % 16 == 8) {
               lamp(var3, 1);
            }
         }
      }
   }

   private static void wall(boolean var0, int var1, int var2, boolean var3, boolean var4, boolean var5, CityShape.Out var6) {
      int var7 = var0 ? 3 : 5;
      if (var1 >= var7) {
         if (var1 == var7) {
            for (int var9 = 1; var9 <= (var0 ? 3 : 8); var9++) {
               var6.set(var9, "jalandao:crimson_pillar");
            }

            var6.set(var0 ? 4 : 9, "jalandao:dao_lantern");
            if (!var0) {
               var6.set(1, "jalandao:carved_dao_stone");
            }
         } else if (var0) {
            if (var2 == 1) {
               var6.set(1, "jalandao:dao_bricks");
            }
         } else {
            for (int var8 = 1; var8 <= 5; var8++) {
               var6.set(var8, var8 == 5 ? "jalandao:carved_dao_stone" : "jalandao:dao_bricks");
            }

            if (var2 != 1 && var1 % 2 == 0) {
               var6.set(6, "jalandao:dao_bricks");
            }
         }
      } else {
         var6.set(0, "jalandao:courtyard_stone");
         if (!var0) {
            var6.set(7, var1 <= 1 ? "jalandao:gilded_plaque" : "jalandao:crimson_planks");
            var6.set(8, var2 == 1 ? "jalandao:crimson_tile" : "jalandao:jade_tile_slab");
            if (var2 == 1) {
               var6.set(9, "jalandao:jade_tile");
            }

            if (var1 <= 2) {
               var6.set(10, "jalandao:crimson_tile");
               if (var1 == 2 || var2 == 1) {
                  var6.set(11, "jalandao:gilded_plaque");
               }
            }
         }
      }
   }

   private static void lamp(CityShape.Out var0, int var1) {
      var0.set(var1, "jalandao:crimson_pillar");
      var0.set(var1 + 1, "jalandao:crimson_pillar");
      var0.set(var1 + 2, "jalandao:dao_lantern");
   }

   private static boolean shell(CityShape.Lot var0, int var1, int var2, boolean var3) {
      int var4 = var0.p;
      int var5 = var0.q;
      if (var4 >= 1 && var4 <= 14 && var5 >= 2 && var5 <= 13) {
         boolean var6 = var4 == 1 || var4 == 14 || var5 == 2 || var5 == 13;
         var0.set(var1, var6 ? "jalandao:dao_bricks" : "jalandao:crimson_planks");
         if (!var6) {
            return true;
         } else {
            boolean var7 = (var4 == 1 || var4 == 14) && (var5 == 2 || var5 == 13 || var5 == 8) || (var5 == 2 || var5 == 13) && (var4 == 5 || var4 == 10);

            for (int var8 = 1; var8 <= var2; var8++) {
               if (!var3 || var5 != 2 || var4 != 7 && var4 != 8 || var8 > 3) {
                  if (var7) {
                     var0.set(var1 + var8, var8 == 1 ? "jalandao:carved_dao_stone" : "jalandao:crimson_pillar");
                  } else if (var5 == 2 && var8 == var2) {
                     var0.set(var1 + var8, Math.abs(2 * var4 - 15) <= 3 ? "jalandao:gilded_plaque" : "jalandao:crimson_planks");
                  } else if (var8 != 2 || var4 != 3 && var4 != 12 && var5 != 5 && var5 != 11) {
                     var0.set(var1 + var8, var8 == 1 ? "jalandao:dao_bricks" : "jalandao:cloud_wall");
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void house(CityShape.Lot var0) {
      if (shell(var0, 0, 4, true)) {
         int var1 = var0.p;
         int var2 = var0.q;
         if (var2 == 8 && var1 != 4 && var1 != 11 || var1 == 7 && var2 > 8) {
            for (int var3 = 1; var3 <= 4; var3++) {
               var0.set(var3, "jalandao:cloud_wall");
            }
         } else if ((var1 == 2 || var1 == 13) && var2 == 3) {
            var0.set(1, "jalandao:dao_lantern");
         } else if (var1 == 12 && var2 == 6) {
            var0.set(1, "jalandao:dao_chest");
         } else if (var2 != 11 || var1 != 3 && var1 != 11) {
            if (var2 != 12 || var1 != 5 && var1 != 9) {
               if (var1 == 7 && var2 == 5) {
                  var0.set(1, "jalandao:carved_dao_stone");
               }
            } else {
               var0.set(1, "jalandao:scroll_shelf");
            }
         } else {
            var0.set(1, "jalandao:meditation_mat");
         }
      }

      var0.roof(0, 1, 15, 14, 5, "jalandao:jade_tile");
   }

   private static void shop(CityShape.Lot var0) {
      int var1 = var0.p;
      int var2 = var0.q;
      if (var2 == 2 && var1 > 1 && var1 < 14) {
         var0.set(0, "jalandao:dao_bricks");
         if (var1 == 5 || var1 == 10) {
            for (int var4 = 1; var4 <= 4; var4++) {
               var0.set(var4, "jalandao:crimson_pillar");
            }
         }

         if (var1 == 3 || var1 == 12) {
            var0.set(4, "jalandao:dao_lantern");
         }

         if (var1 == 3 || var1 == 12) {
            var0.set(5, "jalandao:crimson_planks");
         }
      } else if (shell(var0, 0, 4, false)) {
         if (var2 == 5 && var1 >= 4 && var1 <= 11) {
            var0.set(1, "jalandao:carved_dao_stone");
         } else if (var2 == 9 && var1 != 3) {
            for (int var3 = 1; var3 <= 4; var3++) {
               var0.set(var3, "jalandao:cloud_wall");
            }
         } else if (var2 == 12 && var1 >= 3 && var1 <= 12) {
            var0.set(1, "jalandao:scroll_shelf");
            var0.set(2, "jalandao:scroll_shelf");
         } else if (var2 == 10 && (var1 == 5 || var1 == 10)) {
            var0.set(1, "jalandao:dao_chest");
         }
      }

      var0.roof(0, 1, 15, 14, 5, "jalandao:crimson_tile");
   }

   private static void inn(CityShape.Lot var0) {
      int var1 = var0.p;
      int var2 = var0.q;
      boolean var3 = var1 == 2 && var2 >= 5 && var2 <= 8;
      if (shell(var0, 0, 4, true)) {
         if ((var1 == 5 || var1 == 10) && (var2 == 6 || var2 == 10)) {
            var0.set(1, "jalandao:carved_dao_stone");
         }

         if (var1 == 13 && (var2 == 3 || var2 == 12)) {
            var0.set(1, "jalandao:dao_lantern");
         }

         if (var1 == 2 && var2 >= 5 && var2 <= 8) {
            var0.set(var2 - 4, stairs(var0.north));
         }
      }

      if (var1 >= 1 && var1 <= 14 && var2 >= 2 && var2 <= 13) {
         if (var1 != 1 && var1 != 14 && var2 != 2 && var2 != 13) {
            if (var1 == 2 && var2 == 9) {
               var0.set(5, stairs(var0.north));
            } else if (!var3) {
               var0.set(5, "jalandao:crimson_planks");
            }

            boolean var6 = var1 == 7 && var2 != 5 && var2 != 11 || var2 == 8 && var1 != 2 && var1 != 4 && var1 != 11;
            if (var6) {
               for (int var7 = 6; var7 <= 9; var7++) {
                  var0.set(var7, "jalandao:cloud_wall");
               }
            } else if (var1 != 12 && var1 != 4 || var2 != 4 && var2 != 11) {
               if (var1 == 13 && (var2 == 3 || var2 == 12)) {
                  var0.set(6, "jalandao:dao_lantern");
               }
            } else {
               var0.set(6, "jalandao:meditation_mat");
            }
         } else {
            boolean var4 = (var1 == 1 || var1 == 14) && (var2 == 2 || var2 == 13) || (var2 == 2 || var2 == 13) && (var1 == 5 || var1 == 10);

            for (int var5 = 5; var5 <= 9; var5++) {
               if (var4) {
                  var0.set(var5, "jalandao:crimson_pillar");
               } else if (var5 != 7 || var1 % 3 != 0 && var2 % 3 != 0) {
                  var0.set(var5, var5 == 5 ? "jalandao:crimson_planks" : "jalandao:cloud_wall");
               }
            }
         }
      }

      var0.roof(0, 1, 15, 14, 10, "jalandao:jade_tile");
   }

   private static String stairs(boolean var0) {
      return "jalandao:crimson_tile_stairs[facing=" + (var0 ? "north" : "south") + "]";
   }

   private static void garden(CityShape.Lot var0) {
      int var1 = var0.p;
      int var2 = var0.q;
      var0.set(0, "jalandao:spirit_soil");
      if (var1 >= 3 && var1 <= 9 && var2 >= 3 && var2 <= 9) {
         var0.set(0, var1 != 3 && var1 != 9 && var2 != 3 && var2 != 9 ? "minecraft:water" : "jalandao:jade_slate");
      }

      int var3 = Math.abs(var1 - 12);
      int var4 = Math.abs(var2 - 12);
      if (var3 + var4 <= 3) {
         if (var3 + var4 <= 2) {
            var0.set(5, "jalandao:spirit_leaves[persistent=true]");
         }

         var0.set(4, "jalandao:spirit_leaves[persistent=true]");
      }

      if (var3 == 0 && var4 == 0) {
         for (int var5 = 1; var5 <= 4; var5++) {
            var0.set(var5, "jalandao:blossom_trunk");
         }
      }
   }

   private static void palace(MapPlan.Settlement var0, int var1, int var2, int var3, int var4, int var5, int var6, CityShape.Out var7) {
      if (var1 >= 0 && var1 < var3 && var2 >= 0 && var2 < var4) {
         int var19 = var0.kind() == MapPlan.Kind.CAPITAL ? 10 : (var0.kind() == MapPlan.Kind.VILLAGE ? 4 : 7);
         int var20 = var3 / 4;
         int var10 = var4 * 2 / 3;
         boolean var11 = var1 == 0 || var1 == var3 - 1 || var2 == 0 || var2 == var4 - 1;
         var7.set(0, var11 ? "jalandao:carved_dao_stone" : "jalandao:crimson_planks");
         boolean var12 = !var11 && (var1 == var20 || var1 == var3 - 1 - var20) && (var2 <= var4 / 4 || var2 >= var4 / 4 + 4)
            || !var11 && var2 == var10 && var1 > var20 && var1 < var3 - 1 - var20 && Math.abs(var1 - var3 / 2) > 2;
         if (!var11 && !var12) {
            if (var1 > var20 && var1 < var3 - 1 - var20 && (var1 - var20) % 7 == 3 && var2 % 7 == 4 && var2 < var10) {
               for (int var21 = 1; var21 <= var19; var21++) {
                  var7.set(var21, var21 == var19 ? "jalandao:dao_lantern" : "jalandao:crimson_pillar");
               }
            } else if (var2 == var10 + (var4 - var10) / 2 && var1 == var3 / 2) {
               var7.set(1, "jalandao:gilded_plaque");
               var7.set(2, "jalandao:gilded_plaque");
            } else if (var2 == var4 - 2 && var1 > var20 && var1 < var3 - 1 - var20) {
               var7.set(1, "jalandao:scroll_shelf");
               var7.set(2, "jalandao:scroll_shelf");
            } else if ((var1 < var20 || var1 > var3 - 1 - var20) && var1 % 5 == 2 && var2 % 6 == 3) {
               var7.set(1, var2 > var4 / 2 ? "jalandao:dao_chest" : "jalandao:meditation_mat");
            } else if ((var1 == 2 || var1 == var3 - 3) && var2 % 8 == 2) {
               var7.set(1, "jalandao:dao_lantern");
            }
         } else {
            for (int var13 = 1; var13 <= var19; var13++) {
               if (var2 != 0 || Math.abs(var1 - var3 / 2) > 2 || var13 > 4) {
                  boolean var14 = (var2 == 0 || var2 == var4 - 1) && var1 % 6 == 0 || (var1 == 0 || var1 == var3 - 1) && var2 % 6 == 0;
                  if (var11 && var14) {
                     var7.set(var13, var13 == 1 ? "jalandao:carved_dao_stone" : "jalandao:crimson_pillar");
                  } else if (var11 && var2 == 0 && var13 == var19) {
                     var7.set(var13, Math.abs(var1 - var3 / 2) <= 3 ? "jalandao:gilded_plaque" : "jalandao:crimson_planks");
                  } else if (!var11 || var13 != 3 || (var1 + var2) % 3 != 0) {
                     var7.set(var13, "jalandao:cloud_wall");
                  }
               }
            }
         }

         if (var2 == 4 && Math.abs(var1 - var3 / 2) == 5) {
            var7.npc(1, "penjaga");
         }

         if (var2 == var10 + 2 && var1 == var3 / 2 && var0.kind() != MapPlan.Kind.VILLAGE) {
            var7.npc(1, "tetua");
         }

         int var22 = Math.min(var1, var3 - 1 - var1);
         int var23 = Math.min(var2, var4 - 1 - var2);
         int var15 = Math.min(Math.min(var22, var23) / 2, 6);
         var7.set(var19 + 1 + var15, "jalandao:jade_tile");
         if (var15 > 0 && Math.min(var22, var23) % 2 == 0) {
            var7.set(var19 + var15, "jalandao:jade_tile");
         }

         if (var22 == 0 && var23 == 0) {
            var7.set(var19 + 2, "jalandao:jade_tile");
            var7.set(var19 + 3, "jalandao:gilded_plaque");
         }

         int var16 = Math.min(var3 / 4 - Math.abs(var1 - var3 / 2), var4 / 4 - Math.abs(var2 - var4 / 2));
         if (var0.kind() != MapPlan.Kind.VILLAGE && var16 >= 0) {
            int var17 = var19 + 8;
            if (var16 == 1) {
               for (int var18 = var17; var18 <= var17 + 2; var18++) {
                  if (var1 % 5 != 0 && var2 % 5 != 0) {
                     if (var18 != var17 + 1 || (var1 + var2) % 3 == 0) {
                        var7.set(var18, "jalandao:cloud_wall");
                     }
                  } else {
                     var7.set(var18, "jalandao:crimson_pillar");
                  }
               }
            }

            int var24 = var17 + 3 + Math.min(var16 / 2, 3);
            var7.set(var24, var16 == 0 ? "jalandao:crimson_tile_slab" : "jalandao:crimson_tile");
            if (var2 == var4 / 2 && Math.abs(var1 - var3 / 2) <= var3 / 7) {
               var7.set(var24 + 1, var1 % 5 == 0 ? "jalandao:gilded_plaque" : "jalandao:crimson_tile_slab");
            }
         }
      } else {
         var7.set(0, var5 % 6 != 0 && var6 % 6 != 0 ? "jalandao:courtyard_stone" : "jalandao:polished_dao_stone");
         if (var0.kind() != MapPlan.Kind.VILLAGE && var2 >= -4 && var2 <= -1 && Math.abs(var1 - var3 / 2) <= 7) {
            int var8 = Math.abs(var1 - var3 / 2);
            if (var8 == 6 && (var2 == -4 || var2 == -1)) {
               for (int var9 = 1; var9 <= 6; var9++) {
                  var7.set(var9, var9 == 1 ? "jalandao:carved_dao_stone" : "jalandao:crimson_pillar");
               }
            }

            var7.set(7, "jalandao:crimson_tile_stairs[facing=south]");
            if (var2 >= -3 && var8 <= 6) {
               var7.set(8 + (var2 + 3) / 2, "jalandao:crimson_tile");
            }

            if (var2 == -4 && (var8 == 0 || var8 == 7)) {
               var7.set(8, "jalandao:gilded_plaque");
            }
         }
      }
   }

   private static record Lot(int p, int q, boolean west, boolean north, CityShape.Out out) {
      void set(int var1, String var2) {
         this.out.set(var1, var2);
      }

      void roof(int var1, int var2, int var3, int var4, int var5, String var6) {
         if (this.p >= var1 && this.p <= var3 && this.q >= var2 && this.q <= var4) {
            int var7 = Math.min(this.p - var1, var3 - this.p);
            int var8 = Math.min(this.q - var2, var4 - this.q);
            int var9 = Math.min(Math.min(var7, var8), 4);
            if (var9 == 4) {
               this.out.set(var5 + 4, var6);
               if (Math.abs(this.q - (var2 + var4) / 2) <= 1) {
                  this.out.set(var5 + 5, this.p != var1 + 4 && this.p != var3 - 4 ? var6 + "_slab" : "jalandao:gilded_plaque");
               }
            } else if (var9 == 0 && var7 == var8) {
               this.out.set(var5, var6);
               this.out.set(var5 + 1, var6);
               this.out.set(var5 + 2, "jalandao:gilded_plaque");
            } else {
               if (var9 == 0 && Math.max(var7, var8) == 1) {
                  this.out.set(var5 + 1, var6 + "_slab");
               }

               String var10 = var8 <= var7
                  ? (this.q - var2 <= var4 - this.q != this.north ? "south" : "north")
                  : (this.p - var1 <= var3 - this.p != this.west ? "east" : "west");
               this.out.set(var5 + var9, var7 == var8 ? var6 : var6 + "_stairs[facing=" + var10 + "]");
            }
         }
      }
   }

   public interface Out {
      void set(int var1, String var2);

      default void npc(int var1, String var2) {
      }
   }
}
