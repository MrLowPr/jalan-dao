package com.mrlowpr.jalandao.npc;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Pohon perilaku NPC (behavior tree). Murni Java, tanpa kelas Minecraft, supaya bisa diuji sendiri.
 * Cabang dibaca dari atas: yang pertama cocok menang. Cabang yang tidak cocok mengembalikan null.
 */
public final class NpcBrain {
    public enum Activity { SERVE, FIGHT, FLEE, MEDITATE, REST, MARKET, BOARD, CHAT, FLY, WALK }

    /** Keadaan NPC dan sekitarnya saat memutuskan. */
    public static final class Context {
        public float health = 1f;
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
        /** Angka acak 0..1 untuk memilih kegiatan santai. */
        public double roll;

        boolean fights() {
            return !mortal;
        }
    }

    interface Node extends Function<Context, Activity> {}

    private static Node leaf(Activity activity) {
        return c -> activity;
    }

    private static Node when(Predicate<Context> condition, Node child) {
        return c -> condition.test(c) ? child.apply(c) : null;
    }

    private static Node select(Node... children) {
        return c -> {
            for (Node child : children) {
                Activity result = child.apply(c);
                if (result != null) return result;
            }
            return null;
        };
    }

    /** Memilih satu kegiatan santai menurut bobot, hanya dari yang memungkinkan. */
    private static Activity leisure(Context c) {
        Activity[] options = {Activity.MARKET, Activity.BOARD, Activity.CHAT, Activity.MEDITATE, Activity.FLY, Activity.WALK};
        double[] weights = {
                c.marketNear && !c.trader && !c.hostile ? 2 : 0,
                c.boardNear && c.questGiver ? 2 : 0,
                c.companionNear ? 1.5 : 0,
                c.fights() ? 2.5 : 0,
                c.flightReady ? 1 : 0,
                3};
        double total = 0;
        for (double w : weights) total += w;
        double at = c.roll * total;
        for (int i = 0; i < options.length; i++) {
            at -= weights[i];
            if (at < 0) return options[i];
        }
        return Activity.WALK;
    }

    private static final Node TREE = select(
            when(c -> c.customer, leaf(Activity.SERVE)),
            when(c -> c.threatened, select(
                    // musuh tidak kabur dari pemain, dan duel punya aturan menyerah sendiri
                    when(c -> c.health < 0.3f && !c.dueling && !(c.hostile && c.threatIsPlayer), leaf(Activity.FLEE)),
                    when(Context::fights, leaf(Activity.FIGHT)),
                    leaf(Activity.FLEE))),
            when(c -> c.health < 0.8f && c.fights(), leaf(Activity.MEDITATE)),
            when(c -> c.playerNear && !c.hostile, leaf(Activity.SERVE)),
            when(c -> c.night && !c.hostile, select(
                    when(Context::fights, leaf(Activity.MEDITATE)),
                    leaf(Activity.REST))),
            NpcBrain::leisure);

    private NpcBrain() {}

    public static Activity decide(Context context) {
        return TREE.apply(context);
    }
}
