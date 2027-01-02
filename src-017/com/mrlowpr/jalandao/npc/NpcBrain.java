package com.mrlowpr.jalandao.npc;

import java.util.function.Function;
import java.util.function.Predicate;

public final class NpcBrain {
   private static final NpcBrain.Node TREE = select(
      when(c -> c.customer, leaf(NpcBrain.Activity.SERVE)),
      when(
         c -> c.threatened,
         select(
            when(c -> c.health < 0.3F && !c.dueling && (!c.hostile || !c.threatIsPlayer), leaf(NpcBrain.Activity.FLEE)),
            when(NpcBrain.Context::fights, leaf(NpcBrain.Activity.FIGHT)),
            leaf(NpcBrain.Activity.FLEE)
         )
      ),
      when(c -> c.health < 0.8F && c.fights(), leaf(NpcBrain.Activity.MEDITATE)),
      when(c -> c.playerNear && !c.hostile, leaf(NpcBrain.Activity.SERVE)),
      when(c -> c.night && !c.hostile, select(when(NpcBrain.Context::fights, leaf(NpcBrain.Activity.MEDITATE)), leaf(NpcBrain.Activity.REST))),
      NpcBrain::leisure
   );

   private static NpcBrain.Node leaf(NpcBrain.Activity activity) {
      return c -> activity;
   }

   private static NpcBrain.Node when(Predicate<NpcBrain.Context> condition, NpcBrain.Node child) {
      return c -> condition.test(c) ? child.apply(c) : null;
   }

   private static NpcBrain.Node select(NpcBrain.Node... children) {
      return c -> {
         for (NpcBrain.Node child : children) {
            NpcBrain.Activity result = child.apply(c);
            if (result != null) {
               return result;
            }
         }

         return null;
      };
   }

   private static NpcBrain.Activity leisure(NpcBrain.Context c) {
      NpcBrain.Activity[] options = new NpcBrain.Activity[]{
         NpcBrain.Activity.MARKET, NpcBrain.Activity.BOARD, NpcBrain.Activity.CHAT, NpcBrain.Activity.MEDITATE, NpcBrain.Activity.FLY, NpcBrain.Activity.WALK
      };
      double[] weights = new double[]{
         c.marketNear && !c.trader && !c.hostile ? 2.0 : 0.0,
         c.boardNear && c.questGiver ? 2.0 : 0.0,
         c.companionNear ? 1.5 : 0.0,
         c.fights() ? 2.5 : 0.0,
         c.flightReady ? 1.0 : 0.0,
         3.0
      };
      double total = 0.0;

      for (double w : weights) {
         total += w;
      }

      double at = c.roll * total;

      for (int i = 0; i < options.length; i++) {
         at -= weights[i];
         if (at < 0.0) {
            return options[i];
         }
      }

      return NpcBrain.Activity.WALK;
   }

   private NpcBrain() {
   }

   public static NpcBrain.Activity decide(NpcBrain.Context context) {
      return TREE.apply(context);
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
