package com.mrlowpr.jalandao.worldgen.map;

public final class SectShape {
   private static final Canvas.Style JADE = style("crimson_planks", "cloud_wall", "crimson_pillar", "jade", "dao_bricks", "dao_lantern");
   private static final Canvas.Style RED = style("crimson_planks", "cloud_wall", "crimson_pillar", "crimson", "dao_bricks", "dao_lantern");
   private static final Canvas.Style GOLD = style("crimson_planks", "sun_bricks", "crimson_pillar", "sun", "carved_dao_stone", "dao_lantern");
   private static final Canvas.Style NIGHT = style("polished_dao_stone", "night_bricks", "pine_pillar", "night", "night_stone", "soul_dao_lantern");
   private static final Canvas.Style DEMON = style("seal_obsidian", "night_bricks", "crimson_pillar", "crimson", "night_stone", "soul_dao_lantern");
   private static final Canvas.Style BLOSSOM = style("blossom_planks", "cloud_wall", "blossom_pillar", "blossom", "jade_slate", "dao_lantern");
   private static final Canvas.Style SCHOLAR = style("pine_planks", "cloud_wall", "pine_pillar", "jade", "polished_dao_stone", "dao_lantern");
   private static final Canvas.Style FROST = style("pine_planks", "jade_slate", "pine_pillar", "night", "polished_dao_stone", "soul_dao_lantern");
   private static final Canvas.Style MARSH = style("bamboo_floor", "marsh_bricks", "mangrove_pillar", "marsh", "marsh_bricks", "dao_lantern");
   private static final Canvas.Style HUT = style("bamboo_floor", "bamboo_weave", "bamboo_pillar", "marsh", "marsh_earth", "dao_lantern");

   private SectShape() {
   }

   private static Canvas.Style style(String var0, String var1, String var2, String var3, String var4, String var5) {
      return new Canvas.Style("jalandao:" + var0, "jalandao:" + var1, "jalandao:" + var2, var3, "jalandao:" + var4, "jalandao:" + var5);
   }

   public static Canvas build(String var0) {
      Canvas var1 = new Canvas();
      switch (var0) {
         case "Mount Hua Sect":
            mountHua(var1, BLOSSOM);
            break;
         case "Wudang Sect":
            wudang(var1, SCHOLAR);
            break;
         case "Shaolin Temple":
            shaolin(var1, GOLD);
            break;
         case "Beggar Sect":
            beggar(var1, HUT);
            break;
         case "High Heaven Pavilion":
            highHeaven(var1, JADE);
            break;
         case "Taiyi Sect":
            taiyi(var1, JADE);
            break;
         case "Sword God Sect":
            swordGod(var1, RED);
            break;
         case "Northern Heavenly Sword Sect":
            fortress(var1, FROST);
            break;
         case "Heaven Mystic Sect":
            mystic(var1, NIGHT);
            break;
         case "Heavenly Demon Sect":
            demon(var1, DEMON);
            break;
         case "Tang Clan":
            tang(var1, MARSH);
            break;
         case "Kunlun Sect":
            kunlun(var1, FROST);
            break;
         case "Misty Cloud Sect":
            mistyCloud(var1, BLOSSOM);
            break;
         case "Gusu Lan Sect":
            gusu(var1, SCHOLAR);
            break;
         case "Serene Cloud Pavilion":
            highHeaven(var1, BLOSSOM);
            break;
         case "Spring Willow Sect":
            mistyCloud(var1, SCHOLAR);
            break;
         case "Clear Pond Academy":
            gusu(var1, JADE);
            break;
         case "Snow Pine Temple":
            shaolin(var1, FROST);
            break;
         case "Glacier Sword Sect":
            swordGod(var1, FROST);
            break;
         case "Emerald Serpent Hall":
            tang(var1, JADE);
            break;
         case "Southern Flame Sect":
            demon(var1, GOLD);
            break;
         case "Mist Marsh Temple":
            wudang(var1, MARSH);
            break;
         case "Wild Beast Fortress":
            fortress(var1, HUT);
            break;
         case "Jungle Shadow Sect":
            beggar(var1, MARSH);
            break;
         case "Sand Buddha Temple":
            shaolin(var1, RED);
            break;
         case "Crimson Dune Fortress":
            fortress(var1, GOLD);
            break;
         case "Tide Listening Temple":
            taiyi(var1, SCHOLAR);
            break;
         default:
            mountHua(var1, RED);
      }

      return var1;
   }

