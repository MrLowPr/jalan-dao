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
      List<MapPlan.Settlement> out = new ArrayList<>();
      out.add(new MapPlan.Settlement("Yuan", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.CAPITAL, 0, -2200));
      out.add(new MapPlan.Settlement("Tang", "Leize", "Great Tang Empire", MapPlan.Kind.CAPITAL, 0, -10500));
      kingdom(out, "Tianyang", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.CITY, 1600, -1400);
      kingdom(out, "Yunmeng", "Shenzhou", "Great Yuan Empire", MapPlan.Kind.TOWN, -1500, 1300);
      kingdom(out, "Canglan", "Qinglong", "Great Yuan Empire", MapPlan.Kind.CITY, 4300, 0);
      kingdom(out, "Chiyang", "Chiyan", "Great Yuan Empire", MapPlan.Kind.CITY, 0, 4300);
      kingdom(out, "Huayun", "Xuanbing", "Great Yuan Empire", MapPlan.Kind.TOWN, 0, -4500);
      kingdom(out, "Qingfeng", "Jinsha", "Great Yuan Empire", MapPlan.Kind.TOWN, -4300, 0);
      kingdom(out, "Ximen", "Fenglan", "Great Tang Empire", MapPlan.Kind.CITY, -3200, -10200);
      kingdom(out, "Beixue", "Houtu", "Great Tang Empire", MapPlan.Kind.CITY, 3200, -10200);
      kingdom(out, "Hanbing", "Leize", "Great Tang Empire", MapPlan.Kind.TOWN, -1100, -12200);
      kingdom(out, "Tieyan", "Leize", "Great Tang Empire", MapPlan.Kind.TOWN, 1100, -12200);
      return List.copyOf(out);
   }

   private static void kingdom(List<MapPlan.Settlement> out, String name, String continent, String empire, MapPlan.Kind seat, int x, int z) {
      out.add(new MapPlan.Settlement(name, continent, empire, seat, x, z));
      out.add(new MapPlan.Settlement(name + " Timur", continent, empire, MapPlan.Kind.VILLAGE, x + 520, z + 340));
      out.add(new MapPlan.Settlement(name + " Barat", continent, empire, MapPlan.Kind.VILLAGE, x - 520, z + 340));
   }

   public static MapPlan.Settlement settlementAt(int x, int z) {
      for (MapPlan.Settlement s : SETTLEMENTS) {
         if (s.contains(x, z)) {
            return s;
         }
      }

      return null;
   }

   public static List<MapPlan.Segment> roads(long seed, Function<SectLayout.Place, Coast.Gate> gates) {
      List<MapPlan.Segment> out = new ArrayList<>();
      MapPlan.Settlement yuan = SETTLEMENTS.get(0);
      MapPlan.Settlement tang = SETTLEMENTS.get(1);
      link(out, yuan.x(), yuan.z(), yuan, tang);
      MapPlan.Settlement seat = null;

      for (MapPlan.Settlement s : SETTLEMENTS.subList(2, SETTLEMENTS.size())) {
         if (s.kind() != MapPlan.Kind.VILLAGE) {
            seat = s;
            link(out, s.x(), s.z(), s, s.empire().equals("Great Yuan Empire") ? yuan : tang);
         } else {
            link(out, s.x(), s.z(), s, seat);
         }
      }

      for (SectLayout.Place sect : SectLayout.all(seed)) {
         sectRoad(out, sect, gates.apply(sect));
      }

      return out;
   }

   private static void sectRoad(List<MapPlan.Segment> out, SectLayout.Place sect, Coast.Gate gate) {
      Coast.Facing f = gate.facing();
      int reach = 32 + Math.max(16, gate.bridge() + 24);
      int x = sect.x() + f.x(0, reach);
      int z = sect.z() + f.z(0, reach);
      out.add(new MapPlan.Segment(sect.x() + f.x(0, 30), sect.z() + f.z(0, 30), x, z));
      MapPlan.Settlement near = null;

      for (MapPlan.Settlement s : SETTLEMENTS) {
         if (near == null || distance(s, sect) < distance(near, sect)) {
            near = s;
         }
      }

      int[] end = gate(near, x, z);
      if (crosses(sect, x, z, end[0], end[1])) {
         int side = (end[0] - sect.x()) * f.x(1, 0) + (end[1] - sect.z()) * f.z(1, 0) < 0 ? -1 : 1;
         int x1 = sect.x() + f.x(side * 56, reach);
         int z1 = sect.z() + f.z(side * 56, reach);
         out.add(new MapPlan.Segment(x, z, x1, z1));
         x = x1;
         z = z1;
         end = gate(near, x1, z1);
         if (crosses(sect, x1, z1, end[0], end[1])) {
            int x2 = sect.x() + f.x(side * 56, -56);
            int z2 = sect.z() + f.z(side * 56, -56);
            out.add(new MapPlan.Segment(x1, z1, x2, z2));
            x = x2;
            z = z2;
         }
      }

      link(out, x, z, null, near);
   }

   private static boolean crosses(SectLayout.Place sect, int x1, int z1, int x2, int z2) {
      int steps = (int)Math.hypot((double)(x2 - x1), (double)(z2 - z1)) / 4 + 1;

      for (int i = 0; i <= steps; i++) {
         if (Math.abs(x1 + (x2 - x1) * i / steps - sect.x()) <= 38 && Math.abs(z1 + (z2 - z1) * i / steps - sect.z()) <= 38) {
            return true;
         }
      }

      return false;
   }

   private static double distance(MapPlan.Settlement s, SectLayout.Place p) {
      return Math.hypot((double)(s.x() - p.x()), (double)(s.z() - p.z()));
   }

   private static void link(List<MapPlan.Segment> out, int x, int z, MapPlan.Settlement from, MapPlan.Settlement to) {
      if (from != null) {
         int[] start = gate(from, to.x(), to.z());
         x = start[0];
         z = start[1];
      }

      int[] end = gate(to, x, z);
      out.add(new MapPlan.Segment(x, z, end[0], end[1]));
   }

   private static int[] gate(MapPlan.Settlement s, int towardX, int towardZ) {
      int dx = towardX - s.x();
      int dz = towardZ - s.z();
      int half = s.kind().size / 2;
      return Math.abs(dx) > Math.abs(dz) ? new int[]{s.x() + (dx > 0 ? half : -half - 1), s.z()} : new int[]{s.x(), s.z() + (dz > 0 ? half : -half - 1)};
   }

   public static enum Kind {
      VILLAGE(96, "Desa"),
      TOWN(192, "Kota Distrik"),
      CITY(320, "Kota Prefektur"),
      CAPITAL(640, "Ibu Kota");

      public final int size;
      public final String label;

      private Kind(int size, String label) {
         this.size = size;
         this.label = label;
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

      public boolean contains(int bx, int bz) {
         return bx >= this.minX() && bz >= this.minZ() && bx < this.minX() + this.kind.size && bz < this.minZ() + this.kind.size;
      }

      public String title() {
         return this.kind.label + " " + this.name + " · " + this.continent + " · " + this.empire;
      }
   }
}
