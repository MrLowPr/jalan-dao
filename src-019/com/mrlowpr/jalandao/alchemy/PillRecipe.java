package com.mrlowpr.jalandao.alchemy;

import java.util.List;

public enum PillRecipe {
   QI(3, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.STONE),
   FOUNDATION(2, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.STONE),
   CORE(1, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.STONE, PillRecipe.Ingredient.GRASS);

   public final int yield;
   public final List<PillRecipe.Ingredient> order;

   private PillRecipe(int var3, PillRecipe.Ingredient... var4) {
      this.yield = var3;
      this.order = List.of(var4);
   }

   public int count(PillRecipe.Ingredient var1) {
      return (int)this.order.stream().filter(var1x -> var1x == var1).count();
   }

   public static enum Ingredient {
      GRASS,
      CORE,
      STONE;
   }
}