   private static void ground(Canvas var0, String var1) {
      var0.fill(0, 0, 0, 48, 0, 64, var1);
   }

   private static void walls(Canvas var0, String var1, String var2, int var3) {
      for (int var4 = 0; var4 < 49; var4++) {
         for (int var5 = 0; var5 < 65; var5++) {
            if (var4 == 0 || var4 == 48 || var5 == 0 || var5 == 64) {
               var0.fill(var4, 1, var5, var4, var3, var5, var1);
               var0.set(var4, var3 + 1, var5, var2);
            }
         }
      }
   }

   private static void gate(Canvas var0, Canvas.Style var1) {
      for (int var2 = 20; var2 <= 28; var2++) {
         for (int var3 = 1; var3 <= 8; var3++) {
            var0.clear(var2, var3, 64);
         }
      }

      for (int var5 : new int[]{18, 20, 28, 30}) {
         for (int var9 : new int[]{60, 64}) {
            var0.set(var5, 1, var9, "carved_dao_stone");
            var0.fill(var5, 2, var9, var5, 7, var9, var1.pillar());
            var0.set(var5, 7, var9 - 1, var1.pillar());
            var0.set(var5, 6, var9 - 1, var1.lamp() + "[hanging=true]");
         }
      }

      for (int var18 : new int[]{60, 64}) {
         var0.fill(18, 7, var18, 30, 7, var18, var1.pillar());
      }

      var0.fill(22, 7, 64, 26, 7, 64, "gilded_plaque");

      for (int var19 : new int[]{19, 29}) {
         var0.fill(var19, 7, 60, var19, 7, 64, var1.pillar());
      }

      var0.roof(16, 59, 32, 64, 8, 3, var1);
      var0.roof(20, 60, 28, 64, 12, 2, var1);
      var0.set(24, 14, 62, "gilded_plaque");
      var0.fill(22, 0, 52, 26, 0, 64, "polished_dao_stone");
      var0.npc(21, 1, 61, "penjaga");
      var0.npc(27, 1, 61, "penjaga");
      var0.set(18, 1, 61, "quest_board");
   }

   private static void seal(Canvas var0, int var1, int var2, int var3) {
      var0.fill(var1 - 1, var2, var3 - 1, var1 + 1, var2, var3 + 1, "carved_dao_stone");
      var0.set(var1, var2 + 1, var3, "seal_demon[dormant=false]");
   }

   private static void people(Canvas var0, int var1, int var2, int var3) {
      var0.npc(var2 - 2, var1, var3, "tetua");
      var0.npc(var2 + 2, var1, var3, "ketua_sekte");
      var0.set(var2, var1, var3, "spirit_vein_core");
   }

   private static void disciples(Canvas var0, int... var1) {
      String[] var2 = new String[]{"murid_luar", "murid_luar", "murid_dalam", "murid_dalam", "tabib"};

      for (byte var3 = 0; var3 + 1 < var1.length; var3 += 2) {
         var0.npc(var1[var3], 1, var1[var3 + 1], var2[var3 / 2 % var2.length]);
      }
   }

