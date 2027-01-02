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

   public void set(int x, int y, int z, String block) {
      if (x >= 0 && x < 49 && z >= 0 && z < 65 && y >= 0) {
         this.blocks.put(new Canvas.Pos(x, y, z), block.indexOf(58) < 0 ? "jalandao:" + block : block);
      }
   }

   public void clear(int x, int y, int z) {
      this.blocks.remove(new Canvas.Pos(x, y, z));
   }

   public String get(int x, int y, int z) {
      return this.blocks.get(new Canvas.Pos(x, y, z));
   }

   public void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
      for (int x = x1; x <= x2; x++) {
         for (int y = y1; y <= y2; y++) {
            for (int z = z1; z <= z2; z++) {
               this.set(x, y, z, block);
            }
         }
      }
   }

   public void chest(int x, int y, int z, String table) {
      this.set(x, y, z, "dao_chest");
      this.loot.put(new Canvas.Pos(x, y, z), table);
   }

   public void npc(int x, int y, int z, String kind) {
      this.clear(x, y, z);
      this.clear(x, y + 1, z);
      this.npcs.add(new Canvas.Npc(new Canvas.Pos(x, y, z), kind));
   }

   public void lamp(int x, int y, int z, Canvas.Style s) {
      this.set(x, y + 1, z, s.pillar);
      this.set(x, y + 2, z, s.pillar);
      this.set(x, y + 3, z, s.lamp);
   }

   public void tree(int x, int y, int z) {
      for (int dy = 1; dy <= 4; dy++) {
         this.set(x, y + dy, z, "blossom_trunk");
      }

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            int d = Math.abs(dx) + Math.abs(dz);
            if (d <= 3) {
               this.set(x + dx, y + 4, z + dz, "spirit_leaves[persistent=true]");
            }

            if (d <= 2) {
               this.set(x + dx, y + 5, z + dz, "spirit_leaves[persistent=true]");
            }
         }
      }
   }

   public void bamboo(int x, int y, int z, int height) {
      for (int dy = 1; dy <= height; dy++) {
         this.set(x, y + dy, z, "bamboo_pillar");
      }

      this.set(x, y + height + 1, z, "spirit_leaves[persistent=true]");
   }

   public void pond(int x1, int z1, int x2, int z2, int y, String rim) {
      for (int x = x1; x <= x2; x++) {
         for (int z = z1; z <= z2; z++) {
            boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
            this.set(x, y, z, edge ? rim : "minecraft:water");
         }
      }
   }

   public void terrace(int x1, int z1, int x2, int z2, int y, int height, String side, String top) {
      this.fill(x1, y + 1, z1, x2, y + height, z2, side);
      this.fill(x1, y + height, z1, x2, y + height, z2, top);
      int mid = (x1 + x2) / 2;

      for (int step = 0; step < height; step++) {
         int z = z2 + height - step;

         for (int x = mid - 2; x <= mid + 2; x++) {
            this.fill(x, y + 1, z, x, y + step, z, side);
            this.set(x, y + step + 1, z, "dao_brick_stairs[facing=north]");
         }
      }
   }

   public void roof(int x1, int z1, int x2, int z2, int y, int layers, Canvas.Style s) {
      for (int layer = 0; layer < layers; layer++) {
         int ax = x1 + layer;
         int bx = x2 - layer;
         int az = z1 + layer;
         int bz = z2 - layer;
         if (ax > bx || az > bz) {
            return;
         }

         boolean last = layer == layers - 1;

         for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
               boolean edgeX = x == ax || x == bx;
               boolean edgeZ = z == az || z == bz;
               if (!last && (!edgeX || !edgeZ)) {
                  if (edgeZ) {
                     this.set(x, y + layer, z, s.stairs(z == az ? "south" : "north"));
                  } else if (edgeX) {
                     this.set(x, y + layer, z, s.stairs(x == ax ? "east" : "west"));
                  }
               } else {
                  this.set(x, y + layer, z, s.tile());
               }
            }
         }
      }

      for (int x : new int[]{x1, x2}) {
         for (int zx : new int[]{z1, z2}) {
            this.set(x, y + 1, zx, s.tile());
         }
      }
   }

   public void gable(int x1, int z1, int x2, int z2, int y, Canvas.Style s) {
      for (int layer = 0; z1 + layer <= z2 - layer; layer++) {
         int az = z1 + layer;
         int bz = z2 - layer;

         for (int x = x1; x <= x2; x++) {
            if (az == bz) {
               this.set(x, y + layer, az, s.tile());
            } else {
               this.set(x, y + layer, az, s.stairs("south"));
               this.set(x, y + layer, bz, s.stairs("north"));
            }
         }

         for (int z = az + 1; z < bz; z++) {
            this.set(x1 + 1, y + layer, z, s.wall);
            this.set(x2 - 1, y + layer, z, s.wall);
         }
      }
   }

   public static boolean inside(int dx, int dz, int r, int shape) {
      int ax = Math.abs(dx);
      int az = Math.abs(dz);

      return switch (shape) {
         case 0 -> dx * dx + dz * dz <= r * r + r;
         case 6 -> az <= r && ax + az / 2 <= r;
         case 8 -> ax <= r && az <= r && ax + az <= r + r / 2;
         default -> ax <= r && az <= r;
      };
   }

   public void disc(int cx, int y, int cz, int r, int shape, String block) {
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (inside(dx, dz, r, shape)) {
               this.set(cx + dx, y, cz + dz, block);
            }
         }
      }
   }

   public void dome(int cx, int y, int cz, int r, int shape, Canvas.Style s) {
      for (int layer = 0; r - layer * 2 >= 0; layer++) {
         this.disc(cx, y + layer, cz, r - layer * 2, shape, s.tile());
      }

      this.set(cx, y + r / 2 + 1, cz, s.lamp);
   }

   public void house(int x1, int z1, int x2, int z2, int y, int floors, char door, Canvas.Style s, Canvas.Room... rooms) {
      Canvas.Frame f = new Canvas.Frame(x1, z1, x2, z2, door);
      int w = f.width();
      int d = f.depth();
      int height = 5;

      for (int floor = 0; floor < floors; floor++) {
         int base = y + floor * height;
         int back = d / 2 + 1;

         for (int u = 0; u < w; u++) {
            for (int v = 0; v < d; v++) {
               int x = f.x(u, v);
               int z = f.z(u, v);
               boolean edge = u == 0 || v == 0 || u == w - 1 || v == d - 1;
               this.set(x, base, z, edge ? s.base : s.floor);

               for (int dy = 1; dy < height; dy++) {
                  this.clear(x, base + dy, z);
               }

               if (edge) {
                  boolean post = (u == 0 || u == w - 1) && (v == 0 || v == d - 1 || v == back) || (v == 0 || v == d - 1) && u % 5 == 0;
                  boolean doorway = floor == 0 && v == 0 && Math.abs(u - w / 2) <= 1;

                  for (int dy = 1; dy < height; dy++) {
                     if (post) {
                        this.set(x, base + dy, z, s.pillar);
                     } else if ((!doorway || dy > 3) && (dy != 2 || (u + v) % 3 != 1)) {
                        this.set(x, base + dy, z, s.wall);
                     }
                  }
               }
            }
         }

         for (int u = 1; u < w - 1; u++) {
            for (int dyx = 1; dyx < height; dyx++) {
               boolean gap = dyx <= 3 && (u == w / 4 + 1 || u == w - 2 - w / 4);
               if (!gap) {
                  this.set(f.x(u, back), base + dyx, f.z(u, back), s.wall);
               }
            }
         }

         for (int v = back + 1; v < d - 1; v++) {
            for (int dyxx = 1; dyxx < height; dyxx++) {
               this.set(f.x(w / 2, v), base + dyxx, f.z(w / 2, v), s.wall);
            }
         }

         this.furnish(f, 2, 2, w - 3, back - 2, base, room(rooms, floor * 3), s);
         this.furnish(f, 1, back + 1, w / 2 - 1, d - 2, base, room(rooms, floor * 3 + 1), s);
         this.furnish(f, w / 2 + 1, back + 1, w - 2, d - 2, base, room(rooms, floor * 3 + 2), s);
      }

      for (int floor = 0; floor + 1 < floors; floor++) {
         int base = y + floor * height;

         for (int step = 1; step <= height; step++) {
            int x = f.x(1, step);
            int z = f.z(1, step);

            for (int dyxx = step + 1; dyxx <= step + 3; dyxx++) {
               this.clear(x, base + dyxx, z);
            }

            this.set(x, base + step, z, s.stairs(f.inward()));
         }
      }

      int top = y + floors * height;

      for (int floor = 1; floor < floors; floor++) {
         int eave = y + floor * height;

         for (int x = x1 - 1; x <= x2 + 1; x++) {
            this.set(x, eave, z1 - 1, s.stairs("south"));
            this.set(x, eave, z2 + 1, s.stairs("north"));
         }

         for (int z = z1; z <= z2; z++) {
            this.set(x1 - 1, eave, z, s.stairs("east"));
            this.set(x2 + 1, eave, z, s.stairs("west"));
         }
      }

      this.roof(x1 - 1, z1 - 1, x2 + 1, z2 + 1, top, Math.min(5, Math.min(x2 - x1, z2 - z1) / 2 + 2), s);
   }

   private static Canvas.Room room(Canvas.Room[] rooms, int index) {
      return rooms[index % rooms.length];
   }

   private void furnish(Canvas.Frame f, int u1, int v1, int u2, int v2, int y, Canvas.Room room, Canvas.Style s) {
      if (u2 >= u1 && v2 >= v1) {
         int mid = (u1 + u2) / 2;

         for (int u = u1; u <= u2; u++) {
            for (int v = v1; v <= v2; v++) {
               int x = f.x(u, v);
               int z = f.z(u, v);
               boolean far = v == v2;
               boolean side = u == u1 || u == u2;
               boolean corner = side && (v == v1 || far);

               String item = switch (room) {
                  case HALL -> corner ? s.lamp : (far && u == mid ? "gilded_plaque" : ((u - u1) % 3 == 1 && (v - v1) % 3 == 1 ? "meditation_mat" : null));
                  case STUDY -> far ? "scroll_shelf" : (side && v % 2 == 0 ? "scroll_shelf" : (u == mid && v == (v1 + v2) / 2 ? "carved_dao_stone" : null));
                  case BEDS -> side && (v - v1) % 2 == 0 ? "meditation_mat" : (far && u == mid ? s.lamp : null);
                  case ALCHEMY -> far && (u - u1) % 2 == 0 ? "alchemy_furnace" : (corner ? s.lamp : null);
                  case ARMORY -> side && v % 2 == 0 ? "crimson_fence" : (far && u % 2 == 0 ? "crimson_fence" : null);
                  case SHRINE -> far && Math.abs(u - mid) <= 1
                  ? "gilded_plaque"
                  : (corner ? "spirit_crystal" : (u == mid && v == v2 - 2 ? "meditation_mat" : null));
                  case KITCHEN -> far ? (u % 2 == 0 ? "alchemy_furnace" : "crimson_planks") : (u == mid && v % 2 == 0 ? "carved_dao_stone" : null);
                  case TREASURE -> corner ? "spirit_crystal" : null;
               };
               if (item != null) {
                  this.set(x, y + 1, z, item);
               }
            }
         }

         if (room == Canvas.Room.ALCHEMY) {
            for (int u = u1; u <= u2; u++) {
               for (int v = v1; v <= v2; v++) {
                  this.set(f.x(u, v), y, f.z(u, v), "alchemy_floor");
               }
            }
         }

         if (room == Canvas.Room.TREASURE) {
            this.chest(f.x(mid, v2), y + 1, f.z(mid, v2), "sekte_pusaka");
         } else if (room == Canvas.Room.BEDS || room == Canvas.Room.ARMORY) {
            this.chest(f.x(mid, v2), y + 1, f.z(mid, v2), "sekte");
         }
      }
   }

   public void tower(int cx, int cz, int r, int y, int floors, int shape, Canvas.Style s, Canvas.Room... rooms) {
      int height = 5;

      for (int floor = 0; floor < floors; floor++) {
         int base = y + floor * height;

         for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
               if (inside(dx, dz, r, shape)) {
                  boolean edge = !inside(dx + 1, dz, r, shape)
                     || !inside(dx - 1, dz, r, shape)
                     || !inside(dx, dz + 1, r, shape)
                     || !inside(dx, dz - 1, r, shape);
                  this.set(cx + dx, base, cz + dz, edge ? s.base : s.floor);

                  for (int dy = 1; dy < height; dy++) {
                     this.clear(cx + dx, base + dy, cz + dz);
                     if (edge) {
                        if ((floor != 0 || dz <= 0 || Math.abs(dx) > 1 || dy > 3) && (dy != 2 || Math.floorMod(dx + dz, 3) != 0)) {
                           this.set(cx + dx, base + dy, cz + dz, Math.abs(dx) == Math.abs(dz) ? s.pillar : s.wall);
                        }
                     } else if (dz == -1 && (dy > 3 || Math.abs(dx) > 1)) {
                        this.set(cx + dx, base + dy, cz + dz, s.wall);
                     }
                  }
               }
            }
         }

         this.disc(cx, base + height, cz, r + 1, shape, s.tile());
         Canvas.Room room = room(rooms, floor);
         int back = -r + 2;

         this.set(cx, base + 1, cz + back, switch (room) {
            case HALL, BEDS -> "meditation_mat";
            case STUDY -> "scroll_shelf";
            case ALCHEMY, KITCHEN -> "alchemy_furnace";
            case ARMORY -> "crimson_fence";
            default -> "gilded_plaque";
         });
         this.set(cx - 1, base + 1, cz + back, room == Canvas.Room.STUDY ? "scroll_shelf" : s.lamp);
         this.set(cx + 1, base + 1, cz + back, room == Canvas.Room.STUDY ? "scroll_shelf" : s.lamp);
         if (room == Canvas.Room.TREASURE) {
            this.chest(cx + 2, base + 1, cz - 2, "sekte_pusaka");
         }

         this.set(cx, base + 1, cz + 2, "meditation_mat");
      }

      for (int floor = 0; floor + 1 < floors; floor++) {
         int base = y + floor * height;
         int x = cx + (floor % 2 == 0 ? r - 2 : -(r - 2));

         for (int step = 1; step <= height; step++) {
            int z = cz - 1 + Math.min(r - 1, height) - step + 1;

            for (int dyx = step + 1; dyx <= step + 3; dyx++) {
               this.clear(x, base + dyx, z);
            }

            this.set(x, base + step, z, s.stairs("north"));
         }
      }

      this.dome(cx, y + floors * height + 1, cz, r, shape, s);
   }

   private static record Frame(int x1, int z1, int x2, int z2, char door) {
      int width() {
         return this.door != 83 && this.door != 78 ? this.z2 - this.z1 + 1 : this.x2 - this.x1 + 1;
      }

      int depth() {
         return this.door != 83 && this.door != 78 ? this.x2 - this.x1 + 1 : this.z2 - this.z1 + 1;
      }

      int x(int u, int v) {
         return switch (this.door) {
            case 'E' -> this.x2 - v;
            case 'N', 'S' -> this.x1 + u;
            default -> this.x1 + v;
         };
      }

      int z(int u, int v) {
         return switch (this.door) {
            case 'N' -> this.z1 + v;
            case 'S' -> this.z2 - v;
            default -> this.z1 + u;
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

      public String stairs(String facing) {
         return this.tile() + "_stairs[facing=" + facing + "]";
      }
   }
}
