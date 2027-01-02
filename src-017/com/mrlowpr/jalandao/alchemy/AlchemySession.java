package com.mrlowpr.jalandao.alchemy;

public final class AlchemySession {
   public static final int WARMUP_TICKS = 30;
   public static final int FIRE_TICKS = 200;
   public static final int MAX_MISTAKES = 3;
   public static final double HALF_ZONE = 14.0;
   public final PillRecipe recipe;
   private int step;
   private int mistakes;
   private int tick;
   private int inZone;
   private double heat = 20.0;
   private boolean fanning;
   private AlchemySession.Outcome outcome;

   public AlchemySession(PillRecipe recipe) {
      this.recipe = recipe;
   }

   public void add(PillRecipe.Ingredient ingredient) {
      if (this.outcome == null && !this.firing()) {
         if (this.recipe.order.get(this.step) == ingredient) {
            this.step++;
         } else if (++this.mistakes >= 3) {
            this.outcome = AlchemySession.Outcome.RUINED;
         }
      }
   }

   public void fan(boolean held) {
      this.fanning = held;
   }

   public AlchemySession.Outcome tick() {
      if (this.outcome == null && this.firing()) {
         this.tick++;
         this.heat = Math.max(0.0, this.heat + (this.fanning ? 2.2 : -1.6));
         if (this.heat >= 100.0) {
            return this.outcome = AlchemySession.Outcome.EXPLODED;
         } else {
            if (this.tick > 30 && Math.abs(this.heat - this.zone()) <= 14.0) {
               this.inZone++;
            }

            if (this.tick >= 230) {
               double score = this.score();
               this.outcome = score >= 0.6 ? AlchemySession.Outcome.PERFECT : (score >= 0.3 ? AlchemySession.Outcome.LOW : AlchemySession.Outcome.LOST);
            }

            return this.outcome;
         }
      } else {
         return this.outcome;
      }
   }

   public boolean firing() {
      return this.step >= this.recipe.order.size();
   }

   public double zone() {
      return 55.0 + 20.0 * Math.sin((double)this.tick / 25.0);
   }

   public double score() {
      return (double)this.inZone / 200.0;
   }

   public double heat() {
      return this.heat;
   }

   public int step() {
      return this.step;
   }

   public int mistakes() {
      return this.mistakes;
   }

   public int remaining() {
      return Math.max(0, 230 - this.tick);
   }

   public AlchemySession.Outcome outcome() {
      return this.outcome;
   }

   public static enum Outcome {
      PERFECT,
      LOW,
      LOST,
      EXPLODED,
      RUINED;
   }
}
