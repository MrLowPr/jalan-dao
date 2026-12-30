package com.mrlowpr.jalandao.test;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossRewards;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Element;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.cultivation.SpiritRoot;
import com.mrlowpr.jalandao.cultivation.Technique;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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
        var seals = java.util.Map.of("altar_urat", ModContent.SEAL_TIGER, "makam_kuno", ModContent.SEAL_REMNANT,
                "sekte", ModContent.SEAL_DEMON);
        seals.forEach((name, seal) -> helper.assertTrue(!server.getStructureManager().get(JalanDao.id(name)).orElseThrow()
                        .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), seal.get()).isEmpty(),
                "segel hilang dari struktur: " + name));
        for (BossKind kind : BossKind.values()) {
            helper.assertTrue(server.getLootData().getLootTable(JalanDao.id("entities/" + kind.id)) != net.minecraft.world.level.storage.loot.LootTable.EMPTY,
                    "jarahan bos hilang: " + kind.id);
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

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void bossPhases(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        BossEntity boss = BossKind.TIGER.type().create(level);
        boss.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        boss.awaken(at, null, 1);
        level.addFreshEntity(boss);
        helper.assertTrue(boss.getPhase() == 1, "harus mulai di fase 1");
        boss.hurt(level.damageSources().generic(), 10_000);
        helper.assertTrue(boss.getHealth() >= boss.getMaxHealth() * 0.84f, "damage satu pukulan harus dibatasi");
        boss.setHealth(boss.getMaxHealth() * 0.5f);
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(boss.getPhase() == 2, "seharusnya fase 2, ternyata " + boss.getPhase());
            float health = boss.getHealth();
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().generic(), 5);
            helper.assertTrue(boss.getHealth() == health, "bos harus kebal saat berganti fase");
            boss.setHealth(boss.getMaxHealth() * 0.2f);
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(boss.getPhase() == 3, "seharusnya fase 3, ternyata " + boss.getPhase());
            boss.kill();
            helper.assertTrue(!boss.isAlive(), "perintah kill harus tetap mempan");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void bossSeal(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos relative = new BlockPos(1, 1, 1);
        helper.setBlock(relative, ModContent.SEAL_REMNANT.get());
        BlockPos at = helper.absolutePos(relative);
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
        AABB near = new AABB(at).inflate(8);

        level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(level.getEntitiesOfClass(BossEntity.class, near).isEmpty(), "klik pertama hanya memberi peringatan");
        level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
        var bosses = level.getEntitiesOfClass(BossEntity.class, near, b -> b.kind() == BossKind.REMNANT);
        helper.assertTrue(bosses.size() == 1, "klik kedua harus membangkitkan bos, jumlahnya " + bosses.size());
        helper.assertTrue(level.getBlockState(at).getValue(BossSealBlock.DORMANT), "segel harus beristirahat");
        level.getBlockState(at).tick(level, at, level.random);
        helper.assertTrue(!level.getBlockState(at).getValue(BossSealBlock.DORMANT), "segel harus pulih");
        bosses.forEach(b -> b.discard());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bossRewardsAndPressure(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
        data.realm = Realm.QI;
        double before = data.successChance();
        helper.assertTrue(BossRewards.apply(data, BossKind.TIGER), "kemenangan pertama memberi tanda");
        helper.assertTrue(data.progress > 0 && data.successChance() > before + 0.19, "hadiah kultivasi dan peluang");
        helper.assertTrue(!BossRewards.apply(data, BossKind.TIGER) && data.markCount() == 1, "tanda tidak boleh dobel");
        CultivationData copy = new CultivationData();
        copy.load(data.write());
        helper.assertTrue(copy.bossMarks == data.bossMarks, "tanda Dao harus tersimpan");

        BossEntity demon = BossKind.DEMON.type().create(helper.getLevel());
        helper.assertTrue(demon.suppression(data) < 1f, "ranah rendah harus tertekan");
        data.realm = Realm.CORE;
        helper.assertTrue(demon.suppression(data) == 1f, "ranah setara tidak tertekan");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void resourcesLoaded(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (String recipe : new String[]{"qi_pill", "foundation_pill", "golden_core_pill", "marrow_pill",
                "flying_sword", "meditation_mat", "dao_scroll",
                "talisman_tiger", "talisman_remnant", "talisman_demon"}) {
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
