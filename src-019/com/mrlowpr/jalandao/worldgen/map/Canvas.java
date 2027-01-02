package com.mrlowpr.jalandao.worldgen.map;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Canvas {
   public static final int WIDTH = 49;
   public static final int DEPTH = 65;
   public final Map<Canvas.Pos, String> blocks = new LinkedHashMap<>();
   public final Map<Canvas.Pos, String> loot = new LinkedHashMap<>();
   public final List<Canvas.Npc> npcs = new ArrayList<>();

   public void set(int var1, int var2, int var3, String var4) {
      if (var1 >= 0 && var1 < 49 && var3 >= 0 && var3 < 65 && var2 >= 0) {
         this.blocks.put(new Canvas.Pos(var1, var2, var3), var4.indexOf(58) < 0 ? "jalandao:" + var4 : var4);
      }
   }

   public void clear(int var1, int var2, int var3) {
      this.blocks.remove(new Canvas.Pos(var1, var2, var3));
   }

   public String get(int var1, int var2, int var3) {
      return this.blocks.get(new Canvas.Pos(var1, var2, var3));
   }

   public void fill(int var1, int var2, int var3, int var4, int var5, int var6, String var7) {
      for (int var8 = var1; var8 <= var4; var8++) {
         for (int var9 = var2; var9 <= var5; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
               this.set(var8, var9, var10, var7);
            }
         }
      }
   }

   public void chest(int var1, int var2, int var3, String var4) {
      this.set(var1, var2, var3, "dao_chest");
      this.loot.put(new Canvas.Pos(var1, var2, var3), var4);
   }

   public void npc(int var1, int var2, int var3, String var4) {
      this.clear(var1, var2, var3);
      this.clear(var1, var2 + 1, var3);
      this.npcs.add(new Canvas.Npc(new Canvas.Pos(var1, var2, var3), var4));
   }

   public void lamp(int var1, int var2, int var3, Canvas.Style var4) {
      this.set(var1, var2 + 1, var3, var4.pillar);
      this.set(var1, var2 + 2, var3, var4.pillar);
      this.set(var1, var2 + 3, var3, var4.lamp);
   }

   public void tree(int var1, int var2, int var3) {
      for (int var4 = 1; var4 <= 4; var4++) {
         this.set(var1, var2 + var4, var3, "blossom_trunk");
      }

      for (int var7 = -2; var7 <= 2; var7++) {
         for (int var5 = -2; var5 <= 2; var5++) {
            int var6 = Math.abs(var7) + Math.abs(var5);
            if (var6 <= 3) {
               this.set(var1 + var7, var2 + 4, var3 + var5, "spirit_leaves[persistent=true]");
            }

            if (var6 <= 2) {
               this.set(var1 + var7, var2 + 5, var3 + var5, "spirit_leaves[persistent=true]");
            }
         }
      }
   }

   public void bamboo(int var1, int var2, int var3, int var4) {
      for (int var5 = 1; var5 <= var4; var5++) {
         this.set(var1, var2 + var5, var3, "bamboo_pillar");
      }

      this.set(var1, var2 + var4 + 1, var3, "spirit_leaves[persistent=true]");
   }

   public void pond(int var1, int var2, int var3, int var4, int var5, String var6) {
      for (int var7 = var1; var7 <= var3; var7++) {
         for (int var8 = var2; var8 <= var4; var8++) {
            boolean var9 = var7 == var1 || var7 == var3 || var8 == var2 || var8 == var4;
            this.set(var7, var5, var8, var9 ? var6 : "minecraft:water");
         }
      }
   }

   public void terrace(int var1, int var2, int var3, int var4, int var5, int var6, String var7, String var8) {
      this.fill(var1, var5 + 1, var2, var3, var5 + var6, var4, var7);
      this.fill(var1, var5 + var6, var2, var3, var5 + var6, var4, var8);
      int var9 = (var1 + var3) / 2;

      for (int var10 = 0; var10 < var6; var10++) {
         int var11 = var4 + var6 - var10;

         for (int var12 = var9 - 2; var12 <= var9 + 2; var12++) {
            this.fill(var12, var5 + 1, var11, var12, var5 + var10, var11, var7);
            this.set(var12, var5 + var10 + 1, var11, "dao_brick_stairs[facing=north]");
         }
      }
   }

   public void roof(int var1, int var2, int var3, int var4, int var5, int var6, Canvas.Style var7) {
      for (int var8 = 0; var8 < var6; var8++) {
         int var9 = var1 + var8;
         int var10 = var3 - var8;
         int var11 = var2 + var8;
         int var12 = var4 - var8;
         if (var9 > var10 || var11 > var12) {
            return;
         }

         boolean var13 = var8 == var6 - 1;

         for (int var14 = var9; var14 <= var10; var14++) {
            for (int var15 = var11; var15 <= var12; var15++) {
               boolean var16 = var14 == var9 || var14 == var10;
               boolean var17 = var15 == var11 || var15 == var12;
               if (!var13 && (!var16 || !var17)) {
                  if (var17) {
                     this.set(var14, var5 + var8, var15, var7.stairs(var15 == var11 ? "south" : "north"));
                  } else if (var16) {
                     this.set(var14, var5 + var8, var15, var7.stairs(var14 == var9 ? "east" : "west"));
                  }
               } else {
                  this.set(var14, var5 + var8, var15, var7.tile());
               }
            }
         }
      }

      this.eaveTips(var1, var2, var3, var4, var5, var7);
      if (var6 >= 3 && var3 - var1 >= 9 && var4 - var2 >= 7) {
         int var18 = var5 + var6;
         int var19 = (var1 + var3) / 2;
         int var20 = (var2 + var4) / 2;
         if (var3 - var1 >= var4 - var2) {
            for (int var21 = var1 + var6; var21 <= var3 - var6; var21++) {
               this.set(var21, var18, var20, var21 != var19 && var21 != var1 + var6 && var21 != var3 - var6 ? var7.slab() : "gilded_plaque");
            }
         } else {
            for (int var22 = var2 + var6; var22 <= var4 - var6; var22++) {
               this.set(var19, var18, var22, var22 != var20 && var22 != var2 + var6 && var22 != var4 - var6 ? var7.slab() : "gilded_plaque");
            }
         }
      }
   }

   private void eaveTips(int var1, int var2, int var3, int var4, int var5, Canvas.Style var6) {
      for (int var10 : new int[]{var1, var3}) {
         for (int var14 : new int[]{var2, var4}) {
            this.set(var10, var5, var14, var6.tile());
            this.set(var10, var5 + 1, var14, var6.tile());
            this.set(var10, var5 + 2, var14, "gilded_plaque");
            if (var3 - var1 >= 4 && var4 - var2 >= 4) {
               this.set(var10 + (var10 == var1 ? 1 : -1), var5 + 1, var14, var6.slab());
               this.set(var10, var5 + 1, var14 + (var14 == var2 ? 1 : -1), var6.slab());
            }
         }
      }
   }

   public void gable(int var1, int var2, int var3, int var4, int var5, Canvas.Style var6) {
      for (int var7 = 0; var2 + var7 <= var4 - var7; var7++) {
         int var8 = var2 + var7;
         int var9 = var4 - var7;

         for (int var10 = var1; var10 <= var3; var10++) {
            if (var8 == var9) {
               this.set(var10, var5 + var7, var8, var6.tile());
            } else {
               this.set(var10, var5 + var7, var8, var6.stairs("south"));
               this.set(var10, var5 + var7, var9, var6.stairs("north"));
            }
         }

         for (int var11 = var8 + 1; var11 < var9; var11++) {
            this.set(var1 + 1, var5 + var7, var11, var6.wall);
            this.set(var3 - 1, var5 + var7, var11, var6.wall);
         }
      }
   }

   public static boolean inside(int var0, int var1, int var2, int var3) {
      int var4 = Math.abs(var0);
      int var5 = Math.abs(var1);

      return switch (var3) {
         case 0 -> var0 * var0 + var1 * var1 <= var2 * var2 + var2;
         case 6 -> var5 <= var2 && var4 + var5 / 2 <= var2;
         case 8 -> var4 <= var2 && var5 <= var2 && var4 + var5 <= var2 + var2 / 2;
         default -> var4 <= var2 && var5 <= var2;
      };
   }

   public void disc(int var1, int var2, int var3, int var4, int var5, String var6) {
      for (int var7 = -var4; var7 <= var4; var7++) {
         for (int var8 = -var4; var8 <= var4; var8++) {
            if (inside(var7, var8, var4, var5)) {
               this.set(var1 + var7, var2, var3 + var8, var6);
            }
         }
      }
   }

   public void dome(int var1, int var2, int var3, int var4, int var5, Canvas.Style var6) {
      for (int var7 = 0; var4 - var7 * 2 >= 0; var7++) {
         this.disc(var1, var2 + var7, var3, var4 - var7 * 2, var5, var6.tile());
      }

      this.set(var1, var2 + var4 / 2 + 1, var3, var6.lamp);
   }

   public void house(int var1, int var2, int var3, int var4, int var5, int var6, char var7, Canvas.Style var8, Canvas.Room... var9) {
      Canvas.Frame var10 = new Canvas.Frame(var1, var2, var3, var4, var7);
      int var11 = var10.width();
      int var12 = var10.depth();
      byte var13 = 5;

      for (int var14 = 0; var14 < var6; var14++) {
         int var15 = var5 + var14 * var13;
         int var16 = var12 / 2 + 1;

         for (int var17 = 0; var17 < var11; var17++) {
            for (int var18 = 0; var18 < var12; var18++) {
               int var19 = var10.x(var17, var18);
               int var20 = var10.z(var17, var18);
               boolean var21 = var17 == 0 || var18 == 0 || var17 == var11 - 1 || var18 == var12 - 1;
               this.set(var19, var15, var20, var21 ? var8.base : var8.floor);

               for (int var22 = 1; var22 < var13; var22++) {
                  this.clear(var19, var15 + var22, var20);
               }

               if (var21) {
                  boolean var41 = (var17 == 0 || var17 == var11 - 1) && (var18 == 0 || var18 == var12 - 1 || var18 == var16)
                     || (var18 == 0 || var18 == var12 - 1) && var17 % 5 == 0;
                  boolean var23 = var14 == 0 && var18 == 0 && Math.abs(var17 - var11 / 2) <= 1;

                  for (int var24 = 1; var24 < var13; var24++) {
                     if (!var23 || var24 > 3) {
                        if (var41) {
                           this.set(var19, var15 + var24, var20, var24 == 1 ? var8.base : var8.pillar);
                        } else if (var18 == 0 && var24 == 4) {
                           this.set(var19, var15 + var24, var20, var23 ? "gilded_plaque" : var8.pillar);
                        } else if (var24 != 2 || (var17 + var18) % 3 != 1) {
                           this.set(var19, var15 + var24, var20, var8.wall);
                        }
                     }
                  }
               }
            }
         }

         for (int var31 = 1; var31 < var11 - 1; var31++) {
            for (int var36 = 1; var36 < var13; var36++) {
               boolean var39 = var36 <= 3 && (var31 == var11 / 4 + 1 || var31 == var11 - 2 - var11 / 4);
               if (!var39) {
                  this.set(var10.x(var31, var16), var15 + var36, var10.z(var31, var16), var8.wall);
               }
            }
         }

         for (int var32 = var16 + 1; var32 < var12 - 1; var32++) {
            for (int var37 = 1; var37 < var13; var37++) {
               this.set(var10.x(var11 / 2, var32), var15 + var37, var10.z(var11 / 2, var32), var8.wall);
            }
         }

         this.furnish(var10, 2, 2, var11 - 3, var16 - 2, var15, room(var9, var14 * 3), var8);
         this.furnish(var10, 1, var16 + 1, var11 / 2 - 1, var12 - 2, var15, room(var9, var14 * 3 + 1), var8);
         this.furnish(var10, var11 / 2 + 1, var16 + 1, var11 - 2, var12 - 2, var15, room(var9, var14 * 3 + 2), var8);
      }

      for (int var25 = 0; var25 + 1 < var6; var25++) {
         int var27 = var5 + var25 * var13;

         for (int var29 = 1; var29 <= var13; var29++) {
            int var33 = var10.x(1, var29);
            int var38 = var10.z(1, var29);

            for (int var40 = var29 + 1; var40 <= var29 + 3; var40++) {
               this.clear(var33, var27 + var40, var38);
            }

            this.set(var33, var27 + var29, var38, var8.stairs(var10.inward()));
         }
      }

      int var26 = var5 + var6 * var13;

      for (int var28 = 1; var28 < var6; var28++) {
         int var30 = var5 + var28 * var13;

         for (int var34 = var1 - 1; var34 <= var3 + 1; var34++) {
            this.set(var34, var30, var2 - 1, var8.stairs("south"));
            this.set(var34, var30, var4 + 1, var8.stairs("north"));
         }

         for (int var35 = var2; var35 <= var4; var35++) {
            this.set(var1 - 1, var30, var35, var8.stairs("east"));
            this.set(var3 + 1, var30, var35, var8.stairs("west"));
         }
      }

      this.roof(var1 - 1, var2 - 1, var3 + 1, var4 + 1, var26, Math.min(5, Math.min(var3 - var1, var4 - var2) / 2 + 2), var8);
   }

   private static Canvas.Room room(Canvas.Room[] var0, int var1) {
      return var0[var1 % var0.length];
   }

   private void furnish(Canvas.Frame var1, int var2, int var3, int var4, int var5, int var6, Canvas.Room var7, Canvas.Style var8) {
      if (var4 >= var2 && var5 >= var3) {
         int var9 = (var2 + var4) / 2;

         for (int var10 = var2; var10 <= var4; var10++) {
            for (int var11 = var3; var11 <= var5; var11++) {
               int var12 = var1.x(var10, var11);
               int var13 = var1.z(var10, var11);
               boolean var14 = var11 == var5;
               boolean var15 = var10 == var2 || var10 == var4;
               boolean var16 = var15 && (var11 == var3 || var14);

               String var17 = switch (var7) {
                  case HALL -> var16
                  ? var8.lamp
                  : (var14 && var10 == var9 ? "gilded_plaque" : ((var10 - var2) % 3 == 1 && (var11 - var3) % 3 == 1 ? "meditation_mat" : null));
                  case STUDY -> var14
                  ? "scroll_shelf"
                  : (var15 && var11 % 2 == 0 ? "scroll_shelf" : (var10 == var9 && var11 == (var3 + var5) / 2 ? "carved_dao_stone" : null));
                  case BEDS -> var15 && (var11 - var3) % 2 == 0 ? "meditation_mat" : (var14 && var10 == var9 ? var8.lamp : null);
                  case ALCHEMY -> var14 && (var10 - var2) % 2 == 0 ? "alchemy_furnace" : (var16 ? var8.lamp : null);
                  case ARMORY -> var15 && var11 % 2 == 0 ? "crimson_fence" : (var14 && var10 % 2 == 0 ? "crimson_fence" : null);
                  case SHRINE -> var14 && Math.abs(var10 - var9) <= 1
                  ? "gilded_plaque"
                  : (var16 ? "spirit_crystal" : (var10 == var9 && var11 == var5 - 2 ? "meditation_mat" : null));
                  case KITCHEN -> var14
                  ? (var10 % 2 == 0 ? "alchemy_furnace" : "crimson_planks")
                  : (var10 == var9 && var11 % 2 == 0 ? "carved_dao_stone" : null);
                  case TREASURE -> var16 ? "spirit_crystal" : null;
               };
               if (var17 != null) {
                  this.set(var12, var6 + 1, var13, var17);
               }
            }
         }

         if (var7 == Canvas.Room.ALCHEMY) {
            for (int var18 = var2; var18 <= var4; var18++) {
               for (int var19 = var3; var19 <= var5; var19++) {
                  this.set(var1.x(var18, var19), var6, var1.z(var18, var19), "alchemy_floor");
               }
            }
         }

         if (var7 == Canvas.Room.TREASURE) {
            this.chest(var1.x(var9, var5), var6 + 1, var1.z(var9, var5), "sekte_pusaka");
         } else if (var7 == Canvas.Room.BEDS || var7 == Canvas.Room.ARMORY) {
            this.chest(var1.x(var9, var5), var6 + 1, var1.z(var9, var5), "sekte");
         }
      }
   }

   public void tower(int var1, int var2, int var3, int var4, int var5, int var6, Canvas.Style var7, Canvas.Room... var8) {
      byte var9 = 5;

      for (int var10 = 0; var10 < var5; var10++) {
         int var11 = var4 + var10 * var9;

         for (int var12 = -var3; var12 <= var3; var12++) {
            for (int var13 = -var3; var13 <= var3; var13++) {
               if (inside(var12, var13, var3, var6)) {
                  boolean var14 = !inside(var12 + 1, var13, var3, var6)
                     || !inside(var12 - 1, var13, var3, var6)
                     || !inside(var12, var13 + 1, var3, var6)
                     || !inside(var12, var13 - 1, var3, var6);
                  this.set(var1 + var12, var11, var2 + var13, var14 ? var7.base : var7.floor);

                  for (int var15 = 1; var15 < var9; var15++) {
                     this.clear(var1 + var12, var11 + var15, var2 + var13);
                     if (var14) {
                        if ((var10 != 0 || var13 <= 0 || Math.abs(var12) > 1 || var15 > 3) && (var15 != 2 || Math.floorMod(var12 + var13, 3) != 0)) {
                           this.set(var1 + var12, var11 + var15, var2 + var13, Math.abs(var12) == Math.abs(var13) ? var7.pillar : var7.wall);
                        }
                     } else if (var13 == -1 && (var15 > 3 || Math.abs(var12) > 1)) {
                        this.set(var1 + var12, var11 + var15, var2 + var13, var7.wall);
                     }
                  }
               }
            }
         }

         this.disc(var1, var11 + var9, var2, var3 + 1, var6, var7.tile());
         Canvas.Room var18 = room(var8, var10);
         int var20 = -var3 + 2;

         this.set(var1, var11 + 1, var2 + var20, switch (var18) {
            case HALL, BEDS -> "meditation_mat";
            case STUDY -> "scroll_shelf";
            case ALCHEMY, KITCHEN -> "alchemy_furnace";
            case ARMORY -> "crimson_fence";
            default -> "gilded_plaque";
         });
         this.set(var1 - 1, var11 + 1, var2 + var20, var18 == Canvas.Room.STUDY ? "scroll_shelf" : var7.lamp);
         this.set(var1 + 1, var11 + 1, var2 + var20, var18 == Canvas.Room.STUDY ? "scroll_shelf" : var7.lamp);
         if (var18 == Canvas.Room.TREASURE) {
            this.chest(var1 + 2, var11 + 1, var2 - 2, "sekte_pusaka");
         }

         this.set(var1, var11 + 1, var2 + 2, "meditation_mat");
      }

      for (int var16 = 0; var16 + 1 < var5; var16++) {
         int var17 = var4 + var16 * var9;
         int var19 = var1 + (var16 % 2 == 0 ? var3 - 2 : -(var3 - 2));

         for (int var21 = 1; var21 <= var9; var21++) {
            int var22 = var2 - 1 + Math.min(var3 - 1, var9) - var21 + 1;

            for (int var23 = var21 + 1; var23 <= var21 + 3; var23++) {
               this.clear(var19, var17 + var23, var22);
            }

            this.set(var19, var17 + var21, var22, var7.stairs("north"));
         }
      }

      this.dome(var1, var4 + var5 * var9 + 1, var2, var3, var6, var7);
   }

   private static record Frame(int x1, int z1, int x2, int z2, char door) {
      int width() {
         return this.door != 83 && this.door != 78 ? this.z2 - this.z1 + 1 : this.x2 - this.x1 + 1;
      }

      int depth() {
         return this.door != 83 && this.door != 78 ? this.x2 - this.x1 + 1 : this.z2 - this.z1 + 1;
      }

      int x(int var1, int var2) {
         return switch (this.door) {
            case 'E' -> this.x2 - var2;
            case 'N', 'S' -> this.x1 + var1;
            default -> this.x1 + var2;
         };
      }

      int z(int var1, int var2) {
         return switch (this.door) {
            case 'N' -> this.z1 + var2;
            case 'S' -> this.z2 - var2;
            default -> this.z1 + var1;
         };
      }

      String inward() {
         return switch (this.door) {
            case 'E' -> "west";
            case 'N' -> "south";
            case 'S' -> "north";
            default -> "east";
         };
      }
   }

   public static record Npc(Canvas.Pos pos, String kind) {
   }

   public static record Pos(int x, int y, int z) {
   }

   public static enum Room {
      HALL,
      STUDY,
      BEDS,
      ALCHEMY,
      ARMORY,
      SHRINE,
      KITCHEN,
      TREASURE;
   }

   public static record Style(String floor, String wall, String pillar, String roof, String base, String lamp) {
      public String tile() {
         return "jalandao:" + this.roof + "_tile";
      }

      public String stairs(String var1) {
         return this.tile() + "_stairs[facing=" + var1 + "]";
      }

      public String slab() {
         return this.tile() + "_slab";
      }
   }
}
