package com.mrlowpr.jalandao.npc;

import java.util.function.Function;
import java.util.function.Predicate;

public final class NpcBrain {
   private static final NpcBrain.Node TREE = select(
      when(var0 -> var0.customer, leaf(NpcBrain.Activity.SERVE)),
      when(
         var0 -> var0.threatened,
         select(
            when(var0 -> var0.health < 0.3F && !var0.dueling && (!var0.hostile || !var0.threatIsPlayer), leaf(NpcBrain.Activity.FLEE)),
            when(NpcBrain.Context::fights, leaf(NpcBrain.Activity.FIGHT)),
            leaf(NpcBrain.Activity.FLEE)
         )
      ),
      when(var0 -> var0.health < 0.8F && var0.fights(), leaf(NpcBrain.Activity.MEDITATE)),
      when(var0 -> var0.playerNear && !var0.hostile, leaf(NpcBrain.Activity.SERVE)),
      when(var0 -> var0.night && !var0.hostile, select(when(NpcBrain.Context::fights, leaf(NpcBrain.Activity.MEDITATE)), leaf(NpcBrain.Activity.REST))),
      NpcBrain::leisure
   );

   private static NpcBrain.Node leaf(NpcBrain.Activity var0) {
      return var1 -> var0;
   }

   private static NpcBrain.Node when(Predicate<NpcBrain.Context> var0, NpcBrain.Node var1) {
      return var2 -> var0.test(var2) ? var1.apply(var2) : null;
   }

   private static NpcBrain.Node select(NpcBrain.Node... var0) {
      return var1 -> {
         for (NpcBrain.Node var5 : var0) {
            NpcBrain.Activity var6 = var5.apply(var1);
            if (var6 != null) {
               return var6;
            }
         }

         return null;
      };
   }

   private static NpcBrain.Activity leisure(NpcBrain.Context var0) {
      NpcBrain.Activity[] var1 = new NpcBrain.Activity[]{
         NpcBrain.Activity.MARKET, NpcBrain.Activity.BOARD, NpcBrain.Activity.CHAT, NpcBrain.Activity.MEDITATE, NpcBrain.Activity.FLY, NpcBrain.Activity.WALK
      };
      double[] var2 = new double[]{
         var0.marketNear && !var0.trader && !var0.hostile ? 2.0 : 0.0,
         var0.boardNear && var0.questGiver ? 2.0 : 0.0,
         var0.companionNear ? 1.5 : 0.0,
         var0.fights() ? 2.5 : 0.0,
         var0.flightReady ? 1.0 : 0.0,
         3.0
      };
      double var3 = 0.0;

      for (double var8 : var2) {
         var3 += var8;
      }

      double var10 = var0.roll * var3;

      for (int var11 = 0; var11 < var1.length; var11++) {
         var10 -= var2[var11];
         if (var10 < 0.0) {
            return var1[var11];
         }
      }

      return NpcBrain.Activity.WALK;
   }

   private NpcBrain() {
   }

   public static NpcBrain.Activity decide(NpcBrain.Context var0) {
      return TREE.apply(var0);
   }

   public static enum Activity {
      SERVE,
      FIGHT,
      FLEE,
      MEDITATE,
      REST,
      MARKET,
      BOARD,
      CHAT,
      FLY,
      WALK;
   }

   public static final class Context {
      public float health = 1.0F;
      public boolean mortal;
      public boolean hostile;
      public boolean trader;
      public boolean questGiver;
      public boolean dueling;
      public boolean customer;
      public boolean threatened;
      public boolean threatIsPlayer;
      public boolean playerNear;
      public boolean night;
      public boolean marketNear;
      public boolean boardNear;
      public boolean companionNear;
      public boolean flightReady;
      public double roll;

      boolean fights() {
         return !this.mortal;
      }
   }

   interface Node extends Function<NpcBrain.Context, NpcBrain.Activity> {
   }
}
