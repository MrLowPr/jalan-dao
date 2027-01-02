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

   public static void column(MapPlan.Settlement s, int lx, int lz, CityShape.Out out) {
      int size = s.kind().size;
      int u = lx - size / 2;
      int v = lz - size / 2;
      boolean west = u < 0;
      boolean north = v < 0;
      int au = west ? -u - 1 : u;
      int av = north ? -v - 1 : v;
      boolean village = s.kind() == MapPlan.Kind.VILLAGE;
      int street = village ? 3 : 5;
      int half = size / 2;
      int edge = Math.max(au, av);
      if (edge >= half - 3) {
         out.set(0, "jalandao:dao_bricks");
         wall(village, Math.min(au, av), edge - (half - 3), au > av, west, north, out);
      } else {
         int hw = switch (s.kind()) {
            case CAPITAL -> 96;
            case CITY -> 52;
            case TOWN -> 36;
            case VILLAGE -> 18;
         };

         int hd = switch (s.kind()) {
            case CAPITAL -> 72;
            case CITY -> 40;
            case TOWN -> 28;
            case VILLAGE -> 14;
         };
         if (north && au < hw / 2 + 4 && av >= street && av < hd + 12) {
            palace(s, u + hw / 2, av - 8, hw, hd, au, av, out);
         } else if (au >= street && av >= street) {
            int a = au - street;
            int b = av - street;
            int i = a / 20;
            int j = b / 20;
            boolean fits = street + (i + 1) * 20 <= half - 5
               && street + (j + 1) * 20 <= half - 5
               && (!north || street + i * 20 >= hw / 2 + 4 || street + j * 20 >= hd + 12);
            int p = a % 20 - 2;
            int q = b % 20 - 2;
            if (fits && p >= 0 && p <= 15 && q >= 0 && q <= 15) {
               int mix = i * 73856093 ^ j * 19349663 ^ ((west ? 1 : 0) + (north ? 2 : 0) + 1) * 83492791 ^ s.x() * 31 + s.z();
               mix = (mix ^ mix >>> 16) * 73244475;
               int hash = Math.floorMod(mix ^ mix >>> 16, 100);
               CityShape.Lot lot = new CityShape.Lot(p, q, west, north, out);
               boolean resident = Math.floorMod(mix >>> 8, village ? 2 : 9) == 0;
               if (hash < 55) {
                  house(lot);
                  if (resident && p == 4 && q == 5) {
                     out.npc(1, hash % 2 == 0 ? "petani" : "pemburu");
                  }
               } else if (hash < 72) {
                  shop(lot);
                  if (resident && p == 7 && q == 7) {
                     out.npc(1, new String[]{"pedagang", "tabib", "pandai_artefak"}[hash % 3]);
                  }
               } else if (hash < 84) {
                  inn(lot);
                  if (resident && p == 10 && q == 5) {
                     out.npc(1, hash % 2 == 0 ? "pengembara" : "pendekar");
                  }
               } else {
                  garden(lot);
               }
            } else {
               out.set(0, fits ? "jalandao:courtyard_stone" : "jalandao:spirit_soil");
            }
         } else {
            out.set(0, au < street - 1 && av < street - 1 ? "jalandao:courtyard_stone" : "jalandao:polished_dao_stone");
            int along = Math.max(au, av);
            if (Math.min(au, av) == street - 1 && along % 16 == 8) {
               lamp(out, 1);
            }
         }
      }
   }

   private static void wall(boolean village, int along, int depth, boolean eastWest, boolean west, boolean north, CityShape.Out out) {
      int gate = village ? 3 : 5;
      if (along < gate) {
         out.set(0, "jalandao:courtyard_stone");
         if (!village) {
            out.set(7, "jalandao:crimson_planks");
            out.set(8, "jalandao:jade_tile");
            if (depth == 1) {
               out.set(9, "jalandao:jade_tile");
            }
         }
      } else if (along == gate) {
         for (int y = 1; y <= (village ? 3 : 8); y++) {
            out.set(y, "jalandao:crimson_pillar");
         }

         out.set(village ? 4 : 9, "jalandao:dao_lantern");
      } else if (village) {
         if (depth == 1) {
            out.set(1, "jalandao:dao_bricks");
         }
      } else {
         for (int y = 1; y <= 5; y++) {
            out.set(y, y == 5 ? "jalandao:carved_dao_stone" : "jalandao:dao_bricks");
         }

         if (depth != 1 && along % 2 == 0) {
            out.set(6, "jalandao:dao_bricks");
         }
      }
   }

   private static void lamp(CityShape.Out out, int y) {
      out.set(y, "jalandao:crimson_pillar");
      out.set(y + 1, "jalandao:crimson_pillar");
      out.set(y + 2, "jalandao:dao_lantern");
   }

   private static boolean shell(CityShape.Lot t, int floor, int height, boolean door) {
      int p = t.p;
      int q = t.q;
      if (p >= 1 && p <= 14 && q >= 2 && q <= 13) {
         boolean edge = p == 1 || p == 14 || q == 2 || q == 13;
         t.set(floor, edge ? "jalandao:dao_bricks" : "jalandao:crimson_planks");
         if (!edge) {
            return true;
         } else {
            boolean post = (p == 1 || p == 14) && (q == 2 || q == 13 || q == 8) || (q == 2 || q == 13) && (p == 5 || p == 10);

            for (int y = 1; y <= height; y++) {
               if (post) {
                  t.set(floor + y, "jalandao:crimson_pillar");
               } else if ((!door || q != 2 || p != 7 && p != 8 || y > 3) && (y != 2 || p != 3 && p != 12 && q != 5 && q != 11)) {
                  t.set(floor + y, "jalandao:cloud_wall");
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void house(CityShape.Lot t) {
      if (shell(t, 0, 4, true)) {
         int p = t.p;
         int q = t.q;
         if (q == 8 && p != 4 && p != 11 || p == 7 && q > 8) {
            for (int y = 1; y <= 4; y++) {
               t.set(y, "jalandao:cloud_wall");
            }
         } else if ((p == 2 || p == 13) && q == 3) {
            t.set(1, "jalandao:dao_lantern");
         } else if (p == 12 && q == 6) {
            t.set(1, "jalandao:dao_chest");
         } else if (q != 11 || p != 3 && p != 11) {
            if (q != 12 || p != 5 && p != 9) {
               if (p == 7 && q == 5) {
                  t.set(1, "jalandao:carved_dao_stone");
               }
            } else {
               t.set(1, "jalandao:scroll_shelf");
            }
         } else {
            t.set(1, "jalandao:meditation_mat");
         }
      }

      t.roof(0, 1, 15, 14, 5, "jalandao:jade_tile");
   }

   private static void shop(CityShape.Lot t) {
      int p = t.p;
      int q = t.q;
      if (q == 2 && p > 1 && p < 14) {
         t.set(0, "jalandao:dao_bricks");
         if (p == 5 || p == 10) {
            for (int y = 1; y <= 4; y++) {
               t.set(y, "jalandao:crimson_pillar");
            }
         }

         if (p == 3 || p == 12) {
            t.set(4, "jalandao:dao_lantern");
         }

         if (p == 3 || p == 12) {
            t.set(5, "jalandao:crimson_planks");
         }
      } else if (shell(t, 0, 4, false)) {
         if (q == 5 && p >= 4 && p <= 11) {
            t.set(1, "jalandao:carved_dao_stone");
         } else if (q == 9 && p != 3) {
            for (int y = 1; y <= 4; y++) {
               t.set(y, "jalandao:cloud_wall");
            }
         } else if (q == 12 && p >= 3 && p <= 12) {
            t.set(1, "jalandao:scroll_shelf");
            t.set(2, "jalandao:scroll_shelf");
         } else if (q == 10 && (p == 5 || p == 10)) {
            t.set(1, "jalandao:dao_chest");
         }
      }

      t.roof(0, 1, 15, 14, 5, "jalandao:crimson_tile");
   }

   private static void inn(CityShape.Lot t) {
      int p = t.p;
      int q = t.q;
      boolean stairwell = p == 2 && q >= 5 && q <= 8;
      if (shell(t, 0, 4, true)) {
         if ((p == 5 || p == 10) && (q == 6 || q == 10)) {
            t.set(1, "jalandao:carved_dao_stone");
         }

         if (p == 13 && (q == 3 || q == 12)) {
            t.set(1, "jalandao:dao_lantern");
         }

         if (p == 2 && q >= 5 && q <= 8) {
            t.set(q - 4, stairs(t.north));
         }
      }

      if (p >= 1 && p <= 14 && q >= 2 && q <= 13) {
         if (p != 1 && p != 14 && q != 2 && q != 13) {
            if (p == 2 && q == 9) {
               t.set(5, stairs(t.north));
            } else if (!stairwell) {
               t.set(5, "jalandao:crimson_planks");
            }

            boolean divider = p == 7 && q != 5 && q != 11 || q == 8 && p != 2 && p != 4 && p != 11;
            if (divider) {
               for (int y = 6; y <= 9; y++) {
                  t.set(y, "jalandao:cloud_wall");
               }
            } else if (p != 12 && p != 4 || q != 4 && q != 11) {
               if (p == 13 && (q == 3 || q == 12)) {
                  t.set(6, "jalandao:dao_lantern");
               }
            } else {
               t.set(6, "jalandao:meditation_mat");
            }
         } else {
            boolean post = (p == 1 || p == 14) && (q == 2 || q == 13) || (q == 2 || q == 13) && (p == 5 || p == 10);

            for (int y = 5; y <= 9; y++) {
               if (post) {
                  t.set(y, "jalandao:crimson_pillar");
               } else if (y != 7 || p % 3 != 0 && q % 3 != 0) {
                  t.set(y, y == 5 ? "jalandao:crimson_planks" : "jalandao:cloud_wall");
               }
            }
         }
      }

      t.roof(0, 1, 15, 14, 10, "jalandao:jade_tile");
   }

   private static String stairs(boolean north) {
      return "jalandao:crimson_tile_stairs[facing=" + (north ? "north" : "south") + "]";
   }

   private static void garden(CityShape.Lot t) {
      int p = t.p;
      int q = t.q;
      t.set(0, "jalandao:spirit_soil");
      if (p >= 3 && p <= 9 && q >= 3 && q <= 9) {
         t.set(0, p != 3 && p != 9 && q != 3 && q != 9 ? "minecraft:water" : "jalandao:jade_slate");
      }

      int dx = Math.abs(p - 12);
      int dz = Math.abs(q - 12);
      if (dx + dz <= 3) {
         if (dx + dz <= 2) {
            t.set(5, "jalandao:spirit_leaves[persistent=true]");
         }

         t.set(4, "jalandao:spirit_leaves[persistent=true]");
      }

      if (dx == 0 && dz == 0) {
         for (int y = 1; y <= 4; y++) {
            t.set(y, "jalandao:blossom_trunk");
         }
      }
   }

   private static void palace(MapPlan.Settlement s, int x, int z, int w, int d, int au, int av, CityShape.Out out) {
      if (x >= 0 && x < w && z >= 0 && z < d) {
         int height = s.kind() == MapPlan.Kind.CAPITAL ? 10 : (s.kind() == MapPlan.Kind.VILLAGE ? 4 : 7);
         int side = w / 4;
         int back = d * 2 / 3;
         boolean edge = x == 0 || x == w - 1 || z == 0 || z == d - 1;
         out.set(0, edge ? "jalandao:carved_dao_stone" : "jalandao:crimson_planks");
         boolean divider = !edge && (x == side || x == w - 1 - side) && (z <= d / 4 || z >= d / 4 + 4)
            || !edge && z == back && x > side && x < w - 1 - side && Math.abs(x - w / 2) > 2;
         if (!edge && !divider) {
            if (x > side && x < w - 1 - side && (x - side) % 7 == 3 && z % 7 == 4 && z < back) {
               for (int y = 1; y <= height; y++) {
                  out.set(y, y == height ? "jalandao:dao_lantern" : "jalandao:crimson_pillar");
               }
            } else if (z == back + (d - back) / 2 && x == w / 2) {
               out.set(1, "jalandao:gilded_plaque");
               out.set(2, "jalandao:gilded_plaque");
            } else if (z == d - 2 && x > side && x < w - 1 - side) {
               out.set(1, "jalandao:scroll_shelf");
               out.set(2, "jalandao:scroll_shelf");
            } else if ((x < side || x > w - 1 - side) && x % 5 == 2 && z % 6 == 3) {
               out.set(1, z > d / 2 ? "jalandao:dao_chest" : "jalandao:meditation_mat");
            } else if ((x == 2 || x == w - 3) && z % 8 == 2) {
               out.set(1, "jalandao:dao_lantern");
            }
         } else {
            for (int y = 1; y <= height; y++) {
               if (!edge || x % 6 != 0 && z % 6 != 0 && x != w - 1 && z != d - 1) {
                  if ((z != 0 || Math.abs(x - w / 2) > 2 || y > 4) && (!edge || y != 3 || (x + z) % 3 != 0)) {
                     out.set(y, "jalandao:cloud_wall");
                  }
               } else {
                  out.set(y, "jalandao:crimson_pillar");
               }
            }
         }

         if (z == 4 && Math.abs(x - w / 2) == 5) {
            out.npc(1, "penjaga");
         }

         if (z == back + 2 && x == w / 2 && s.kind() != MapPlan.Kind.VILLAGE) {
            out.npc(1, "tetua");
         }

         int dx = Math.min(x, w - 1 - x);
         int dz = Math.min(z, d - 1 - z);
         int layer = Math.min(Math.min(dx, dz) / 2, 6);
         out.set(height + 1 + layer, "jalandao:jade_tile");
         if (layer > 0 && Math.min(dx, dz) % 2 == 0) {
            out.set(height + layer, "jalandao:jade_tile");
         }
      } else {
         out.set(0, au % 6 != 0 && av % 6 != 0 ? "jalandao:courtyard_stone" : "jalandao:polished_dao_stone");
      }
   }

   private static record Lot(int p, int q, boolean west, boolean north, CityShape.Out out) {
      void set(int y, String block) {
         this.out.set(y, block);
      }

      void roof(int x1, int z1, int x2, int z2, int y, String tile) {
         if (this.p >= x1 && this.p <= x2 && this.q >= z1 && this.q <= z2) {
            int dx = Math.min(this.p - x1, x2 - this.p);
            int dz = Math.min(this.q - z1, z2 - this.q);
            int layer = Math.min(Math.min(dx, dz), 4);
            if (layer == 4) {
               this.out.set(y + 4, tile);
            } else {
               String facing = dz <= dx
                  ? (this.q - z1 <= z2 - this.q != this.north ? "south" : "north")
                  : (this.p - x1 <= x2 - this.p != this.west ? "east" : "west");
               this.out.set(y + layer, dx == dz ? tile : tile + "_stairs[facing=" + facing + "]");
            }
         }
      }
   }

   public interface Out {
      void set(int var1, String var2);

      default void npc(int y, String kind) {
      }
   }
}
