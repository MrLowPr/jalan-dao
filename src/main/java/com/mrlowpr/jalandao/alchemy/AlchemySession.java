package com.mrlowpr.jalandao.alchemy;

/**
 * Satu racikan: masukkan bahan sesuai urutan, lalu jaga api di zona yang bergerak.
 * Dihitung di server; client hanya mengirim tombol. Tidak memakai kelas Minecraft.
 */
public final class AlchemySession {
    public static final int WARMUP_TICKS = 30;
    public static final int FIRE_TICKS = 200;
    public static final int MAX_MISTAKES = 3;
    public static final double HALF_ZONE = 14;

    public enum Outcome { PERFECT, LOW, LOST, EXPLODED, RUINED }

    public final PillRecipe recipe;
    private int step;
    private int mistakes;
    private int tick;
    private int inZone;
    private double heat = 20;
    private boolean fanning;
    private Outcome outcome;

    public AlchemySession(PillRecipe recipe) {
        this.recipe = recipe;
    }

    public void add(PillRecipe.Ingredient ingredient) {
        if (outcome != null || firing()) return;
        if (recipe.order.get(step) == ingredient) step++;
        else if (++mistakes >= MAX_MISTAKES) outcome = Outcome.RUINED;
    }

    public void fan(boolean held) {
        fanning = held;
    }

    /** Satu tick server. Mengembalikan hasil kalau racikan selesai, selain itu null. */
    public Outcome tick() {
        if (outcome != null || !firing()) return outcome;
        tick++;
        heat = Math.max(0, heat + (fanning ? 2.2 : -1.6));
        if (heat >= 100) return outcome = Outcome.EXPLODED;
        if (tick > WARMUP_TICKS && Math.abs(heat - zone()) <= HALF_ZONE) inZone++;
        if (tick >= WARMUP_TICKS + FIRE_TICKS) {
            double score = score();
            outcome = score >= 0.6 ? Outcome.PERFECT : score >= 0.3 ? Outcome.LOW : Outcome.LOST;
        }
        return outcome;
    }

    public boolean firing() {
        return step >= recipe.order.size();
    }

    /** Pusat zona api yang dikehendaki. */
    public double zone() {
        return 55 + 20 * Math.sin(tick / 25.0);
    }

    public double score() {
        return inZone / (double) FIRE_TICKS;
    }

    public double heat() {
        return heat;
    }

    public int step() {
        return step;
    }

    public int mistakes() {
        return mistakes;
    }

    public int remaining() {
        return Math.max(0, WARMUP_TICKS + FIRE_TICKS - tick);
    }

    public Outcome outcome() {
        return outcome;
    }
}
