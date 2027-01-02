package com.mrlowpr.jalandao.cultivation;

import java.util.Locale;

public enum Element {
   METAL,
   WOOD,
   WATER,
   FIRE,
   EARTH,
   LIGHTNING,
   ICE;

   public String key() {
      return "element.jalandao." + this.name().toLowerCase(Locale.ROOT);
   }
}
