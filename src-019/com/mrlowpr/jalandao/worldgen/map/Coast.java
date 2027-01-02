package com.mrlowpr.jalandao.worldgen.map;

public final class Coast {
   private static final int HALF_DEPTH = 32;
   private static final int LIMIT = 768;

   private Coast() {
   }

   public static Coast.Gate choose(int var0, int var1, Coast.Water var2) {
      Coast.Facing var3 = Coast.Facing.SOUTH;
      int var4 = Integer.MAX_VALUE;

      for (Coast.Facing var8 : Coast.Facing.values()) {
         for (byte var9 = 8; var9 <= 768 && var9 < var4; var9 += 16) {
            if (dry(var0, var1, var8, var9, var2) && dry(var0, var1, var8, var9 + 24, var2)) {
               var3 = var8;
               var4 = var9;
            }
         }

         if (var4 == 8) {
            break;
         }
      }

      return new Coast.Gate(var3, var4 != Integer.MAX_VALUE && var4 != 8 ? var4 : 0);
   }

   private static boolean dry(int var0, int var1, Coast.Facing var2, int var3, Coast.Water var4) {
      return !var4.at(var0 + var2.x(0, 32 + var3), var1 + var2.z(0, 32 + var3));
   }

   public static enum Facing {
      SOUTH,
      NORTH,
      EAST,
      WEST;

      public int x(int var1, int var2) {
         return switch (this) {
            case SOUTH -> var1;
            case NORTH -> -var1;
            case EAST -> var2;
            case WEST -> -var2;
         };
      }

      public int z(int var1, int var2) {
         return switch (this) {
            case SOUTH -> var2;
            case NORTH -> -var2;
            case EAST -> -var1;
            case WEST -> var1;
         };
      }

      public boolean sideways() {
         return this == EAST || this == WEST;
      }

      public String turn(String var1) {
         int var2 = var1.indexOf("facing=");
         if (var2 >= 0 && this != SOUTH) {
            int var3 = var2 + 7;
            int var4 = var3;

            while (var4 < var1.length() && Character.isLetter(var1.charAt(var4))) {
               var4++;
            }

            byte var5 = 0;
            byte var6 = 0;
            String var7 = var1.substring(var3, var4);
            switch (var7) {
               case "south":
                  var6 = 1;
                  break;
               case "north":
                  var6 = -1;
                  break;
               case "east":
                  var5 = 1;
                  break;
               case "west":
                  var5 = -1;
                  break;
               default:
                  return var1;
            }

            int var10 = this.x(var5, var6);
            int var11 = this.z(var5, var6);
            String var9 = var11 > 0 ? "south" : (var11 < 0 ? "north" : (var10 > 0 ? "east" : "west"));
            return var1.substring(0, var3) + var9 + var1.substring(var4);
         } else {
            return var1;
         }
      }
   }

   public static record Gate(Coast.Facing facing, int bridge) {
   }

   public interface Water {
      boolean at(int var1, int var2);
   }
}
