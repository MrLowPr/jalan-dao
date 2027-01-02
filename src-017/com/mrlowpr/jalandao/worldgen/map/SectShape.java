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

   private static Canvas.Style style(String floor, String wall, String pillar, String roof, String base, String lamp) {
      return new Canvas.Style("jalandao:" + floor, "jalandao:" + wall, "jalandao:" + pillar, roof, "jalandao:" + base, "jalandao:" + lamp);
   }

   public static Canvas build(String name) {
      Canvas c = new Canvas();
      switch (name) {
         case "Mount Hua Sect":
            mountHua(c, BLOSSOM);
            break;
         case "Wudang Sect":
            wudang(c, SCHOLAR);
            break;
         case "Shaolin Temple":
            shaolin(c, GOLD);
            break;
         case "Beggar Sect":
            beggar(c, HUT);
            break;
         case "High Heaven Pavilion":
            highHeaven(c, JADE);
            break;
         case "Taiyi Sect":
            taiyi(c, JADE);
            break;
         case "Sword God Sect":
            swordGod(c, RED);
            break;
         case "Northern Heavenly Sword Sect":
            fortress(c, FROST);
            break;
         case "Heaven Mystic Sect":
            mystic(c, NIGHT);
            break;
         case "Heavenly Demon Sect":
            demon(c, DEMON);
            break;
         case "Tang Clan":
            tang(c, MARSH);
            break;
         case "Kunlun Sect":
            kunlun(c, FROST);
            break;
         case "Misty Cloud Sect":
            mistyCloud(c, BLOSSOM);
            break;
         case "Gusu Lan Sect":
            gusu(c, SCHOLAR);
            break;
         case "Serene Cloud Pavilion":
            highHeaven(c, BLOSSOM);
            break;
         case "Spring Willow Sect":
            mistyCloud(c, SCHOLAR);
            break;
         case "Clear Pond Academy":
            gusu(c, JADE);
            break;
         case "Snow Pine Temple":
            shaolin(c, FROST);
            break;
         case "Glacier Sword Sect":
            swordGod(c, FROST);
            break;
         case "Emerald Serpent Hall":
            tang(c, JADE);
            break;
         case "Southern Flame Sect":
            demon(c, GOLD);
            break;
         case "Mist Marsh Temple":
            wudang(c, MARSH);
            break;
         case "Wild Beast Fortress":
            fortress(c, HUT);
            break;
         case "Jungle Shadow Sect":
            beggar(c, MARSH);
            break;
         case "Sand Buddha Temple":
            shaolin(c, RED);
            break;
         case "Crimson Dune Fortress":
            fortress(c, GOLD);
            break;
         case "Tide Listening Temple":
            taiyi(c, SCHOLAR);
            break;
         default:
            mountHua(c, RED);
      }

      return c;
   }

   private static void ground(Canvas c, String floor) {
      c.fill(0, 0, 0, 48, 0, 64, floor);
   }

   private static void walls(Canvas c, String wall, String cap, int height) {
      for (int x = 0; x < 49; x++) {
         for (int z = 0; z < 65; z++) {
            if (x == 0 || x == 48 || z == 0 || z == 64) {
               c.fill(x, 1, z, x, height, z, wall);
               c.set(x, height + 1, z, cap);
            }
         }
      }
   }

   private static void gate(Canvas c, Canvas.Style s) {
      for (int x = 20; x <= 28; x++) {
         for (int y = 1; y <= 8; y++) {
            c.clear(x, y, 64);
         }
      }

      for (int x : new int[]{19, 20, 28, 29}) {
         c.fill(x, 1, 64, x, 7, 64, s.pillar());
      }

      c.fill(19, 6, 64, 29, 6, 64, s.pillar());
      c.fill(23, 7, 64, 25, 7, 64, "gilded_plaque");
      c.roof(17, 62, 31, 64, 8, 2, s);
      c.fill(22, 0, 52, 26, 0, 64, "polished_dao_stone");
      c.npc(21, 1, 61, "penjaga");
      c.npc(27, 1, 61, "penjaga");
      c.set(18, 1, 61, "quest_board");
   }

   private static void seal(Canvas c, int x, int y, int z) {
      c.fill(x - 1, y, z - 1, x + 1, y, z + 1, "carved_dao_stone");
      c.set(x, y + 1, z, "seal_demon[dormant=false]");
   }

   private static void people(Canvas c, int y, int elderX, int elderZ) {
      c.npc(elderX - 2, y, elderZ, "tetua");
      c.npc(elderX + 2, y, elderZ, "ketua_sekte");
      c.set(elderX, y, elderZ, "spirit_vein_core");
   }

   private static void disciples(Canvas c, int... at) {
      String[] kinds = new String[]{"murid_luar", "murid_luar", "murid_dalam", "murid_dalam", "tabib"};

      for (int i = 0; i + 1 < at.length; i += 2) {
         c.npc(at[i], 1, at[i + 1], kinds[i / 2 % kinds.length]);
      }
   }

   private static void mountHua(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      c.terrace(3, 3, 45, 38, 0, 4, "foundation_stone", "courtyard_stone");
      c.terrace(8, 4, 40, 24, 4, 4, "foundation_stone", "courtyard_stone");
      c.terrace(15, 4, 33, 13, 8, 3, "foundation_stone", "courtyard_stone");
      c.house(
         17, 5, 31, 12, 11, 2, 'S', s, Canvas.Room.SHRINE, Canvas.Room.ARMORY, Canvas.Room.TREASURE, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.TREASURE
      );
      c.house(9, 13, 17, 21, 8, 1, 'E', s, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.ALCHEMY);
      c.house(31, 13, 39, 21, 8, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      c.house(5, 25, 14, 35, 4, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(34, 25, 43, 35, 4, 1, 'W', s, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.BEDS);
      seal(c, 24, 4, 31);
      people(c, 9, 24, 20);

      for (int x : new int[]{4, 11, 37, 44}) {
         for (int z : new int[]{45, 55}) {
            c.tree(x, 0, z);
         }
      }

      c.tree(12, 4, 37);
      c.tree(36, 4, 37);
      c.pond(30, 48, 40, 56, 0, "jade_slate");
      gate(c, s);
      disciples(c, 18, 48, 29, 50, 15, 57, 33, 59, 20, 55);
   }

   private static void wudang(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      walls(c, s.wall(), "jade_tile_slab", 3);

      for (int dx = -13; dx <= 13; dx++) {
         for (int dz = -13; dz <= 13; dz++) {
            if (dx * dx + dz * dz <= 169) {
               boolean dark = dx < 0;
               if (dx * dx + (dz + 6) * (dz + 6) <= 42) {
                  dark = true;
               }

               if (dx * dx + (dz - 6) * (dz - 6) <= 42) {
                  dark = false;
               }

               if (dx * dx + (dz + 6) * (dz + 6) <= 3) {
                  dark = false;
               }

               if (dx * dx + (dz - 6) * (dz - 6) <= 3) {
                  dark = true;
               }

               c.set(24 + dx, 0, 39 + dz, dark ? "night_stone" : "cloud_wall");
            }
         }
      }

      seal(c, 24, 0, 39);
      c.terrace(12, 2, 36, 22, 0, 3, "dao_bricks", "courtyard_stone");
      c.tower(24, 12, 9, 3, 2, 0, s, Canvas.Room.SHRINE, Canvas.Room.TREASURE);
      c.tower(7, 30, 5, 0, 1, 0, s, Canvas.Room.ALCHEMY);
      c.tower(41, 30, 5, 0, 1, 0, s, Canvas.Room.STUDY);
      c.house(3, 44, 13, 58, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(35, 44, 45, 58, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.ARMORY);
      people(c, 4, 24, 20);
      c.tree(5, 0, 8);
      c.tree(43, 0, 8);
      gate(c, s);
      disciples(c, 20, 39, 28, 39, 24, 30, 17, 55, 31, 55);
   }

   private static void shaolin(Canvas c, Canvas.Style s) {
      ground(c, "courtyard_stone");
      walls(c, "jalandao:crimson_planks", s.tile(), 4);
      c.tower(8, 55, 4, 0, 2, 4, s, Canvas.Room.SHRINE, Canvas.Room.STUDY);
      c.tower(40, 55, 4, 0, 2, 4, s, Canvas.Room.SHRINE, Canvas.Room.ARMORY);

      for (int x = 15; x <= 33; x += 3) {
         if (Math.abs(x - 24) >= 4) {
            for (int z = 40; z <= 49; z += 3) {
               c.fill(x, 1, z, x, 2, z, "oak_pillar");
            }
         }
      }

      seal(c, 24, 0, 44);
      c.house(13, 23, 35, 36, 0, 2, 'S', s, Canvas.Room.HALL, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      c.house(2, 25, 10, 42, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(38, 25, 46, 42, 0, 1, 'W', s, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      c.tower(24, 10, 7, 0, 5, 8, s, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.HALL, Canvas.Room.TREASURE);

      for (int xx : new int[]{4, 9, 14, 34, 39, 44}) {
         for (int z : new int[]{5, 11, 17}) {
            c.fill(xx - 1, 1, z - 1, xx + 1, 1, z + 1, "carved_dao_stone");
            c.fill(xx, 2, z, xx, 4, z, "cloud_wall");
            c.disc(xx, 5, z, 1, 0, s.tile());
            c.set(xx, 6, z, "spirit_crystal");
         }
      }

      people(c, 1, 24, 32);
      gate(c, s);
      disciples(c, 18, 44, 30, 44, 21, 48, 27, 48, 24, 53);
   }

   private static void beggar(Canvas c, Canvas.Style s) {
      ground(c, "marsh_earth");

      for (int x = 0; x < 49; x += 2) {
         c.fill(x, 1, 0, x, 2 + x % 3, 0, "bamboo_pillar");
         c.fill(x, 1, 64, x, 2 + x % 3, 64, "bamboo_pillar");
      }

      for (int z = 0; z < 65; z += 2) {
         c.fill(0, 1, z, 0, 2 + z % 3, z, "bamboo_pillar");
         c.fill(48, 1, z, 48, 2 + z % 3, z, "bamboo_pillar");
      }

      int[][] huts = new int[][]{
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
      Canvas.Room[][] use = new Canvas.Room[][]{
         {Canvas.Room.BEDS},
         {Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS},
         {Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.STUDY},
         {Canvas.Room.BEDS},
         {Canvas.Room.HALL, Canvas.Room.ALCHEMY, Canvas.Room.BEDS}
      };

      for (int i = 0; i < huts.length; i++) {
         int[] h = huts[i];
         hut(c, h[0], h[1], h[2], h[3], s, use[i % use.length]);
      }

      for (int x = 15; x <= 33; x += 6) {
         for (int z = 22; z <= 34; z += 6) {
            c.fill(x, 1, z, x, 5, z, "bamboo_pillar");
         }
      }

      c.fill(15, 0, 16, 33, 0, 34, s.floor());
      c.house(17, 16, 31, 23, 0, 1, 'S', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.TREASURE);
      c.gable(14, 24, 34, 36, 6, s);
      seal(c, 24, 0, 41);
      c.fill(23, 1, 49, 25, 1, 51, "oak_pillar");
      c.set(24, 2, 50, "dao_lantern");
      people(c, 1, 24, 30);
      gate(c, s);
      disciples(c, 20, 48, 28, 52, 20, 53, 28, 45, 19, 30);
   }

   private static void hut(Canvas c, int x1, int z1, int x2, int z2, Canvas.Style s, Canvas.Room... rooms) {
      c.house(x1, z1, x2, z2, 0, 1, 'S', s, rooms);

      for (int x = x1 - 1; x <= x2 + 1; x++) {
         for (int z = z1 - 1; z <= z2 + 1; z++) {
            for (int y = 5; y <= 11; y++) {
               c.clear(x, y, z);
            }
         }
      }

      c.gable(x1 - 1, z1 - 1, x2 + 1, z2 + 1, 5, s);
   }

   private static void highHeaven(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      walls(c, "jalandao:cloud_wall", s.tile(), 2);
      c.disc(24, 0, 25, 17, 8, "jade_slate");
      c.tower(
         24,
         25,
         11,
         0,
         7,
         8,
         s,
         Canvas.Room.HALL,
         Canvas.Room.STUDY,
         Canvas.Room.STUDY,
         Canvas.Room.ALCHEMY,
         Canvas.Room.ARMORY,
         Canvas.Room.SHRINE,
         Canvas.Room.TREASURE
      );
      c.tower(8, 8, 5, 0, 2, 8, s, Canvas.Room.STUDY, Canvas.Room.ALCHEMY);
      c.tower(40, 8, 5, 0, 2, 8, s, Canvas.Room.BEDS, Canvas.Room.ARMORY);
      c.house(3, 45, 16, 57, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(32, 45, 45, 57, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      seal(c, 24, 0, 47);
      people(c, 1, 24, 22);
      c.tree(6, 0, 30);
      c.tree(42, 0, 30);
      gate(c, s);
      disciples(c, 20, 44, 28, 44, 19, 53, 29, 53, 24, 56);
   }

   private static void taiyi(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      walls(c, s.wall(), s.tile(), 3);
      c.disc(24, 0, 30, 20, 8, "courtyard_stone");

      for (int ring : new int[]{8, 11, 14}) {
         for (int dx = -ring; dx <= ring; dx++) {
            for (int dz = -ring; dz <= ring; dz++) {
               if (Canvas.inside(dx, dz, ring, 8) && !Canvas.inside(dx, dz, ring - 1, 8) && Math.floorMod(dx * 3 + dz * 5, 7) > 1) {
                  c.set(24 + dx, 0, 30 + dz, "night_stone");
               }
            }
         }
      }

      seal(c, 24, 0, 30);

      for (int x : new int[]{20, 28}) {
         for (int z : new int[]{26, 34}) {
            c.fill(x, 1, z, x, 6, z, s.pillar());
         }
      }

      c.disc(24, 7, 30, 6, 8, s.tile());
      c.disc(24, 8, 30, 3, 8, s.tile());
      c.tower(24, 7, 6, 0, 3, 8, s, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      c.tower(7, 30, 5, 0, 2, 8, s, Canvas.Room.ALCHEMY, Canvas.Room.STUDY);
      c.tower(41, 30, 5, 0, 2, 8, s, Canvas.Room.ARMORY, Canvas.Room.STUDY);
      c.tower(9, 13, 4, 0, 1, 8, s, Canvas.Room.SHRINE);
      c.tower(39, 13, 4, 0, 1, 8, s, Canvas.Room.HALL);
      c.house(4, 44, 16, 57, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(32, 44, 44, 57, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      people(c, 1, 24, 19);
      gate(c, s);
      disciples(c, 20, 30, 28, 30, 24, 40, 20, 50, 28, 50);
   }

   private static void swordGod(Canvas c, Canvas.Style s) {
      ground(c, "courtyard_stone");
      walls(c, "jalandao:dao_bricks", "jalandao:polished_dao_stone", 4);
      c.terrace(17, 24, 31, 34, 0, 2, "dao_bricks", "carved_dao_stone");
      c.fill(23, 3, 29, 25, 20, 29, "polished_dao_stone");
      c.fill(24, 3, 28, 24, 20, 30, "jade_slate");
      c.fill(19, 21, 28, 29, 22, 30, "gilded_plaque");
      c.fill(24, 23, 29, 24, 27, 29, s.pillar());
      c.set(24, 28, 29, "spirit_crystal");

      for (int x = 4; x <= 16; x += 4) {
         for (int z = 22; z <= 38; z += 4) {
            int h = 2 + (x + z) % 3;
            c.fill(x, 1, z, x, h, z, "polished_dao_stone");
            c.set(x, h + 1, z, "dao_brick_wall");
            c.set(48 - x, 1, z, "carved_dao_stone");
            c.fill(48 - x, 2, z, 48 - x, h + 1, z, "dao_brick_wall");
         }
      }

      c.house(
         14, 3, 34, 17, 0, 2, 'S', s, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.SHRINE, Canvas.Room.ARMORY, Canvas.Room.ARMORY, Canvas.Room.TREASURE
      );
      c.house(3, 44, 17, 57, 0, 1, 'E', s, Canvas.Room.KITCHEN, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      c.fill(5, 6, 46, 5, 10, 46, "dao_bricks");
      c.house(31, 44, 45, 57, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(3, 5, 11, 15, 0, 1, 'S', s, Canvas.Room.STUDY);
      c.house(37, 5, 45, 15, 0, 1, 'S', s, Canvas.Room.BEDS);
      seal(c, 24, 0, 43);
      people(c, 1, 24, 14);
      gate(c, s);
      disciples(c, 20, 40, 28, 40, 20, 48, 28, 48, 24, 20);
   }

   private static void fortress(Canvas c, Canvas.Style s) {
      ground(c, "courtyard_stone");

      for (int x = 0; x < 49; x++) {
         for (int z = 0; z < 65; z++) {
            int edge = Math.min(Math.min(x, 48 - x), Math.min(z, 64 - z));
            if (edge <= 2) {
               c.fill(x, 1, z, x, 5, z, "dao_bricks");
               if (edge == 0 && (x + z) % 2 == 0) {
                  c.set(x, 6, z, "carved_dao_stone");
               }
            }
         }
      }

      for (int x : new int[]{6, 42}) {
         c.tower(x, 6, 5, 0, 3, 4, s, Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.HALL);
         c.tower(x, 58, 5, 0, 3, 4, s, Canvas.Room.ARMORY, Canvas.Room.KITCHEN, Canvas.Room.HALL);
      }

      c.house(
         14,
         5,
         34,
         20,
         0,
         3,
         'S',
         s,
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
      c.house(4, 27, 14, 42, 0, 1, 'E', s, Canvas.Room.ALCHEMY, Canvas.Room.ALCHEMY, Canvas.Room.KITCHEN);
      c.house(34, 27, 44, 42, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);

      for (int x : new int[]{18, 30}) {
         for (int zx = 27; zx <= 45; zx += 6) {
            c.fill(x, 1, zx, x, 4, zx, "jade_slate");
            c.set(x, 5, zx, "spirit_crystal");
         }
      }

      seal(c, 24, 0, 34);
      people(c, 1, 24, 17);
      gate(c, s);

      for (int x = 22; x <= 26; x++) {
         for (int y = 1; y <= 4; y++) {
            for (int zx = 62; zx <= 63; zx++) {
               c.clear(x, y, zx);
            }
         }
      }

      disciples(c, 20, 34, 28, 34, 22, 45, 26, 45, 24, 50);
   }

   private static void mystic(Canvas c, Canvas.Style s) {
      ground(c, "night_stone");
      walls(c, s.wall(), "jalandao:seal_obsidian", 3);
      c.tower(24, 11, 8, 0, 6, 6, s, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.SHRINE, Canvas.Room.TREASURE);
      c.tower(9, 28, 6, 0, 1, 6, s, Canvas.Room.ALCHEMY);
      c.tower(39, 28, 6, 0, 1, 6, s, Canvas.Room.SHRINE);

      for (int z = 25; z <= 40; z += 5) {
         c.fill(17, 1, z, 31, 3, z, "scroll_shelf");
         int gap = z % 10 == 0 ? 19 : 29;

         for (int x = gap - 1; x <= gap + 1; x++) {
            for (int y = 1; y <= 3; y++) {
               c.clear(x, y, z);
            }
         }
      }

      c.house(3, 42, 16, 57, 0, 1, 'E', s, Canvas.Room.STUDY, Canvas.Room.BEDS, Canvas.Room.STUDY);
      c.house(32, 42, 45, 57, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.KITCHEN);

      for (int[] star : new int[][]{{20, 44}, {27, 46}, {23, 50}, {29, 53}, {19, 55}, {13, 38}, {36, 39}}) {
         c.set(star[0], 0, star[1], "gilded_plaque");
      }

      seal(c, 24, 0, 45);
      people(c, 1, 24, 14);
      gate(c, s);
      disciples(c, 20, 48, 28, 48, 20, 28, 28, 33, 24, 57);
   }

   private static void demon(Canvas c, Canvas.Style s) {
      ground(c, "night_stone");
      walls(c, "jalandao:night_bricks", "jalandao:seal_obsidian", 6);
      c.terrace(7, 3, 41, 30, 0, 4, "night_bricks", "seal_obsidian");
      c.house(
         12, 6, 36, 24, 4, 2, 'S', s, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.ALCHEMY, Canvas.Room.TREASURE
      );
      c.fill(23, 5, 12, 25, 5, 12, "gilded_plaque");
      c.fill(24, 6, 12, 24, 7, 12, "gilded_plaque");

      for (int x : new int[]{6, 42}) {
         c.tower(x, 38, 4, 0, 3, 8, s, Canvas.Room.ARMORY, Canvas.Room.BEDS, Canvas.Room.SHRINE);

         for (int dx : new int[]{-3, 3}) {
            c.fill(x + dx, 17, 38, x + dx, 21, 38, "seal_obsidian");
         }
      }

      c.house(3, 46, 16, 59, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(32, 46, 45, 59, 0, 1, 'W', s, Canvas.Room.ALCHEMY, Canvas.Room.KITCHEN, Canvas.Room.ARMORY);

      for (int z = 38; z <= 56; z += 6) {
         c.lamp(19, 0, z, s);
         c.lamp(29, 0, z, s);
      }

      seal(c, 24, 0, 43);
      people(c, 5, 24, 13);
      gate(c, s);
      disciples(c, 21, 40, 27, 40, 21, 52, 27, 52, 24, 48);
   }

   private static void tang(Canvas c, Canvas.Style s) {
      ground(c, "courtyard_stone");
      walls(c, s.wall(), s.tile(), 5);

      for (int z : new int[]{22, 43}) {
         for (int x = 1; x < 48; x++) {
            int door = z == 22 ? 12 : 36;
            if (Math.abs(x - door) > 1) {
               c.fill(x, 1, z, x, 4, z, s.wall());
               c.set(x, 5, z, s.tile());
            }
         }
      }

      c.house(13, 3, 35, 17, 0, 2, 'S', s, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.SHRINE, Canvas.Room.BEDS, Canvas.Room.BEDS, Canvas.Room.TREASURE);
      c.house(3, 4, 10, 17, 0, 1, 'E', s, Canvas.Room.BEDS);
      c.house(38, 4, 45, 17, 0, 1, 'W', s, Canvas.Room.STUDY);
      c.house(20, 26, 34, 39, 0, 1, 'S', s, Canvas.Room.ARMORY, Canvas.Room.ARMORY, Canvas.Room.ALCHEMY);
      c.house(37, 26, 45, 39, 0, 1, 'W', s, Canvas.Room.ALCHEMY);

      for (int xx = 3; xx <= 15; xx += 4) {
         c.pond(xx, 26, xx + 2, 38, 0, "marsh_bricks");

         for (int z = 28; z <= 36; z += 4) {
            c.set(xx + 1, 1, z, "ancient_web");
         }
      }

      c.house(4, 47, 15, 59, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      c.house(33, 47, 44, 59, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      seal(c, 27, 0, 49);
      people(c, 1, 24, 13);
      gate(c, s);
      disciples(c, 20, 51, 28, 55, 12, 22, 36, 43, 17, 33);
   }

   private static void kunlun(Canvas c, Canvas.Style s) {
      ground(c, "foundation_stone");
      c.terrace(2, 2, 46, 42, 0, 3, "jade_slate", "courtyard_stone");
      c.terrace(8, 4, 40, 30, 3, 3, "jade_slate", "courtyard_stone");
      c.terrace(14, 6, 34, 20, 6, 3, "jade_slate", "polished_dao_stone");
      c.tower(24, 12, 7, 9, 3, 8, s, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      c.house(9, 22, 19, 28, 6, 1, 'S', s, Canvas.Room.ALCHEMY);
      c.house(29, 22, 39, 28, 6, 1, 'S', s, Canvas.Room.STUDY);
      c.tower(7, 35, 4, 3, 2, 4, s, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      c.tower(41, 35, 4, 3, 2, 4, s, Canvas.Room.ARMORY, Canvas.Room.BEDS);
      c.house(3, 48, 15, 60, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.house(33, 48, 45, 60, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.KITCHEN, Canvas.Room.BEDS);
      seal(c, 24, 3, 37);
      people(c, 7, 24, 25);

      for (int x : new int[]{18, 30}) {
         c.lamp(x, 0, 49, s);
         c.lamp(x, 0, 57, s);
      }

      gate(c, s);
      disciples(c, 21, 50, 27, 50, 21, 55, 27, 55, 24, 58);
   }

   private static void mistyCloud(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      c.pond(2, 2, 46, 50, 0, "jade_slate");
      c.fill(23, 0, 24, 25, 0, 52, s.floor());
      c.fill(8, 0, 25, 40, 0, 27, s.floor());
      c.fill(8, 0, 13, 10, 0, 40, s.floor());
      c.fill(38, 0, 13, 40, 0, 40, s.floor());
      c.disc(24, 0, 13, 13, 8, "courtyard_stone");
      c.fill(23, 0, 24, 25, 0, 27, s.floor());
      c.tower(24, 13, 9, 0, 3, 8, s, Canvas.Room.SHRINE, Canvas.Room.STUDY, Canvas.Room.TREASURE);

      for (int x : new int[]{9, 39}) {
         c.disc(x, 0, 11, 6, 8, "courtyard_stone");
         c.disc(x, 0, 39, 6, 8, "courtyard_stone");
      }

      c.tower(9, 11, 5, 0, 1, 8, s, Canvas.Room.ALCHEMY);
      c.tower(39, 11, 5, 0, 1, 8, s, Canvas.Room.STUDY);
      c.tower(9, 39, 5, 0, 2, 6, s, Canvas.Room.HALL, Canvas.Room.BEDS);
      c.tower(39, 39, 5, 0, 2, 6, s, Canvas.Room.HALL, Canvas.Room.BEDS);

      for (int z = 30; z <= 48; z += 6) {
         c.lamp(22, 0, z, s);
         c.lamp(26, 0, z, s);
      }

      seal(c, 24, 0, 33);
      c.house(3, 52, 15, 61, 0, 1, 'E', s, Canvas.Room.KITCHEN, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.tree(36, 0, 56);
      c.tree(44, 0, 56);
      people(c, 1, 24, 18);
      gate(c, s);
      disciples(c, 24, 40, 12, 26, 36, 26, 19, 56, 30, 58);
   }

   private static void gusu(Canvas c, Canvas.Style s) {
      ground(c, "spirit_soil");
      walls(c, "jalandao:cloud_wall", s.tile(), 3);
      c.fill(21, 0, 14, 27, 0, 52, "courtyard_stone");
      c.house(6, 3, 42, 13, 0, 2, 'S', s, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.STUDY, Canvas.Room.TREASURE);
      c.house(3, 20, 17, 31, 0, 1, 'E', s, Canvas.Room.HALL, Canvas.Room.STUDY, Canvas.Room.STUDY);
      c.house(31, 20, 45, 31, 0, 1, 'W', s, Canvas.Room.SHRINE, Canvas.Room.ALCHEMY, Canvas.Room.ARMORY);
      c.house(31, 36, 45, 48, 0, 1, 'W', s, Canvas.Room.HALL, Canvas.Room.BEDS, Canvas.Room.BEDS);
      c.fill(19, 1, 39, 19, 5, 45, "polished_dao_stone");
      c.fill(19, 6, 39, 19, 6, 45, s.tile());
      c.pond(3, 36, 15, 48, 0, "polished_dao_stone");
      c.tower(9, 42, 3, 0, 1, 6, s, Canvas.Room.HALL);
      c.fill(13, 0, 42, 21, 0, 42, s.floor());

      for (int x = 2; x <= 17; x += 3) {
         for (int z = 52; z <= 61; z += 3) {
            c.bamboo(x, 0, z, 5 + (x + z) % 3);
         }
      }

      for (int x = 31; x <= 46; x += 3) {
         for (int z = 52; z <= 61; z += 3) {
            c.bamboo(x, 0, z, 5 + (x + z) % 3);
         }
      }

      seal(c, 24, 0, 33);
      people(c, 1, 24, 17);
      gate(c, s);
      disciples(c, 22, 25, 26, 25, 23, 42, 26, 48, 29, 55);
   }
}
