package com.mrlowpr.jalandao.alchemy;

import java.util.List;

/** Resep tungku: urutan bahan harus diikuti. Kelas ini sengaja tidak memakai kelas Minecraft. */
public enum PillRecipe {
    QI(3, Ingredient.GRASS, Ingredient.GRASS, Ingredient.STONE),
    FOUNDATION(2, Ingredient.GRASS, Ingredient.CORE, Ingredient.GRASS, Ingredient.STONE),
    CORE(1, Ingredient.CORE, Ingredient.GRASS, Ingredient.CORE, Ingredient.STONE, Ingredient.GRASS);

    public enum Ingredient { GRASS, CORE, STONE }

    /** Jumlah pil kalau racikan sempurna; mutu rendah menghasilkan satu. */
    public final int yield;
    public final List<Ingredient> order;

    PillRecipe(int yield, Ingredient... order) {
        this.yield = yield;
        this.order = List.of(order);
    }

    public int count(Ingredient ingredient) {
        return (int) order.stream().filter(i -> i == ingredient).count();
    }
}
