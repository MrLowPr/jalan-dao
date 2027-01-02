package com.mrlowpr.jalandao.test;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossRewards;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import com.mrlowpr.jalandao.npc.NpcSpawner;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Element;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.cultivation.SpiritRoot;
import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.path.SpawnSites;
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
    public static void alchemyRules(GameTestHelper helper) {
        var wrong = new com.mrlowpr.jalandao.alchemy.AlchemySession(com.mrlowpr.jalandao.alchemy.PillRecipe.QI);
        for (int i = 0; i < 3; i++) wrong.add(com.mrlowpr.jalandao.alchemy.PillRecipe.Ingredient.CORE);
        helper.assertTrue(wrong.outcome() == com.mrlowpr.jalandao.alchemy.AlchemySession.Outcome.RUINED, "tiga salah harus gagal");

        var good = new com.mrlowpr.jalandao.alchemy.AlchemySession(com.mrlowpr.jalandao.alchemy.PillRecipe.QI);
        good.recipe.order.forEach(good::add);
        helper.assertTrue(good.firing(), "urutan benar harus menyalakan api");
        for (int i = 0; i < 300 && good.outcome() == null; i++) {
            good.fan(good.heat() < good.zone());
            good.tick();
        }
        helper.assertTrue(good.outcome() == com.mrlowpr.jalandao.alchemy.AlchemySession.Outcome.PERFECT, "api terjaga harus sempurna");

        var hot = new com.mrlowpr.jalandao.alchemy.AlchemySession(com.mrlowpr.jalandao.alchemy.PillRecipe.QI);
        hot.recipe.order.forEach(hot::add);
        hot.fan(true);
        for (int i = 0; i < 100; i++) hot.tick();
        helper.assertTrue(hot.outcome() == com.mrlowpr.jalandao.alchemy.AlchemySession.Outcome.EXPLODED, "api berlebih harus meledak");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void questBoardRules(GameTestHelper helper) {
        var board = new com.mrlowpr.jalandao.quest.BoardQuests();
        var random = new Random(11);
        board.update(0, random);
        helper.assertTrue(board.open() >= 3 && board.open() <= 8, "jumlah quest terbuka");
        var player = java.util.UUID.randomUUID();
        int id = board.quests.get(0).id;
        helper.assertTrue(board.accept(id, player, 0, random), "quest harus bisa diambil");
        helper.assertTrue(!board.accept(id, java.util.UUID.randomUUID(), 0, random), "quest tidak bisa diambil dua kali");
        var copy = com.mrlowpr.jalandao.persistence.BoardData.read(
                com.mrlowpr.jalandao.persistence.BoardData.write(board.find(id)));
        helper.assertTrue(copy != null && player.equals(copy.owner) && copy.count == board.find(id).count, "quest hilang saat disimpan");
        var lost = board.update(board.find(id).deadline, random);
        helper.assertTrue(lost.size() == 1 && board.find(id) == null, "lewat batas harus hilang");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void realmProgression(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.FIRE);
        int steps = 0;
        while (!data.atPeak() && steps < 200) {
            data.addProgress(10_000_000);
            helper.assertTrue(data.progress == data.needed(), "kultivasi harus berhenti di batas lapis");
            data.advance();
            steps++;
        }
        helper.assertTrue(data.realm == Realm.HEAVENLY_DAO, "harus bisa mencapai ranah tertinggi");
        helper.assertTrue(steps == 51, "jumlah terobosan seharusnya 51, ternyata " + steps);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rootsAndTechniques(GameTestHelper helper) {
        Random random = new Random(7);
        for (int i = 0; i < 2000; i++) {
            SpiritRoot root = SpiritRoot.roll(random);
            helper.assertTrue(!root.elements().isEmpty(), "akar tidak boleh kosong");
            helper.assertTrue(!Technique.available(root, Realm.QI, null).isEmpty(), "harus ada teknik");
            helper.assertTrue(Technique.available(root, Realm.MORTAL, CultivationPath.DEMONIC).isEmpty(), "fana belum punya teknik");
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
        data.realm = Realm.EMPEROR;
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
        for (String name : new String[]{"paviliun", "altar_urat", "makam_kuno"}) {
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
        var expected = java.util.Map.of("paviliun", 1, "altar_urat", 1, "sekte", 10, "sekte_sejuk", 10);
        expected.forEach((name, count) -> {
            var saved = server.getStructureManager().get(JalanDao.id(name)).orElseThrow().save(new net.minecraft.nbt.CompoundTag());
            helper.assertTrue(saved.getList("entities", 10).size() == count, "jumlah NPC salah di " + name);
        });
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
        CultivationData data = new CultivationData();
        data.realm = Realm.CORE;
        Cultivation.applyAttributes(player, data);
        float core = player.getMaxHealth();
        data.realm = Realm.MORTAL;
        Cultivation.applyAttributes(player, data);
        helper.assertTrue(player.getMaxHealth() == 8 && core > 8, "Fana 4 hati, Core Formation lebih banyak");
        helper.assertTrue(Realm.SPIRIT.maxHearts(2) < Realm.RADIANT.maxHearts(2) && Realm.RADIANT.maxHearts(2) == 10
                && Realm.HEAVEN_EARTH.maxHearts(2) == 15 && Realm.HEAVENLY_DAO.maxHearts(2) == 25, "batas hati tiap tingkat");
        helper.assertTrue(Realm.MORTAL.canSense(Realm.EMPEROR) == false && Realm.MORTAL.canSense(Realm.NASCENT)
                && !Realm.EMPEROR.canSense(Realm.SUPREME) && Realm.EMPEROR.canSense(Realm.SAINT)
                && !Realm.SPIRIT.canSense(Realm.RADIANT) && Realm.RADIANT.canSense(Realm.RADIANT), "aturan membaca ranah");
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
        data.realm = Realm.EMPEROR;
        double before = data.successChance();
        helper.assertTrue(BossRewards.apply(data, BossKind.TIGER), "kemenangan pertama memberi tanda");
        helper.assertTrue(data.progress > 0 && data.successChance() > before + 0.19, "hadiah kultivasi dan peluang");
        data.realm = Realm.QI;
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
    public static void npcRoster(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.assertTrue(NpcKind.values().length == 22, "harus ada 22 jenis NPC");
        var realms = java.util.EnumSet.noneOf(Realm.class);
        for (NpcKind kind : NpcKind.values()) {
            realms.add(kind.realm);
            CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
            npc.setKind(kind);
            helper.assertTrue(npc.getMaxHealth() == kind.maxHealth() && npc.getHealth() == npc.getMaxHealth(), "nyawa salah: " + kind.id);
            var tag = new net.minecraft.nbt.CompoundTag();
            npc.saveWithoutId(tag);
            CultivatorEntity copy = ModEntities.CULTIVATOR.get().create(level);
            copy.load(tag);
            helper.assertTrue(copy.kind() == kind && copy.getMaxHealth() == kind.maxHealth(), "jenis hilang setelah disimpan: " + kind.id);
            // NPC dari struktur hanya membawa jenisnya
            var bare = new net.minecraft.nbt.CompoundTag();
            bare.putString("Kind", kind.id);
            CultivatorEntity placed = ModEntities.CULTIVATOR.get().create(level);
            placed.load(bare);
            helper.assertTrue(placed.kind() == kind && placed.getHealth() == kind.maxHealth(), "NPC struktur salah: " + kind.id);
            helper.assertTrue(!kind.can(NpcKind.Cap.TRADE) || !npc.getOffers().isEmpty(), "dagangan kosong: " + kind.id);
            helper.assertTrue(!kind.can(NpcKind.Cap.QUEST) || !NpcQuests.of(kind).isEmpty(), "misi kosong: " + kind.id);
        }
        var expected = java.util.EnumSet.range(Realm.MORTAL, Realm.EMPEROR);
        helper.assertTrue(realms.containsAll(expected), "ranah Bumi sampai Kaisar harus punya NPC");
        var random = net.minecraft.util.RandomSource.create(3);
        for (int i = 0; i < 2000; i++) {
            NpcKind kind = NpcSpawner.pick(random, Realm.MORTAL, false);
            helper.assertTrue(!kind.hostile() || kind.realm.ordinal() <= Realm.QI.ordinal(), "musuh terlalu kuat untuk fana: " + kind.id);
            helper.assertTrue(!NpcSpawner.pick(random, Realm.SPIRIT, true).hostile(), "Peaceful tidak boleh ada musuh");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void npcQuests(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        NpcKind hunter = NpcKind.PEMBURU;
        helper.assertTrue(NpcQuests.status(data, hunter, 100, 0) == NpcQuests.Status.AVAILABLE, "misi harus tersedia");
        helper.assertTrue(!NpcQuests.onKill(data), "belum ada misi yang diterima");
        NpcQuests.accept(data, hunter);
        for (int i = 0; i < 5; i++) NpcQuests.onKill(data);
        CultivationData copy = new CultivationData();
        copy.load(data.write());
        helper.assertTrue(NpcQuests.status(copy, hunter, 100, 0) == NpcQuests.Status.READY, "lima buruan harus menyelesaikan misi");
        NpcQuests.complete(copy, hunter, 100);
        helper.assertTrue(copy.progress > 0, "misi memberi kultivasi");
        helper.assertTrue(NpcQuests.status(copy, hunter, 200, 0) == NpcQuests.Status.COOLDOWN, "harus jeda sehari");
        helper.assertTrue(NpcQuests.status(copy, hunter, 100 + NpcQuests.REPEAT_TICKS, 0) == NpcQuests.Status.AVAILABLE, "besok tersedia lagi");

        NpcKind master = NpcKind.KETUA_SEKTE;
        for (BossKind boss : BossKind.values()) {
            NpcQuests.accept(data, master);
            helper.assertTrue(NpcQuests.status(data, master, 0, 0) == NpcQuests.Status.ACTIVE, "belum mengalahkan " + boss.id);
            data.bossMarks |= boss.bit();
            helper.assertTrue(NpcQuests.status(data, master, 0, 0) == NpcQuests.Status.READY, "tanda Dao menyelesaikan misi");
            NpcQuests.complete(data, master, 0);
        }
        helper.assertTrue(NpcQuests.status(data, master, 0, 0) == NpcQuests.Status.FINISHED, "rantai misi selesai");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void npcDuel(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
        npc.setKind(NpcKind.MURID_LUAR);
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        npc.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        // duel dimulai tanpa masuk dunia supaya tidak ada tick yang membatalkannya
        npc.startDuel(player);
        helper.assertTrue(npc.isDueling(player), "duel harus berjalan");
        npc.hurt(level.damageSources().generic(), 1000);
        helper.assertTrue(npc.getHealth() == npc.getMaxHealth(), "pihak lain tidak boleh ikut melukai");
        npc.setHealth(npc.getMaxHealth() * 0.35f);
        helper.assertTrue(npc.suppression(new CultivationData()) < 1f, "fana tertekan oleh ranah Qi");
        npc.discard();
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
        for (String feature : new String[]{"spirit_stone_ore", "spirit_grass", "peta"}) {
            helper.assertTrue(features.containsKey(ResourceKey.create(Registries.PLACED_FEATURE, JalanDao.id(feature))),
                    "worldgen hilang: " + feature);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void realmsAndPaths(GameTestHelper helper) {
        helper.assertTrue(Realm.values().length == 16, "Fana ditambah 15 ranah");
        var tiers = java.util.Arrays.stream(Realm.values()).collect(java.util.stream.Collectors.groupingBy(r -> r.tier));
        helper.assertTrue(tiers.get(Realm.Tier.EARTH).size() == 6 && tiers.get(Realm.Tier.HEAVEN).size() == 5
                && tiers.get(Realm.Tier.DIVINE).size() == 4, "pembagian tingkat salah");
        for (Realm realm : Realm.values()) {
            helper.assertTrue(realm.strikeFraction() * realm.tribulationStrikes() <= 1.4f, "tribulasi terlalu berat: " + realm);
        }
        for (CultivationPath path : CultivationPath.values()) {
            var list = Technique.of(path);
            helper.assertTrue(list.size() == 5, "tiap jalan punya 5 teknik: " + path);
            helper.assertTrue(list.stream().anyMatch(t -> t.kind == Technique.Kind.MOVEMENT)
                    && list.stream().anyMatch(t -> t.kind == Technique.Kind.BODY), "gerak dan raga: " + path);
            var all = Technique.available(SpiritRoot.of(Element.FIRE), Realm.HEAVENLY_DAO, path);
            helper.assertTrue(all.size() == 6 && all.stream().allMatch(t -> t.path == path || t.element == Element.FIRE),
                    "jurus jalan lain ikut terbuka: " + path);
            helper.assertTrue(Sect.choices(path).size() >= 2 && Sect.choices(path).get(0) == Sect.NONE, "pilihan sekte: " + path);
        }
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
        data.realm = Realm.EMPEROR;
        double base = data.successChance();
        data.path = CultivationPath.RIGHTEOUS;
        helper.assertTrue(data.successChance() > base + 0.09, "Jalan Lurus menambah peluang");
        data.path = CultivationPath.DEMONIC;
        helper.assertTrue(data.successChance() < base - 0.09, "Jalan Iblis mengurangi peluang");
        data.path = null;
        data.origin = Origin.PEACH;
        helper.assertTrue(data.successChance() > base + 0.04, "anugerah Bukit Persik");
        int qi = data.maxQi();
        data.origin = Origin.SNOW;
        helper.assertTrue(data.maxQi() == qi * 5 / 4, "anugerah Puncak Salju");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void characterAndSect(GameTestHelper helper) {
        helper.assertTrue(CharacterCreation.clean("  Li \u00a7cWei\n  Han ", 32).equals("Li cWei Han"), "nama tidak dibersihkan");
        helper.assertTrue(CharacterCreation.clean("abcdefghijklmnopqrstu", 16).length() == 16, "nama tidak dipotong");

        CultivationData data = new CultivationData();
        data.created = true;
        data.fullName = "Li Wei Han";
        data.nickname = "Wei";
        data.path = CultivationPath.BUDDHIST;
        data.origin = Origin.SWAMP;
        SectDuties.join(data, Sect.MISTY_CLOUD, 0);
        CultivationData copy = new CultivationData();
        copy.load(data.write());
        helper.assertTrue(copy.created && copy.nickname.equals("Wei") && copy.fullName.equals("Li Wei Han")
                && copy.path == CultivationPath.BUDDHIST && copy.origin == Origin.SWAMP && copy.sect == Sect.MISTY_CLOUD,
                "karakter hilang setelah disimpan");

        long day = SectDuties.DAY;
        helper.assertTrue(SectDuties.meditationBonus(copy, 0) == 1.25, "bonus murid luar");
        helper.assertTrue(!SectDuties.complete(copy, SectDuties.Duty.OFFER, 3, day), "batu kurang");
        helper.assertTrue(SectDuties.complete(copy, SectDuties.Duty.OFFER, 4, day), "tugas harus selesai");
        helper.assertTrue(!SectDuties.complete(copy, SectDuties.Duty.OFFER, 4, day), "sekali sehari");
        helper.assertTrue(copy.contribution == 10, "jasa");
        helper.assertTrue(!SectDuties.suspended(copy, day * 4) && SectDuties.suspended(copy, day * 5), "tiga hari tenggang");
        helper.assertTrue(SectDuties.meditationBonus(copy, day * 5) == 1, "hak dibekukan");
        // hari ke-6 bertugas berburu
        for (int i = 0; i < 5; i++) SectDuties.onKill(copy, day * 6);
        helper.assertTrue(SectDuties.complete(copy, SectDuties.Duty.HUNT, 0, day * 6), "buruan sekte");

        CultivationData free = new CultivationData();
        SectDuties.join(free, Sect.NONE, 0);
        helper.assertTrue(SectDuties.meditationBonus(free, 0) == 1 && !SectDuties.suspended(free, day * 30)
                && !SectDuties.complete(free, SectDuties.Duty.OFFER, 64, 0), "tanpa sekte tidak ada hak dan kewajiban");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void herbsAndContests(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        int i = 0;
        for (var kind : com.mrlowpr.jalandao.herb.HerbKind.values()) {
            var block = ModContent.HERBS.get(kind).get();
            BlockPos ground = new BlockPos(1 + i++, 1, 1);
            helper.setBlock(ground, net.minecraft.world.level.block.Blocks.STONE);
            helper.setBlock(ground.above(), block);
            helper.assertBlockPresent(block, ground.above());
            helper.assertTrue(server.getLootData().getLootTable(block.getLootTable())
                    != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "herba tanpa loot: " + kind.id);
        }
        for (String recipe : new String[]{"pil_qi_lingzhi", "pil_fondasi_ginseng", "pil_inti_teratai", "pil_sumsum_naga"}) {
            helper.assertTrue(server.getRecipeManager().byKey(JalanDao.id(recipe)).isPresent(), "resep hilang: " + recipe);
        }
        var contests = com.mrlowpr.jalandao.contest.Contests.class;
        helper.assertTrue(com.mrlowpr.jalandao.contest.Contests.start(server,
                com.mrlowpr.jalandao.contest.ContestRules.Type.PANEN), "kompetisi tidak mulai: " + contests.getSimpleName());
        helper.assertTrue(!com.mrlowpr.jalandao.contest.Contests.start(server,
                com.mrlowpr.jalandao.contest.ContestRules.Type.LARI), "dua kompetisi sekaligus");
        com.mrlowpr.jalandao.contest.Contests.finish(server);
        helper.assertTrue(!com.mrlowpr.jalandao.contest.Contests.active(), "kompetisi tidak selesai");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void birthplaces(GameTestHelper helper) {
        var level = helper.getLevel();
        var server = level.getServer();
        int i = 0;
        for (Origin origin : Origin.values()) {
            for (String folder : new String[]{"lahir", "harta"}) {
                helper.assertTrue(server.getLootData().getLootTable(JalanDao.id("chests/" + folder + "/" + origin.id()))
                        != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "loot hilang: " + folder + " " + origin.id());
            }
            // jauh dari area uji lain
            var site = SpawnSites.create(level, origin, helper.absolutePos(new BlockPos(600 + 48 * i++, 1, 600)));
            BlockPos spawn = site.spawn();
            helper.assertTrue(level.getBlockState(spawn).is(ModContent.MEDITATION_MAT.get()), "matras hilang: " + origin.id());
            helper.assertTrue(level.getBlockState(spawn.offset(0, 0, 3)).is(com.mrlowpr.jalandao.registry.StructureBlocks.DAO_CHEST.get()), "peti bekal hilang");
            helper.assertTrue(level.getBlockState(spawn.offset(-2, -2, 2)).is(com.mrlowpr.jalandao.registry.StructureBlocks.DAO_CHEST.get()), "peti harta hilang");
            helper.assertTrue(!level.getBlockState(spawn.offset(-2, -1, 2)).isAir(), "harta harus tertutup lantai");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void structureBlocks(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var all = com.mrlowpr.jalandao.registry.StructureBlocks.ALL;
        // tidak boleh ada resep yang menghasilkan blok bangunan
        var made = new java.util.HashSet<net.minecraft.world.item.Item>();
        for (var recipe : server.getRecipeManager().getRecipes()) {
            made.add(recipe.getResultItem(server.registryAccess()).getItem());
        }
        for (var block : all) {
            helper.assertTrue(!made.contains(block.get().asItem()), "blok bangunan punya resep: " + block.getId());
            helper.assertTrue(block.get().getLootTable().equals(net.minecraft.world.level.storage.loot.BuiltInLootTables.EMPTY),
                    "blok bangunan menjatuhkan barang: " + block.getId());
        }
        // templat hanya boleh berisi blok Jalan Dao, udara, air, dan spawner
        for (String name : new String[]{"paviliun", "altar_urat", "makam_kuno", "sekte", "pulau_sekte", "pulau_roh", "pulau_kecil", "lahir_bamboo", "lahir_peach",
                "lahir_snow", "lahir_desert", "lahir_swamp", "lahir_plains"}) {
            var saved = server.getStructureManager().get(JalanDao.id(name)).orElseThrow().save(new net.minecraft.nbt.CompoundTag());
            var palette = saved.getList("palette", 10);
            for (int i = 0; i < palette.size(); i++) {
                String id = palette.getCompound(i).getString("Name");
                helper.assertTrue(id.startsWith("jalandao:") || id.equals("minecraft:air") || id.equals("minecraft:water")
                        || id.equals("minecraft:spawner"), "blok bawaan di " + name + ": " + id);
            }
        }
        // peti Dao membuka jarahan seperti peti biasa
        BlockPos relative = new BlockPos(1, 1, 1);
        helper.setBlock(relative, com.mrlowpr.jalandao.registry.StructureBlocks.DAO_CHEST.get());
        var chest = (com.mrlowpr.jalandao.block.DaoChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(relative));
        chest.setLootTable(JalanDao.id("chests/sekte_pusaka"), 5L);
        chest.unpackLootTable(null);
        helper.assertTrue(!chest.isEmpty(), "peti Dao tidak berisi jarahan");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void protectedArea(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.setBlock(new BlockPos(1, 2, 1), com.mrlowpr.jalandao.registry.StructureBlocks.DAO_BRICKS.get());
        helper.assertTrue(!breakCanceled(level, at, player), "di luar area harus bisa dibongkar");
        com.mrlowpr.jalandao.persistence.ProtectionData.get(level).add(
                new net.minecraft.world.level.levelgen.structure.BoundingBox(at));
        helper.assertTrue(breakCanceled(level, at, player), "area terlindungi masih bisa dibongkar");
        // lantai di atas peti tersembunyi tetap bisa diambil
        helper.setBlock(new BlockPos(1, 1, 1), com.mrlowpr.jalandao.registry.StructureBlocks.DAO_CHEST.get());
        helper.assertTrue(!breakCanceled(level, at, player), "harta tersembunyi tidak bisa dibuka");
        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var tagged = structures.getTag(com.mrlowpr.jalandao.protection.Protection.STRUCTURES);
        helper.assertTrue(tagged.isPresent() && tagged.get().size() == 7, "tag struktur terlindungi kosong");
        helper.succeed();
    }

    private static boolean breakCanceled(net.minecraft.server.level.ServerLevel level, BlockPos at,
                                         net.minecraft.world.entity.player.Player player) {
        var event = new net.minecraftforge.event.level.BlockEvent.BreakEvent(level, at, level.getBlockState(at), player);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
        return event.isCanceled();
    }

    @GameTest(template = "empty")
    public static void duelTermsAndPunishment(GameTestHelper helper) {
        CultivationData data = new CultivationData();
        data.root = SpiritRoot.of(Element.FIRE);
        data.realm = Realm.QI;
        data.addProgress(1_000_000);
        var terms = com.mrlowpr.jalandao.combat.duel.DuelTerms.of(data, NpcKind.MURID_LUAR, 100);
        helper.assertTrue(terms.rewardAvailable() && terms.rewardProgress() > 0 && terms.penaltyProgress() > 0, "aturan duel salah");
        double before = data.progress;
        terms.punish(data, 100);
        helper.assertTrue(data.progress == before - terms.penaltyProgress(), "hukuman kultivasi salah");
        helper.assertTrue(com.mrlowpr.jalandao.combat.duel.DuelTerms.banSeconds(data, 100) == 300, "jeda salah");
        helper.assertTrue(com.mrlowpr.jalandao.combat.duel.DuelTerms.banSeconds(data, 100 + 6000) == 0, "jeda harus selesai");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void arenaAndGuide(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var arena = server.getLevel(com.mrlowpr.jalandao.combat.duel.Arena.DIMENSION);
        helper.assertTrue(arena != null, "dimensi arena tidak terdaftar");
        BlockPos center = com.mrlowpr.jalandao.combat.duel.Arena.center(3);
        com.mrlowpr.jalandao.combat.duel.Arena.build(arena, center);
        helper.assertTrue(arena.getBlockState(center).is(com.mrlowpr.jalandao.registry.StructureBlocks.COURTYARD_STONE.get()), "lantai arena hilang");
        helper.assertTrue(com.mrlowpr.jalandao.protection.Protection.isProtected(arena, center), "arena harus terlindungi");
        helper.assertTrue(com.mrlowpr.jalandao.combat.duel.Arena.outside(center, center.getX() + 20, center.getY() + 1, center.getZ()), "batas arena");
        helper.assertTrue(com.mrlowpr.jalandao.guide.Guide.size() == 8, "halaman panduan: " + com.mrlowpr.jalandao.guide.Guide.size());
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void cultivatorFlies(GameTestHelper helper) {
        var level = helper.getLevel();
        CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
        npc.setKind(NpcKind.PENDEKAR);
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.setBlock(new BlockPos(1, 1, 1), com.mrlowpr.jalandao.registry.StructureBlocks.DAO_BRICKS.get());
        npc.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        npc.addTag(CultivatorEntity.TAG_FLY);
        level.addFreshEntity(npc);
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(npc.isAirborne() && npc.getY() > at.getY() + 2, "NPC tidak terbang: " + (npc.getY() - at.getY()));
            npc.removeTag(CultivatorEntity.TAG_FLY);
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getTick() > 61 && !npc.isAirborne() && !npc.isNoGravity(), "NPC belum mendarat");
            npc.discard();
        });
    }

    @GameTest(template = "empty")
    public static void npcBrainChoices(GameTestHelper helper) {
        var c = new com.mrlowpr.jalandao.npc.NpcBrain.Context();
        c.threatened = true;
        helper.assertTrue(com.mrlowpr.jalandao.npc.NpcBrain.decide(c) == com.mrlowpr.jalandao.npc.NpcBrain.Activity.FIGHT, "harus melawan");
        c.health = 0.2f;
        helper.assertTrue(com.mrlowpr.jalandao.npc.NpcBrain.decide(c) == com.mrlowpr.jalandao.npc.NpcBrain.Activity.FLEE, "harus kabur");
        c.threatened = false;
        helper.assertTrue(com.mrlowpr.jalandao.npc.NpcBrain.decide(c) == com.mrlowpr.jalandao.npc.NpcBrain.Activity.MEDITATE, "harus memulihkan diri");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void residentRespawns(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        var data = com.mrlowpr.jalandao.persistence.RespawnData.get(level);
        CultivatorEntity npc = ModEntities.CULTIVATOR.get().create(level);
        npc.setKind(NpcKind.PETANI);
        npc.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        npc.settle(at);
        level.addFreshEntity(npc);
        npc.kill();
        var entry = data.waiting.stream().filter(e -> e.home().equals(at)).findFirst().orElse(null);
        helper.assertTrue(entry != null && entry.due() >= level.getGameTime() + 48000, "kematian penetap tidak dicatat");
        com.mrlowpr.jalandao.npc.NpcRespawn.revive(level, entry.due());
        helper.assertTrue(data.waiting.stream().noneMatch(e -> e.home().equals(at)), "NPC tidak muncul lagi");
        level.getEntitiesOfClass(CultivatorEntity.class, new net.minecraft.world.phys.AABB(at).inflate(2)).forEach(e -> e.discard());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sectLayoutCounts(GameTestHelper helper) {
        var region = com.mrlowpr.jalandao.worldgen.Region.class;
        var counts = new java.util.EnumMap<com.mrlowpr.jalandao.worldgen.Region, Integer>(region);
        for (var place : com.mrlowpr.jalandao.path.SectLayout.all(helper.getLevel().getSeed())) {
            helper.assertTrue(com.mrlowpr.jalandao.worldgen.Region.at(place.x(), place.z()) == place.region(), "sekte salah wilayah: " + place.name());
            counts.merge(place.region(), 1, Integer::sum);
        }
        helper.assertTrue(counts.toString().equals("{CENTRAL=10, NORTH=4, SOUTH=7, EAST=4, WEST=3}"), "jumlah sekte: " + counts);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mapBlocksExist(GameTestHelper helper) {
        var used = new java.util.HashSet<String>();
        used.add("jalandao:foundation_stone");
        for (var town : com.mrlowpr.jalandao.worldgen.map.MapPlan.SETTLEMENTS) {
            if (town.kind() == com.mrlowpr.jalandao.worldgen.map.MapPlan.Kind.CAPITAL) continue;
            for (int x = 0; x < town.kind().size; x++) {
                for (int z = 0; z < town.kind().size; z++) {
                    com.mrlowpr.jalandao.worldgen.map.CityShape.column(town, x, z, (y, block) -> used.add(block));
                }
            }
        }
        var blocks = net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup();
        for (String block : used) {
            try {
                net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(blocks, block, false);
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
                helper.fail("blok peta tidak dikenal: " + block);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sectShapes(GameTestHelper helper) {
        var blocks = net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup();
        for (var place : com.mrlowpr.jalandao.path.SectLayout.all(1)) {
            var canvas = com.mrlowpr.jalandao.worldgen.map.SectShape.build(place.name());
            helper.assertTrue(canvas.npcs.size() == 9, "jumlah NPC salah di " + place.name());
            for (var facing : com.mrlowpr.jalandao.worldgen.map.Coast.Facing.values()) {
                for (String block : new java.util.HashSet<>(canvas.blocks.values())) {
                    try {
                        net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(blocks, facing.turn(block), false);
                    } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
                        helper.fail("blok sekte tidak dikenal: " + block);
                    }
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void beastsReplaceHostiles(GameTestHelper helper) {
        for (var kind : com.mrlowpr.jalandao.beast.BeastKind.values()) {
            var beast = helper.spawn(com.mrlowpr.jalandao.registry.ModEntities.beast(kind), new net.minecraft.core.BlockPos(1, 2, 1));
            helper.assertTrue(beast.getMaxHealth() == (float) kind.health, "nyawa salah: " + kind.id);
            helper.assertTrue(helper.getLevel().getServer().getResourceManager().getResource(
                    com.mrlowpr.jalandao.JalanDao.id("loot_tables/entities/" + kind.id + ".json")).isPresent(), "tanpa hasil buruan: " + kind.id);
            beast.discard();
        }
        for (var type : java.util.List.of(net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.CREEPER,
                net.minecraft.world.entity.EntityType.ENDERMAN)) {
            var mob = type.create(helper.getLevel());
            mob.setPos(net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1))));
            helper.assertTrue(!helper.getLevel().addFreshEntity(mob), "mob bawaan masih muncul: " + type);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void worldRegions(GameTestHelper helper) {
        helper.assertTrue(com.mrlowpr.jalandao.worldgen.Region.at(0, 0) == com.mrlowpr.jalandao.worldgen.Region.CENTRAL
                && com.mrlowpr.jalandao.worldgen.Region.at(0, -9000) == com.mrlowpr.jalandao.worldgen.Region.NORTH
                && com.mrlowpr.jalandao.worldgen.Region.at(0, 9000) == com.mrlowpr.jalandao.worldgen.Region.SOUTH
                && com.mrlowpr.jalandao.worldgen.Region.at(9000, 0) == com.mrlowpr.jalandao.worldgen.Region.EAST
                && com.mrlowpr.jalandao.worldgen.Region.at(-9000, 0) == com.mrlowpr.jalandao.worldgen.Region.WEST, "pembagian wilayah salah");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void soundsRegistered(GameTestHelper helper) {
        helper.assertTrue(com.mrlowpr.jalandao.registry.ModSounds.GONG.isPresent()
                && com.mrlowpr.jalandao.registry.ModSounds.MUSIC_MENU.isPresent(), "suara tidak terdaftar");
        helper.succeed();
    }
}
