package com.mrlowpr.jalandao.test;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Element;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.cultivation.SpiritRoot;
import com.mrlowpr.jalandao.cultivation.Technique;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Random;

@GameTestHolder(JalanDao.MODID)
@PrefixGameTestTemplate(false)
public class JalanDaoTests {

    @GameTest(template = "empty")
    public static void realmProgression(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.FIRE);
        int steps = 0;
        while (!data.atPeak() && steps < 100) {
            data.addProgress(1_000_000);
            helper.assertTrue(data.progress == data.needed(), "kultivasi harus berhenti di batas lapis");
            data.advance();
            steps++;
        }
        helper.assertTrue(data.realm == Realm.SPIRIT, "harus bisa mencapai ranah tertinggi");
        helper.assertTrue(steps == 21, "jumlah terobosan seharusnya 21, ternyata " + steps);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rootsAndTechniques(GameTestHelper helper) {
        Random random = new Random(7);
        for (int i = 0; i < 2000; i++) {
            SpiritRoot root = SpiritRoot.roll(random);
            helper.assertTrue(!root.elements().isEmpty(), "akar tidak boleh kosong");
            helper.assertTrue(!Technique.available(root, Realm.QI).isEmpty(), "harus ada teknik");
            helper.assertTrue(Technique.available(root, Realm.MORTAL).isEmpty(), "fana belum punya teknik");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void saveAndLoad(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.ICE);
        data.realm = Realm.CORE;
        data.stage = 2;
        data.progress = 123;
        CultivationData copy = new CultivationData();
        copy.load(data.write());
        helper.assertTrue(copy.realm == Realm.CORE && copy.stage == 2 && copy.progress == 123
                && copy.root.equals(data.root), "data berubah setelah disimpan");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chanceRisesWhileCultivating(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
        data.realm = Realm.QI;
        double start = data.successChance();
        data.gainInsight(1.0);
        double slow = data.successChance() - start;
        helper.assertTrue(slow > 0, "bersila harus menaikkan peluang");
        data.addProgress(1_000_000);
        double before = data.successChance();
        data.gainInsight(1.0);
        helper.assertTrue(data.successChance() - before > slow * 3, "harus lebih cepat setelah kultivasi penuh");
        for (int i = 0; i < 1000; i++) data.gainInsight(2.0);
        helper.assertTrue(data.insight == CultivationData.MAX_INSIGHT, "tambahan peluang harus dibatasi");
        helper.assertTrue(data.successChance() <= 1.0, "peluang tidak boleh lebih dari 100%");
        data.advance();
        helper.assertTrue(data.insight == 0, "tambahan peluang harus kembali nol setelah menerobos");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void structuresLoaded(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var structures = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var sets = server.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        for (String name : new String[]{"paviliun", "altar_urat", "makam_kuno", "sekte"}) {
            helper.assertTrue(structures.containsKey(ResourceKey.create(Registries.STRUCTURE, JalanDao.id(name))),
                    "struktur hilang: " + name);
            helper.assertTrue(sets.containsKey(ResourceKey.create(Registries.STRUCTURE_SET, JalanDao.id(name))),
                    "structure_set hilang: " + name);
            var template = server.getStructureManager().get(JalanDao.id(name));
            helper.assertTrue(template.isPresent() && template.get().getSize().getX() > 5, "template hilang: " + name);
        }
        for (String table : new String[]{"paviliun", "altar", "makam", "makam_kecil", "sekte", "sekte_pusaka"}) {
            helper.assertTrue(server.getLootData().getLootTable(JalanDao.id("chests/" + table)) != net.minecraft.world.level.storage.loot.LootTable.EMPTY,
                    "loot hilang: " + table);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void attributesScale(GameTestHelper helper) {
        // FakePlayer: atribut lengkap tanpa koneksi jaringan
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(helper.getLevel());
        float before = player.getMaxHealth();
        CultivationData data = new CultivationData();
        data.realm = Realm.CORE;
        Cultivation.applyAttributes(player, data);
        helper.assertTrue(player.getMaxHealth() > before + 15, "nyawa harus naik di Inti Emas");
        data.realm = Realm.MORTAL;
        Cultivation.applyAttributes(player, data);
        helper.assertTrue(player.getMaxHealth() == before, "bonus harus hilang saat kembali fana");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void resourcesLoaded(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (String recipe : new String[]{"qi_pill", "foundation_pill", "golden_core_pill", "marrow_pill",
                "flying_sword", "meditation_mat", "dao_scroll"}) {
            helper.assertTrue(server.getRecipeManager().byKey(JalanDao.id(recipe)).isPresent(), "resep hilang: " + recipe);
        }
        var features = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        for (String feature : new String[]{"spirit_stone_ore", "spirit_grass"}) {
            helper.assertTrue(features.containsKey(ResourceKey.create(Registries.PLACED_FEATURE, JalanDao.id(feature))),
                    "worldgen hilang: " + feature);
        }
        helper.succeed();
    }
}
