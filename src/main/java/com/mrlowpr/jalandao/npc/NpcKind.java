package com.mrlowpr.jalandao.npc;

import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;

/** Dua puluh dua jenis NPC. Urutan dipakai untuk sinkronisasi, jadi jenis baru ditambahkan di akhir. */
public enum NpcKind {
    PETANI("petani", Realm.MORTAL, 0, 14, () -> Items.WOODEN_HOE, "hat", Cap.TRADE, Cap.QUEST),
    PEMBURU("pemburu", Realm.MORTAL, 0, 12, () -> Items.BOW, "backpack", Cap.QUEST),

    MURID_LUAR("murid_luar", Realm.QI, 1, 8, () -> Items.WOODEN_SWORD, "bun", Cap.DUEL),
    MURID_DALAM("murid_dalam", Realm.QI, 6, 5, () -> Items.IRON_SWORD, "bun,sword", Cap.DUEL),
    PEMETIK_HERBA("pemetik_herba", Realm.QI, 2, 10, () -> Items.SHEARS, "hat,backpack", Cap.TRADE),
    PENGEMBARA("pengembara", Realm.QI, 4, 12, () -> Items.STICK, "hat,sword", Cap.QUEST, Cap.DUEL),
    BANDIT("bandit", Realm.QI, 4, 9, () -> Items.STONE_AXE, "", Cap.HOSTILE),

    TABIB("tabib", Realm.FOUNDATION, 1, 5, () -> Items.BOWL, "bun,backpack", Cap.TRADE, Cap.QUEST, Cap.HEAL),
    PEDAGANG("pedagang", Realm.FOUNDATION, 0, 7, null, "hat,backpack", Cap.TRADE),
    PENDEKAR("pendekar", Realm.FOUNDATION, 2, 5, () -> Items.DIAMOND_SWORD, "long_hair,sword", Cap.DUEL),
    IBLIS("iblis", Realm.FOUNDATION, 1, 5, () -> Items.IRON_SWORD, "long_hair,horns", Cap.HOSTILE),
    PENJAGA("penjaga", Realm.FOUNDATION, 0, 2, () -> Items.TRIDENT, "bun", Cap.DUEL, Cap.QUEST),

    TETUA("tetua", Realm.CORE, 1, 2, () -> Items.STICK, "bun,long_hair", Cap.TEACH, Cap.DUEL),
    PANDAI_ARTEFAK("pandai_artefak", Realm.CORE, 0, 3, () -> Items.IRON_PICKAXE, "backpack", Cap.TRADE),
    PERI_TERATAI("peri_teratai", Realm.CORE, 1, 3, () -> Items.PINK_TULIP, "bun,long_hair", Cap.HEAL),
    PEMBUNUH("pembunuh", Realm.CORE, 2, 2, () -> Items.NETHERITE_SWORD, "sword", Cap.HOSTILE),

    KETUA_SEKTE("ketua_sekte", Realm.NASCENT, 1, 1, () -> ModContent.FLYING_SWORD.get(), "crown,long_hair", Cap.QUEST, Cap.DUEL),
    PERTAPA("pertapa", Realm.NASCENT, 0, 2, () -> Items.BAMBOO, "hat,long_hair", Cap.TEACH),
    RAJA_IBLIS("raja_iblis", Realm.SPIRIT, 2, 1, () -> ModContent.SOUL_SWORD.get(), "crown,horns,long_hair", Cap.HOSTILE),

    LELUHUR("leluhur", Realm.EMPEROR, 2, 1, () -> Items.END_ROD, "crown,long_hair,sword", Cap.TEACH, Cap.DUEL),
    ORAKEL("orakel", Realm.RADIANT, 1, 1, () -> Items.AMETHYST_SHARD, "crown,bun,long_hair", Cap.TEACH, Cap.DUEL),
    GEROBAK("pedagang_gerobak", Realm.MORTAL, 1, 0, () -> Items.AIR, "hat,backpack", Cap.TRADE);

    public enum Cap { TRADE, QUEST, DUEL, TEACH, HEAL, HOSTILE }

    public final String id;
    public final Realm realm;
    public final int stage;
    /** Bobot kemunculan di alam liar; makin besar makin sering. */
    public final int weight;
    @Nullable
    private final Supplier<Item> weapon;
    public final List<String> accessories;
    private final EnumSet<Cap> caps;

    NpcKind(String id, Realm realm, int stage, int weight, @Nullable Supplier<Item> weapon, String accessories, Cap first, Cap... rest) {
        this.id = id;
        this.realm = realm;
        this.stage = stage;
        this.weight = weight;
        this.weapon = weapon;
        this.accessories = accessories.isEmpty() ? List.of() : Arrays.asList(accessories.split(","));
        this.caps = EnumSet.of(first, rest);
    }

    public boolean can(Cap cap) {
        return caps.contains(cap);
    }

    public boolean hostile() {
        return caps.contains(Cap.HOSTILE);
    }

    @Nullable
    public Item weapon() {
        return weapon == null ? null : weapon.get();
    }

    public String nameKey() {
        return "npc.jalandao." + id;
    }

    public double maxHealth() {
        return new double[]{20, 36, 70, 130, 240, 450, 560, 700}[realm.ordinal()];
    }

    public double damage() {
        return new double[]{2, 4, 6, 9, 13, 18, 21, 24}[realm.ordinal()];
    }

    public double armor() {
        return new double[]{0, 2, 6, 10, 14, 18, 19, 20}[realm.ordinal()];
    }

    public static NpcKind byId(String id) {
        for (NpcKind kind : values()) {
            if (kind.id.equals(id)) return kind;
        }
        return PETANI;
    }

    public static NpcKind byOrdinal(int ordinal) {
        return values()[Math.floorMod(ordinal, values().length)];
    }

    /** Koin emas: uang sehari-hari di Bumi. */
    public static Item coin() {
        return ModContent.GOLD_COIN.get();
    }

    /** Batu spirit: dipakai membeli pil dan jurus. */
    public static Item currency() {
        return ModContent.SPIRIT_STONE.get();
    }
}