   private static void mountHua(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      var0.terrace(3, 3, 45, 38, 0, 4, "foundation_stone", "courtyard_stone");
      var0.terrace(8, 4, 40, 24, 4, 4, "foundation_stone", "courtyard_stone");
      var0.terrace(15, 4, 33, 13, 8, 3, "foundation_stone", "courtyard_stone");
      var0.house(
         17,
         5,
         31,
         12,
         11,
         2,
         'S',
         var1,
         Canvas.Room.SHRINE,
         Canvas.Room.ARMORY,
         Canvas.Room.TREASURE,
         Canvas.Room.STUDY,
         Canvas.Room.STUDY,
         Canvas.Room.TREASURE
      );
      var0.house(9, 13, 17, 21, 8, 1, 'E', var1, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.ALCHEMY);
      var0.house(31, 13, 39, 21, 8, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      var0.house(5, 25, 14, 35, 4, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(34, 25, 43, 35, 4, 1, 'W', var1, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.BEDS);
      seal(var0, 24, 4, 31);
      people(var0, 9, 24, 20);

      for (int var5 : new int[]{4, 11, 37, 44}) {
         for (int var9 : new int[]{45, 55}) {
            var0.tree(var5, 0, var9);
         }
      }

      var0.tree(12, 4, 37);
      var0.tree(36, 4, 37);
      var0.pond(30, 48, 40, 56, 0, "jade_slate");
      gate(var0, var1);
      disciples(var0, 18, 48, 29, 50, 15, 57, 33, 59, 20, 55);
   }

   private static void wudang(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      walls(var0, var1.wall(), "jade_tile_slab", 3);

      for (int var2 = -13; var2 <= 13; var2++) {
         for (int var3 = -13; var3 <= 13; var3++) {
            if (var2 * var2 + var3 * var3 <= 169) {
               boolean var4 = var2 < 0;
               if (var2 * var2 + (var3 + 6) * (var3 + 6) <= 42) {
                  var4 = true;
               }

               if (var2 * var2 + (var3 - 6) * (var3 - 6) <= 42) {
                  var4 = false;
               }

               if (var2 * var2 + (var3 + 6) * (var3 + 6) <= 3) {
                  var4 = false;
               }

               if (var2 * var2 + (var3 - 6) * (var3 - 6) <= 3) {
                  var4 = true;
               }

               var0.set(24 + var2, 0, 39 + var3, var4 ? "night_stone" : "cloud_wall");
            }
         }
      }

      seal(var0, 24, 0, 39);
      var0.terrace(12, 2, 36, 22, 0, 3, "dao_bricks", "courtyard_stone");
      var0.tower(24, 12, 9, 3, 2, 0, var1, Canvas.Room.SHRINE, Canvas.Room.TREASURE);
      var0.tower(7, 30, 5, 0, 1, 0, var1, Canvas.Room.ALCHEMY);
      var0.tower(41, 30, 5, 0, 1, 0, var1, Canvas.Room.STUDY);
      var0.house(3, 44, 13, 58, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(35, 44, 45, 58, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.ARMORY);
      people(var0, 4, 24, 20);
      var0.tree(5, 0, 8);
      var0.tree(43, 0, 8);
      gate(var0, var1);
      disciples(var0, 20, 39, 28, 39, 24, 30, 17, 55, 31, 55);
   }

   private static void shaolin(Canvas var0, Canvas.Style var1) {
      ground(var0, "courtyard_stone");
      walls(var0, "jalandao:crimson_planks", var1.tile(), 4);
      var0.tower(8, 55, 4, 0, 2, 4, var1, Canvas.Room.SHRINE, Canvas.Room.STUDY);
      var0.tower(40, 55, 4, 0, 2, 4, var1, Canvas.Room.SHRINE, Canvas.Room.ARMORY);

      for (byte var2 = 15; var2 <= 33; var2 += 3) {
         if (Math.abs(var2 - 24) >= 4) {
            for (byte var3 = 40; var3 <= 49; var3 += 3) {
               var0.fill(var2, 1, var3, var2, 2, var3, "oak_pillar");
            }
         }
      }

      seal(var0, 24, 0, 44);
      var0.house(
         13, 23, 35, 36, 0, 2, 'S', var1, Canvas.Room.HALL, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.TREASURE
      );
      var0.house(2, 25, 10, 42, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(38, 25, 46, 42, 0, 1, 'W', var1, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      var0.tower(24, 10, 7, 0, 5, 8, var1, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.HALL, Canvas.Room.TREASURE);

      for (int var5 : new int[]{4, 9, 14, 34, 39, 44}) {
         for (int var9 : new int[]{5, 11, 17}) {
            var0.fill(var5 - 1, 1, var9 - 1, var5 + 1, 1, var9 + 1, "carved_dao_stone");
            var0.fill(var5, 2, var9, var5, 4, var9, "cloud_wall");
            var0.disc(var5, 5, var9, 1, 0, var1.tile());
            var0.set(var5, 6, var9, "spirit_crystal");
         }
      }

      people(var0, 1, 24, 32);
      gate(var0, var1);
      disciples(var0, 18, 44, 30, 44, 21, 48, 27, 48, 24, 53);
   }

   private static void beggar(Canvas var0, Canvas.Style var1) {
      ground(var0, "marsh_earth");

      for (byte var2 = 0; var2 < 49; var2 += 2) {
         var0.fill(var2, 1, 0, var2, 2 + var2 % 3, 0, "bamboo_pillar");
         var0.fill(var2, 1, 64, var2, 2 + var2 % 3, 64, "bamboo_pillar");
      }

      for (byte var6 = 0; var6 < 65; var6 += 2) {
         var0.fill(0, 1, var6, 0, 2 + var6 % 3, var6, "bamboo_pillar");
         var0.fill(48, 1, var6, 48, 2 + var6 % 3, var6, "bamboo_pillar");
      }

      int[][] var7 = new int[][]{
         {3, 4, 11, 12},
         {15, 2, 22, 9},
         {30, 5, 39, 13},
         {4, 18, 10, 26},
         {37, 19, 45, 29},
         {3, 33, 13, 42},
         {35, 36, 44, 44},
         {6, 49, 14, 58},
         {33, 50, 43, 59}
      };
      Canvas.Room[][] var3 = new Canvas.Room[][]{
         {Canvas.Room.BEDS},
         {Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS},
         {Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.STUDY},
         {Canvas.Room.BEDS},
         {Canvas.Room.HALL, Canvas.Room.ALCHEMY, Canvas.Room.BEDS}
      };

      for (int var4 = 0; var4 < var7.length; var4++) {
         int[] var5 = var7[var4];
         hut(var0, var5[0], var5[1], var5[2], var5[3], var1, var3[var4 % var3.length]);
      }

      for (byte var8 = 15; var8 <= 33; var8 += 6) {
         for (byte var9 = 22; var9 <= 34; var9 += 6) {
            var0.fill(var8, 1, var9, var8, 5, var9, "bamboo_pillar");
         }
      }

      var0.fill(15, 0, 16, 33, 0, 34, var1.floor());
      var0.house(17, 16, 31, 23, 0, 1, 'S', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.TREASURE);
      var0.gable(14, 24, 34, 36, 6, var1);
      seal(var0, 24, 0, 41);
      var0.fill(23, 1, 49, 25, 1, 51, "oak_pillar");
      var0.set(24, 2, 50, "dao_lantern");
      people(var0, 1, 24, 30);
      gate(var0, var1);
      disciples(var0, 20, 48, 28, 52, 20, 53, 28, 45, 19, 30);
   }

   private static void hut(Canvas var0, int var1, int var2, int var3, int var4, Canvas.Style var5, Canvas.Room... var6) {
      var0.house(var1, var2, var3, var4, 0, 1, 'S', var5, var6);

      for (int var7 = var1 - 1; var7 <= var3 + 1; var7++) {
         for (int var8 = var2 - 1; var8 <= var4 + 1; var8++) {
            for (int var9 = 5; var9 <= 11; var9++) {
               var0.clear(var7, var9, var8);
            }
         }
      }

      var0.gable(var1 - 1, var2 - 1, var3 + 1, var4 + 1, 5, var5);
   }

   private static void highHeaven(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      walls(var0, "jalandao:cloud_wall", var1.tile(), 2);
      var0.disc(24, 0, 25, 17, 8, "jade_slate");
      var0.tower(
         24,
         25,
         11,
         0,
         7,
         8,
         var1,
         Canvas.Room.HALL,
         Canvas.Room.STUDY,
         Canvas.Room.STUDY,
         Canvas.Room.ALCHEMY,
         Canvas.Room.ARMORY,
         Canvas.Room.SHRINE,
         Canvas.Room.TREASURE
      );
      var0.tower(8, 8, 5, 0, 2, 8, var1, Canvas.Room.STUDY, Canvas.Room.ALCHEMY);
      var0.tower(40, 8, 5, 0, 2, 8, var1, Canvas.Room.BEDS, Canvas.Room.ARMORY);
      var0.house(3, 45, 16, 57, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(32, 45, 45, 57, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      seal(var0, 24, 0, 47);
      people(var0, 1, 24, 22);
      var0.tree(6, 0, 30);
      var0.tree(42, 0, 30);
      gate(var0, var1);
      disciples(var0, 20, 44, 28, 44, 19, 53, 29, 53, 24, 56);
   }

   private static void taiyi(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      walls(var0, var1.wall(), var1.tile(), 3);
      var0.disc(24, 0, 30, 20, 8, "courtyard_stone");

      for (int var5 : new int[]{8, 11, 14}) {
         for (int var6 = -var5; var6 <= var5; var6++) {
            for (int var7 = -var5; var7 <= var5; var7++) {
               if (Canvas.inside(var6, var7, var5, 8) && !Canvas.inside(var6, var7, var5 - 1, 8) && Math.floorMod(var6 * 3 + var7 * 5, 7) > 1) {
                  var0.set(24 + var6, 0, 30 + var7, "night_stone");
               }
            }
         }
      }

      seal(var0, 24, 0, 30);

      for (int var13 : new int[]{20, 28}) {
         for (int var9 : new int[]{26, 34}) {
            var0.fill(var13, 1, var9, var13, 6, var9, var1.pillar());
         }
      }

      var0.disc(24, 7, 30, 6, 8, var1.tile());
      var0.disc(24, 8, 30, 3, 8, var1.tile());
      var0.tower(24, 7, 6, 0, 3, 8, var1, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      var0.tower(7, 30, 5, 0, 2, 8, var1, Canvas.Room.ALCHEMY, Canvas.Room.STUDY);
      var0.tower(41, 30, 5, 0, 2, 8, var1, Canvas.Room.ARMORY, Canvas.Room.STUDY);
      var0.tower(9, 13, 4, 0, 1, 8, var1, Canvas.Room.SHRINE);
      var0.tower(39, 13, 4, 0, 1, 8, var1, Canvas.Room.HALL);
      var0.house(4, 44, 16, 57, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(32, 44, 44, 57, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      people(var0, 1, 24, 19);
      gate(var0, var1);
      disciples(var0, 20, 30, 28, 30, 24, 40, 20, 50, 28, 50);
   }

   private static void swordGod(Canvas var0, Canvas.Style var1) {
      ground(var0, "courtyard_stone");
      walls(var0, "jalandao:dao_bricks", "jalandao:polished_dao_stone", 4);
      var0.terrace(17, 24, 31, 34, 0, 2, "dao_bricks", "carved_dao_stone");
      var0.fill(23, 3, 29, 25, 20, 29, "polished_dao_stone");
      var0.fill(24, 3, 28, 24, 20, 30, "jade_slate");
      var0.fill(19, 21, 28, 29, 22, 30, "gilded_plaque");
      var0.fill(24, 23, 29, 24, 27, 29, var1.pillar());
      var0.set(24, 28, 29, "spirit_crystal");

      for (byte var2 = 4; var2 <= 16; var2 += 4) {
         for (byte var3 = 22; var3 <= 38; var3 += 4) {
            int var4 = 2 + (var2 + var3) % 3;
            var0.fill(var2, 1, var3, var2, var4, var3, "polished_dao_stone");
            var0.set(var2, var4 + 1, var3, "dao_brick_wall");
            var0.set(48 - var2, 1, var3, "carved_dao_stone");
            var0.fill(48 - var2, 2, var3, 48 - var2, var4 + 1, var3, "dao_brick_wall");
         }
      }

      var0.house(
         14, 3, 34, 17, 0, 2, 'S', var1, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.SHRINE, Canvas.Room.ARMORY, Canvas.Room.ARMORY, Canvas.Room.TREASURE
      );
      var0.house(3, 44, 17, 57, 0, 1, 'E', var1, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      var0.fill(5, 6, 46, 5, 10, 46, "dao_bricks");
      var0.house(31, 44, 45, 57, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(3, 5, 11, 15, 0, 1, 'S', var1, Canvas.Room.STUDY);
      var0.house(37, 5, 45, 15, 0, 1, 'S', var1, Canvas.Room.BEDS);
      seal(var0, 24, 0, 43);
      people(var0, 1, 24, 14);
      gate(var0, var1);
      disciples(var0, 20, 40, 28, 40, 20, 48, 28, 48, 24, 20);
   }

   private static void fortress(Canvas var0, Canvas.Style var1) {
      ground(var0, "courtyard_stone");

      for (int var2 = 0; var2 < 49; var2++) {
         for (int var3 = 0; var3 < 65; var3++) {
            int var4 = Math.min(Math.min(var2, 48 - var2), Math.min(var3, 64 - var3));
            if (var4 <= 2) {
               var0.fill(var2, 1, var3, var2, 5, var3, "dao_bricks");
               if (var4 == 0 && (var2 + var3) % 2 == 0) {
                  var0.set(var2, 6, var3, "carved_dao_stone");
               }
            }
         }
      }

      for (int var5 : new int[]{6, 42}) {
         var0.tower(var5, 6, 5, 0, 3, 4, var1, Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.HALL);
         var0.tower(var5, 58, 5, 0, 3, 4, var1, Canvas.Room.ARMORY, Canvas.Room.KITCHEN, Canvas.Room.HALL);
      }

      var0.house(
         14,
         5,
         34,
         20,
         0,
         3,
         'S',
         var1,
         Canvas.Room.HALL,
         Canvas.Room.KITCHEN,
         Canvas.Room.ARMORY,
         Canvas.Room.HALL,
         Canvas.Room.BEDS,
         Canvas.Room.BEDS,
         Canvas.Room.SHRINE,
         Canvas.Room.STUDY,
         Canvas.Room.TREASURE
      );
      var0.house(4, 27, 14, 42, 0, 1, 'E', var1, Canvas.Room.ALCHEMY, Canvas.Room.ALCHEMY, Canvas.Room.KITCHEN);
      var0.house(34, 27, 44, 42, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);

      for (int var16 : new int[]{18, 30}) {
         for (byte var6 = 27; var6 <= 45; var6 += 6) {
            var0.fill(var16, 1, var6, var16, 4, var6, "jade_slate");
            var0.set(var16, 5, var6, "spirit_crystal");
         }
      }

      seal(var0, 24, 0, 34);
      people(var0, 1, 24, 17);
      gate(var0, var1);

      for (int var9 = 22; var9 <= 26; var9++) {
         for (int var12 = 1; var12 <= 4; var12++) {
            for (int var15 = 62; var15 <= 63; var15++) {
               var0.clear(var9, var12, var15);
            }
         }
      }

      disciples(var0, 20, 34, 28, 34, 22, 45, 26, 45, 24, 50);
   }

   private static void mystic(Canvas var0, Canvas.Style var1) {
      ground(var0, "night_stone");
      walls(var0, var1.wall(), "jalandao:seal_obsidian", 3);
      var0.tower(24, 11, 8, 0, 6, 6, var1, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.SHRINE, Canvas.Room.TREASURE);
      var0.tower(9, 28, 6, 0, 1, 6, var1, Canvas.Room.ALCHEMY);
      var0.tower(39, 28, 6, 0, 1, 6, var1, Canvas.Room.SHRINE);

      for (byte var2 = 25; var2 <= 40; var2 += 5) {
         var0.fill(17, 1, var2, 31, 3, var2, "scroll_shelf");
         int var3 = var2 % 10 == 0 ? 19 : 29;

         for (int var4 = var3 - 1; var4 <= var3 + 1; var4++) {
            for (int var5 = 1; var5 <= 3; var5++) {
               var0.clear(var4, var5, var2);
            }
         }
      }

      var0.house(3, 42, 16, 57, 0, 1, 'E', var1, Canvas.Room.STUDY, Canvas.Room.BEDS, Canvas.Room.STUDY);
      var0.house(32, 42, 45, 57, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.KITCHEN);

      for (int[] var9 : new int[][]{{20, 44}, {27, 46}, {23, 50}, {29, 53}, {19, 55}, {13, 38}, {36, 39}}) {
         var0.set(var9[0], 0, var9[1], "gilded_plaque");
      }

      seal(var0, 24, 0, 45);
      people(var0, 1, 24, 14);
      gate(var0, var1);
      disciples(var0, 20, 48, 28, 48, 20, 28, 28, 33, 24, 57);
   }

   private static void demon(Canvas var0, Canvas.Style var1) {
      ground(var0, "night_stone");
      walls(var0, "jalandao:night_bricks", "jalandao:seal_obsidian", 6);
      var0.terrace(7, 3, 41, 30, 0, 4, "night_bricks", "seal_obsidian");
      var0.house(
         12, 6, 36, 24, 4, 2, 'S', var1, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.ALCHEMY, Canvas.Room.TREASURE
      );
      var0.fill(23, 5, 12, 25, 5, 12, "gilded_plaque");
      var0.fill(24, 6, 12, 24, 7, 12, "gilded_plaque");

      for (int var5 : new int[]{6, 42}) {
         var0.tower(var5, 38, 4, 0, 3, 8, var1, Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.SHRINE);

         for (int var9 : new int[]{-3, 3}) {
            var0.fill(var5 + var9, 17, 38, var5 + var9, 21, 38, "seal_obsidian");
         }
      }

      var0.house(3, 46, 16, 59, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(32, 46, 45, 59, 0, 1, 'W', var1, Canvas.Room.ALCHEMY, Canvas.Room.KITCHEN, Canvas.Room.ARMORY);

      for (byte var10 = 38; var10 <= 56; var10 += 6) {
         var0.lamp(19, 0, var10, var1);
         var0.lamp(29, 0, var10, var1);
      }

      seal(var0, 24, 0, 43);
      people(var0, 5, 24, 13);
      gate(var0, var1);
      disciples(var0, 21, 40, 27, 40, 21, 52, 27, 52, 24, 48);
   }

   private static void tang(Canvas var0, Canvas.Style var1) {
      ground(var0, "courtyard_stone");
      walls(var0, var1.wall(), var1.tile(), 5);

      for (int var5 : new int[]{22, 43}) {
         for (int var6 = 1; var6 < 48; var6++) {
            int var7 = var5 == 22 ? 12 : 36;
            if (Math.abs(var6 - var7) > 1) {
               var0.fill(var6, 1, var5, var6, 4, var5, var1.wall());
               var0.set(var6, 5, var5, var1.tile());
            }
         }
      }

      var0.house(
         13, 3, 35, 17, 0, 2, 'S', var1, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.SHRINE, Canvas.Room.BEDS, Canvas.Room.BEDS, Canvas.Room.TREASURE
      );
      var0.house(3, 4, 10, 17, 0, 1, 'E', var1, Canvas.Room.BEDS);
      var0.house(38, 4, 45, 17, 0, 1, 'W', var1, Canvas.Room.STUDY);
      var0.house(20, 26, 34, 39, 0, 1, 'S', var1, Canvas.Room.ARMORY, Canvas.Room.ARMORY, Canvas.Room.ALCHEMY);
      var0.house(37, 26, 45, 39, 0, 1, 'W', var1, Canvas.Room.ALCHEMY);

      for (byte var8 = 3; var8 <= 15; var8 += 4) {
         var0.pond(var8, 26, var8 + 2, 38, 0, "marsh_bricks");

         for (byte var9 = 28; var9 <= 36; var9 += 4) {
            var0.set(var8 + 1, 1, var9, "ancient_web");
         }
      }

      var0.house(4, 47, 15, 59, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      var0.house(33, 47, 44, 59, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      seal(var0, 27, 0, 49);
      people(var0, 1, 24, 13);
      gate(var0, var1);
      disciples(var0, 20, 51, 28, 55, 12, 22, 36, 43, 17, 33);
   }

   private static void kunlun(Canvas var0, Canvas.Style var1) {
      ground(var0, "foundation_stone");
      var0.terrace(2, 2, 46, 42, 0, 3, "jade_slate", "courtyard_stone");
      var0.terrace(8, 4, 40, 30, 3, 3, "jade_slate", "courtyard_stone");
      var0.terrace(14, 6, 34, 20, 6, 3, "jade_slate", "polished_dao_stone");
      var0.tower(24, 12, 7, 9, 3, 8, var1, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      var0.house(9, 22, 19, 28, 6, 1, 'S', var1, Canvas.Room.ALCHEMY);
      var0.house(29, 22, 39, 28, 6, 1, 'S', var1, Canvas.Room.STUDY);
      var0.tower(7, 35, 4, 3, 2, 4, var1, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      var0.tower(41, 35, 4, 3, 2, 4, var1, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      var0.house(3, 48, 15, 60, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.house(33, 48, 45, 60, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      seal(var0, 24, 3, 37);
      people(var0, 7, 24, 25);

      for (int var5 : new int[]{18, 30}) {
         var0.lamp(var5, 0, 49, var1);
         var0.lamp(var5, 0, 57, var1);
      }

      gate(var0, var1);
      disciples(var0, 21, 50, 27, 50, 21, 55, 27, 55, 24, 58);
   }

   private static void mistyCloud(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      var0.pond(2, 2, 46, 50, 0, "jade_slate");
      var0.fill(23, 0, 24, 25, 0, 52, var1.floor());
      var0.fill(8, 0, 25, 40, 0, 27, var1.floor());
      var0.fill(8, 0, 13, 10, 0, 40, var1.floor());
      var0.fill(38, 0, 13, 40, 0, 40, var1.floor());
      var0.disc(24, 0, 13, 13, 8, "courtyard_stone");
      var0.fill(23, 0, 24, 25, 0, 27, var1.floor());
      var0.tower(24, 13, 9, 0, 3, 8, var1, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);

      for (int var5 : new int[]{9, 39}) {
         var0.disc(var5, 0, 11, 6, 8, "courtyard_stone");
         var0.disc(var5, 0, 39, 6, 8, "courtyard_stone");
      }

      var0.tower(9, 11, 5, 0, 1, 8, var1, Canvas.Room.ALCHEMY);
      var0.tower(39, 11, 5, 0, 1, 8, var1, Canvas.Room.STUDY);
      var0.tower(9, 39, 5, 0, 2, 6, var1, Canvas.Room.HALL, Canvas.Room.BEDS);
      var0.tower(39, 39, 5, 0, 2, 6, var1, Canvas.Room.HALL, Canvas.Room.BEDS);

      for (byte var6 = 30; var6 <= 48; var6 += 6) {
         var0.lamp(22, 0, var6, var1);
         var0.lamp(26, 0, var6, var1);
      }

      seal(var0, 24, 0, 33);
      var0.house(3, 52, 15, 61, 0, 1, 'E', var1, Canvas.Room.KITCHEN, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.tree(36, 0, 56);
      var0.tree(44, 0, 56);
      people(var0, 1, 24, 18);
      gate(var0, var1);
      disciples(var0, 24, 40, 12, 26, 36, 26, 19, 56, 30, 58);
   }

   private static void gusu(Canvas var0, Canvas.Style var1) {
      ground(var0, "spirit_soil");
      walls(var0, "jalandao:cloud_wall", var1.tile(), 3);
      var0.fill(21, 0, 14, 27, 0, 52, "courtyard_stone");
      var0.house(
         6, 3, 42, 13, 0, 2, 'S', var1, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.TREASURE
      );
      var0.house(3, 20, 17, 31, 0, 1, 'E', var1, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.STUDY);
      var0.house(31, 20, 45, 31, 0, 1, 'W', var1, Canvas.Room.SHRINE, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      var0.house(31, 36, 45, 48, 0, 1, 'W', var1, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      var0.fill(19, 1, 39, 19, 5, 45, "polished_dao_stone");
      var0.fill(19, 6, 39, 19, 6, 45, var1.tile());
      var0.pond(3, 36, 15, 48, 0, "polished_dao_stone");
      var0.tower(9, 42, 3, 0, 1, 6, var1, Canvas.Room.HALL);
      var0.fill(13, 0, 42, 21, 0, 42, var1.floor());

      for (byte var2 = 2; var2 <= 17; var2 += 3) {
         for (byte var3 = 52; var3 <= 61; var3 += 3) {
            var0.bamboo(var2, 0, var3, 5 + (var2 + var3) % 3);
         }
      }

      for (byte var4 = 31; var4 <= 46; var4 += 3) {
         for (byte var5 = 52; var5 <= 61; var5 += 3) {
            var0.bamboo(var4, 0, var5, 5 + (var4 + var5) % 3);
         }
      }

      seal(var0, 24, 0, 33);
      people(var0, 1, 24, 17);
      gate(var0, var1);
      disciples(var0, 22, 25, 26, 25, 23, 42, 26, 48, 29, 55);
   }
}
