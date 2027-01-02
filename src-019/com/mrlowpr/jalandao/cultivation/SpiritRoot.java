package com.mrlowpr.jalandao.cultivation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public record SpiritRoot(int mask) {
   public static SpiritRoot roll(Random var0) {
      int var1 = var0.nextInt(100);
      if (var1 < 4) {
         return of(Element.LIGHTNING);
      } else if (var1 < 8) {
         return of(Element.ICE);
      } else {
         int var2 = var1 < 18 ? 1 : (var1 < 42 ? 2 : (var1 < 68 ? 3 : (var1 < 86 ? 4 : 5)));
         ArrayList var3 = new ArrayList<>(List.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE, Element.EARTH));
         Collections.shuffle(var3, var0);
         int var4 = 0;

         for (int var5 = 0; var5 < var2; var5++) {
            var4 |= 1 << ((Element)var3.get(var5)).ordinal();
         }

         return new SpiritRoot(var4);
      }
   }

   public static SpiritRoot of(Element... var0) {
      int var1 = 0;

      for (Element var5 : var0) {
         var1 |= 1 << var5.ordinal();
      }

      return new SpiritRoot(var1);
   }

   public boolean has(Element var1) {
      return (this.mask & 1 << var1.ordinal()) != 0;
   }

   public List<Element> elements() {
      ArrayList var1 = new ArrayList();

      for (Element var5 : Element.values()) {
         if (this.has(var5)) {
            var1.add(var5);
         }
      }

      return var1;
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
