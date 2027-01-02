package com.mrlowpr.jalandao.cultivation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public record SpiritRoot(int mask) {
   public static SpiritRoot roll(Random random) {
      int r = random.nextInt(100);
      if (r < 4) {
         return of(Element.LIGHTNING);
      } else if (r < 8) {
         return of(Element.ICE);
      } else {
         int count = r < 18 ? 1 : (r < 42 ? 2 : (r < 68 ? 3 : (r < 86 ? 4 : 5)));
         List<Element> five = new ArrayList<>(List.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE, Element.EARTH));
         Collections.shuffle(five, random);
         int mask = 0;

         for (int i = 0; i < count; i++) {
            mask |= 1 << five.get(i).ordinal();
         }

         return new SpiritRoot(mask);
      }
   }

   public static SpiritRoot of(Element... elements) {
      int mask = 0;

      for (Element e : elements) {
         mask |= 1 << e.ordinal();
      }

      return new SpiritRoot(mask);
   }

   public boolean has(Element e) {
      return (this.mask & 1 << e.ordinal()) != 0;
   }

   public List<Element> elements() {
      List<Element> out = new ArrayList<>();

      for (Element e : Element.values()) {
         if (this.has(e)) {
            out.add(e);
         }
      }

      return out;
   }

   public boolean mutated() {
      return this.has(Element.LIGHTNING) || this.has(Element.ICE);
   }

   public String gradeKey() {
      return this.mutated() ? "root.jalandao.mutated" : "root.jalandao.grade" + Math.max(1, Integer.bitCount(this.mask));
   }

   public double speed() {
      if (this.mutated()) {
         return 2.2;
      } else {
         return switch (Integer.bitCount(this.mask)) {
            case 1 -> 2.0;
            case 2 -> 1.5;
            case 3 -> 1.2;
            case 4 -> 1.0;
            default -> 0.8;
         };
      }
   }

   public double breakthroughBonus() {
      if (this.mutated()) {
         return 0.12;
      } else {
         return switch (Integer.bitCount(this.mask)) {
            case 1 -> 0.15;
            case 2 -> 0.08;
            case 3 -> 0.04;
            default -> 0.0;
         };
      }
   }
}
