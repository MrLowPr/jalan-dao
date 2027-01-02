package com.mrlowpr.jalandao.alchemy;

import java.util.List;

public enum PillRecipe {
   QI(3, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.STONE),
   FOUNDATION(2, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.STONE),
   CORE(1, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.GRASS, PillRecipe.Ingredient.CORE, PillRecipe.Ingredient.STONE, PillRecipe.Ingredient.GRASS);

   public final int yield;
   public final List<PillRecipe.Ingredient> order;

   private PillRecipe(int yield, PillRecipe.Ingredient... order) {
      this.yield = yield;
      this.order = List.of(order);
   }

   public int count(PillRecipe.Ingredient ingredient) {
      return (int)this.order.stream().filter(i -> i == ingredient).count();
   }

   public static enum Ingredient {
      GRASS,
      CORE,
      STONE;
   }
}
