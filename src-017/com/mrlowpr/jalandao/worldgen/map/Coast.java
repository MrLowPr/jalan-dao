package com.mrlowpr.jalandao.worldgen.map;

public final class Coast {
   private static final int HALF_DEPTH = 32;
   private static final int LIMIT = 768;

   private Coast() {
   }

   public static Coast.Gate choose(int cx, int cz, Coast.Water water) {
      Coast.Facing best = Coast.Facing.SOUTH;
      int shortest = Integer.MAX_VALUE;

      for (Coast.Facing facing : Coast.Facing.values()) {
         for (int d = 8; d <= 768 && d < shortest; d += 16) {
            if (dry(cx, cz, facing, d, water) && dry(cx, cz, facing, d + 24, water)) {
               best = facing;
               shortest = d;
            }
         }

         if (shortest == 8) {
            break;
         }
      }

      return new Coast.Gate(best, shortest != Integer.MAX_VALUE && shortest != 8 ? shortest : 0);
   }

   private static boolean dry(int cx, int cz, Coast.Facing facing, int d, Coast.Water water) {
      return !water.at(cx + facing.x(0, 32 + d), cz + facing.z(0, 32 + d));
   }

   public static enum Facing {
      SOUTH,
      NORTH,
      EAST,
      WEST;

      public int x(int dx, int dz) {
         return switch (this) {
            case SOUTH -> dx;
            case NORTH -> -dx;
            case EAST -> dz;
            case WEST -> -dz;
         };
      }

      public int z(int dx, int dz) {
         return switch (this) {
            case SOUTH -> dz;
            case NORTH -> -dz;
            case EAST -> -dx;
            case WEST -> dx;
         };
      }

      public boolean sideways() {
         return this == EAST || this == WEST;
      }

      public String turn(String block) {
         int at = block.indexOf("facing=");
         if (at >= 0 && this != SOUTH) {
            int start = at + 7;
            int end = start;

            while (end < block.length() && Character.isLetter(block.charAt(end))) {
               end++;
            }

            int dx = 0;
            int dz = 0;
            String nx = block.substring(start, end);
            switch (nx) {
               case "south":
                  dz = 1;
                  break;
               case "north":
                  dz = -1;
                  break;
               case "east":
                  dx = 1;
                  break;
               case "west":
                  dx = -1;
                  break;
               default:
                  return block;
            }

            int nx = this.x(dx, dz);
            int nz = this.z(dx, dz);
            String name = nz > 0 ? "south" : (nz < 0 ? "north" : (nx > 0 ? "east" : "west"));
            return block.substring(0, start) + name + block.substring(end);
         } else {
            return block;
         }
      }
   }

   public static record Gate(Coast.Facing facing, int bridge) {
   }

   public interface Water {
      boolean at(int var1, int var2);
   }
}
