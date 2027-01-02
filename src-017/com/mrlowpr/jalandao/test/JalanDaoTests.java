package com.mrlowpr.jalandao.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.alchemy.AlchemySession;
import com.mrlowpr.jalandao.alchemy.PillRecipe;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.block.DaoChestBlockEntity;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossRewards;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.combat.duel.Arena;
import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Element;
import com.mrlowpr.jalandao.cultivation.Realm;
import com.mrlowpr.jalandao.cultivation.SpiritRoot;
import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.guide.Guide;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcBrain;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import com.mrlowpr.jalandao.npc.NpcRespawn;
import com.mrlowpr.jalandao.npc.NpcSpawner;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.path.SectDuties;
import com.mrlowpr.jalandao.path.SectLayout;
import com.mrlowpr.jalandao.path.SpawnSites;
import com.mrlowpr.jalandao.persistence.BoardData;
import com.mrlowpr.jalandao.persistence.ProtectionData;
import com.mrlowpr.jalandao.persistence.RespawnData;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.quest.BoardQuests;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.registry.ModSounds;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import com.mrlowpr.jalandao.worldgen.Region;
import com.mrlowpr.jalandao.worldgen.map.Canvas;
import com.mrlowpr.jalandao.worldgen.map.CityShape;
import com.mrlowpr.jalandao.worldgen.map.Coast;
import com.mrlowpr.jalandao.worldgen.map.MapPlan;
import com.mrlowpr.jalandao.worldgen.map.SectShape;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;

@GameTestHolder("jalandao")
@PrefixGameTestTemplate(false)
public class JalanDaoTests {
   @GameTest(
      template = "empty"
   )
   public static void alchemyRules(GameTestHelper helper) {
      AlchemySession wrong = new AlchemySession(PillRecipe.QI);

      for (int i = 0; i < 3; i++) {
         wrong.add(PillRecipe.Ingredient.CORE);
      }

      helper.assertTrue(wrong.outcome() == AlchemySession.Outcome.RUINED, "tiga salah harus gagal");
      AlchemySession good = new AlchemySession(PillRecipe.QI);
      good.recipe.order.forEach(good::add);
      helper.assertTrue(good.firing(), "urutan benar harus menyalakan api");

      for (int i = 0; i < 300 && good.outcome() == null; i++) {
         good.fan(good.heat() < good.zone());
         good.tick();
      }

      helper.assertTrue(good.outcome() == AlchemySession.Outcome.PERFECT, "api terjaga harus sempurna");
      AlchemySession hot = new AlchemySession(PillRecipe.QI);
      hot.recipe.order.forEach(hot::add);
      hot.fan(true);

      for (int i = 0; i < 100; i++) {
         hot.tick();
      }

      helper.assertTrue(hot.outcome() == AlchemySession.Outcome.EXPLODED, "api berlebih harus meledak");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void questBoardRules(GameTestHelper helper) {
      BoardQuests board = new BoardQuests();
      Random random = new Random(11L);
      board.update(0L, random);
      helper.assertTrue(board.open() >= 3 && board.open() <= 8, "jumlah quest terbuka");
      UUID player = UUID.randomUUID();
      int id = board.quests.get(0).id;
      helper.assertTrue(board.accept(id, player, 0L, random), "quest harus bisa diambil");
      helper.assertTrue(!board.accept(id, UUID.randomUUID(), 0L, random), "quest tidak bisa diambil dua kali");
      BoardQuests.Quest copy = BoardData.read(BoardData.write(board.find(id)));
      helper.assertTrue(copy != null && player.equals(copy.owner) && copy.count == board.find(id).count, "quest hilang saat disimpan");
      List<BoardQuests.Quest> lost = board.update(board.find(id).deadline, random);
      helper.assertTrue(lost.size() == 1 && board.find(id) == null, "lewat batas harus hilang");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void realmProgression(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      data.root = SpiritRoot.of(Element.FIRE);

      int steps;
      for (steps = 0; !data.atPeak() && steps < 200; steps++) {
         data.addProgress(1.0E7);
         helper.assertTrue(data.progress == (double)data.needed(), "kultivasi harus berhenti di batas lapis");
         data.advance();
      }

      helper.assertTrue(data.realm == Realm.HEAVENLY_DAO, "harus bisa mencapai ranah tertinggi");
      helper.assertTrue(steps == 51, "jumlah terobosan seharusnya 51, ternyata " + steps);
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void rootsAndTechniques(GameTestHelper helper) {
      Random random = new Random(7L);

      for (int i = 0; i < 2000; i++) {
         SpiritRoot root = SpiritRoot.roll(random);
         helper.assertTrue(!root.elements().isEmpty(), "akar tidak boleh kosong");
         helper.assertTrue(!Technique.available(root, Realm.QI, null).isEmpty(), "harus ada teknik");
         helper.assertTrue(Technique.available(root, Realm.MORTAL, CultivationPath.DEMONIC).isEmpty(), "fana belum punya teknik");
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void saveAndLoad(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      data.root = SpiritRoot.of(Element.ICE);
      data.realm = Realm.CORE;
      data.stage = 2;
      data.progress = 123.0;
      CultivationData copy = new CultivationData();
      copy.load(data.write());
      helper.assertTrue(copy.realm == Realm.CORE && copy.stage == 2 && copy.progress == 123.0 && copy.root.equals(data.root), "data berubah setelah disimpan");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void chanceRisesWhileCultivating(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      data.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
      data.realm = Realm.EMPEROR;
      double start = data.successChance();
      data.gainInsight(1.0);
      double slow = data.successChance() - start;
      helper.assertTrue(slow > 0.0, "bersila harus menaikkan peluang");
      data.addProgress(1000000.0);
      double before = data.successChance();
      data.gainInsight(1.0);
      helper.assertTrue(data.successChance() - before > slow * 3.0, "harus lebih cepat setelah kultivasi penuh");

      for (int i = 0; i < 1000; i++) {
         data.gainInsight(2.0);
      }

      helper.assertTrue(data.insight == 0.5, "tambahan peluang harus dibatasi");
      helper.assertTrue(data.successChance() <= 1.0, "peluang tidak boleh lebih dari 100%");
      data.advance();
      helper.assertTrue(data.insight == 0.0, "tambahan peluang harus kembali nol setelah menerobos");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void structuresLoaded(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      Registry<Structure> structures = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
      Registry<StructureSet> sets = server.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);

      for (String name : new String[]{"paviliun", "altar_urat", "makam_kuno"}) {
         helper.assertTrue(structures.containsKey(ResourceKey.create(Registries.STRUCTURE, JalanDao.id(name))), "struktur hilang: " + name);
         helper.assertTrue(sets.containsKey(ResourceKey.create(Registries.STRUCTURE_SET, JalanDao.id(name))), "structure_set hilang: " + name);
         Optional<StructureTemplate> template = server.getStructureManager().get(JalanDao.id(name));
         helper.assertTrue(template.isPresent() && template.get().getSize().getX() > 5, "template hilang: " + name);
      }

      Map<String, RegistryObject<Block>> seals = Map.of(
         "altar_urat", ModContent.SEAL_TIGER, "makam_kuno", ModContent.SEAL_REMNANT, "sekte", ModContent.SEAL_DEMON
      );
      seals.forEach(
         (namex, seal) -> helper.assertTrue(
               !((StructureTemplate)server.getStructureManager().get(JalanDao.id(namex)).orElseThrow())
                  .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), (Block)seal.get())
                  .isEmpty(),
               "segel hilang dari struktur: " + namex
            )
      );
      Map<String, Integer> expected = Map.of("paviliun", 1, "altar_urat", 1, "sekte", 10, "sekte_sejuk", 10);
      expected.forEach((namex, count) -> {
         CompoundTag saved = ((StructureTemplate)server.getStructureManager().get(JalanDao.id(namex)).orElseThrow()).save(new CompoundTag());
         helper.assertTrue(saved.getList("entities", 10).size() == count, "jumlah NPC salah di " + namex);
      });

      for (BossKind kind : BossKind.values()) {
         helper.assertTrue(server.getLootData().getLootTable(JalanDao.id("entities/" + kind.id)) != LootTable.EMPTY, "jarahan bos hilang: " + kind.id);
      }

      for (String table : new String[]{"paviliun", "altar", "makam", "makam_kecil", "sekte", "sekte_pusaka"}) {
         helper.assertTrue(server.getLootData().getLootTable(JalanDao.id("chests/" + table)) != LootTable.EMPTY, "loot hilang: " + table);
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void attributesScale(GameTestHelper helper) {
      FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
      CultivationData data = new CultivationData();
      data.realm = Realm.CORE;
      Cultivation.applyAttributes(player, data);
      float core = player.getMaxHealth();
      data.realm = Realm.MORTAL;
      Cultivation.applyAttributes(player, data);
      helper.assertTrue(player.getMaxHealth() == 8.0F && core > 8.0F, "Fana 4 hati, Core Formation lebih banyak");
      helper.assertTrue(
         Realm.SPIRIT.maxHearts(2) < Realm.RADIANT.maxHearts(2)
            && Realm.RADIANT.maxHearts(2) == 10
            && Realm.HEAVEN_EARTH.maxHearts(2) == 15
            && Realm.HEAVENLY_DAO.maxHearts(2) == 25,
         "batas hati tiap tingkat"
      );
      helper.assertTrue(
         !Realm.MORTAL.canSense(Realm.EMPEROR)
            && Realm.MORTAL.canSense(Realm.NASCENT)
            && !Realm.EMPEROR.canSense(Realm.SUPREME)
            && Realm.EMPEROR.canSense(Realm.SAINT)
            && !Realm.SPIRIT.canSense(Realm.RADIANT)
            && Realm.RADIANT.canSense(Realm.RADIANT),
         "aturan membaca ranah"
      );
      helper.succeed();
   }

   @GameTest(
      template = "empty",
      timeoutTicks = 200
   )
   public static void bossPhases(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
      BossEntity boss = (BossEntity)BossKind.TIGER.type().create(level);
      boss.moveTo((double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, 0.0F, 0.0F);
      boss.awaken(at, null, 1);
      level.addFreshEntity(boss);
      helper.assertTrue(boss.getPhase() == 1, "harus mulai di fase 1");
      boss.hurt(level.damageSources().generic(), 10000.0F);
      helper.assertTrue(boss.getHealth() >= boss.getMaxHealth() * 0.84F, "damage satu pukulan harus dibatasi");
      boss.setHealth(boss.getMaxHealth() * 0.5F);
      helper.runAfterDelay(10L, () -> {
         helper.assertTrue(boss.getPhase() == 2, "seharusnya fase 2, ternyata " + boss.getPhase());
         float health = boss.getHealth();
         boss.invulnerableTime = 0;
         boss.hurt(level.damageSources().generic(), 5.0F);
         helper.assertTrue(boss.getHealth() == health, "bos harus kebal saat berganti fase");
         boss.setHealth(boss.getMaxHealth() * 0.2F);
      });
      helper.runAfterDelay(20L, () -> {
         helper.assertTrue(boss.getPhase() == 3, "seharusnya fase 3, ternyata " + boss.getPhase());
         boss.kill();
         helper.assertTrue(!boss.isAlive(), "perintah kill harus tetap mempan");
         helper.succeed();
      });
   }

   @GameTest(
      template = "empty"
   )
   public static void bossSeal(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      BlockPos relative = new BlockPos(1, 1, 1);
      helper.setBlock(relative, (Block)ModContent.SEAL_REMNANT.get());
      BlockPos at = helper.absolutePos(relative);
      FakePlayer player = FakePlayerFactory.getMinecraft(level);
      BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
      AABB near = new AABB(at).inflate(8.0);
      level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
      helper.assertTrue(level.getEntitiesOfClass(BossEntity.class, near).isEmpty(), "klik pertama hanya memberi peringatan");
      level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
      List<BossEntity> bosses = level.getEntitiesOfClass(BossEntity.class, near, b -> b.kind() == BossKind.REMNANT);
      helper.assertTrue(bosses.size() == 1, "klik kedua harus membangkitkan bos, jumlahnya " + bosses.size());
      helper.assertTrue((Boolean)level.getBlockState(at).getValue(BossSealBlock.DORMANT), "segel harus beristirahat");
      level.getBlockState(at).tick(level, at, level.random);
      helper.assertTrue(!(Boolean)level.getBlockState(at).getValue(BossSealBlock.DORMANT), "segel harus pulih");
      bosses.forEach(b -> b.discard());
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void bossRewardsAndPressure(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      data.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
      data.realm = Realm.EMPEROR;
      double before = data.successChance();
      helper.assertTrue(BossRewards.apply(data, BossKind.TIGER), "kemenangan pertama memberi tanda");
      helper.assertTrue(data.progress > 0.0 && data.successChance() > before + 0.19, "hadiah kultivasi dan peluang");
      data.realm = Realm.QI;
      helper.assertTrue(!BossRewards.apply(data, BossKind.TIGER) && data.markCount() == 1, "tanda tidak boleh dobel");
      CultivationData copy = new CultivationData();
      copy.load(data.write());
      helper.assertTrue(copy.bossMarks == data.bossMarks, "tanda Dao harus tersimpan");
      BossEntity demon = (BossEntity)BossKind.DEMON.type().create(helper.getLevel());
      helper.assertTrue(demon.suppression(data) < 1.0F, "ranah rendah harus tertekan");
      data.realm = Realm.CORE;
      helper.assertTrue(demon.suppression(data) == 1.0F, "ranah setara tidak tertekan");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcRoster(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      helper.assertTrue(NpcKind.values().length == 22, "harus ada 22 jenis NPC");
      EnumSet<Realm> realms = EnumSet.noneOf(Realm.class);

      for (NpcKind kind : NpcKind.values()) {
         realms.add(kind.realm);
         CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
         npc.setKind(kind);
         helper.assertTrue((double)npc.getMaxHealth() == kind.maxHealth() && npc.getHealth() == npc.getMaxHealth(), "nyawa salah: " + kind.id);
         CompoundTag tag = new CompoundTag();
         npc.saveWithoutId(tag);
         CultivatorEntity copy = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
         copy.load(tag);
         helper.assertTrue(copy.kind() == kind && (double)copy.getMaxHealth() == kind.maxHealth(), "jenis hilang setelah disimpan: " + kind.id);
         CompoundTag bare = new CompoundTag();
         bare.putString("Kind", kind.id);
         CultivatorEntity placed = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
         placed.load(bare);
         helper.assertTrue(placed.kind() == kind && (double)placed.getHealth() == kind.maxHealth(), "NPC struktur salah: " + kind.id);
         helper.assertTrue(!kind.can(NpcKind.Cap.TRADE) || !npc.getOffers().isEmpty(), "dagangan kosong: " + kind.id);
         helper.assertTrue(!kind.can(NpcKind.Cap.QUEST) || !NpcQuests.of(kind).isEmpty(), "misi kosong: " + kind.id);
      }

      EnumSet<Realm> expected = EnumSet.range(Realm.MORTAL, Realm.EMPEROR);
      helper.assertTrue(realms.containsAll(expected), "ranah Bumi sampai Kaisar harus punya NPC");
      RandomSource random = RandomSource.create(3L);

      for (int i = 0; i < 2000; i++) {
         NpcKind kind = NpcSpawner.pick(random, Realm.MORTAL, false);
         helper.assertTrue(!kind.hostile() || kind.realm.ordinal() <= Realm.QI.ordinal(), "musuh terlalu kuat untuk fana: " + kind.id);
         helper.assertTrue(!NpcSpawner.pick(random, Realm.SPIRIT, true).hostile(), "Peaceful tidak boleh ada musuh");
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcQuests(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      NpcKind hunter = NpcKind.PEMBURU;
      helper.assertTrue(NpcQuests.status(data, hunter, 100L, 0) == NpcQuests.Status.AVAILABLE, "misi harus tersedia");
      helper.assertTrue(!NpcQuests.onKill(data), "belum ada misi yang diterima");
      NpcQuests.accept(data, hunter);

      for (int i = 0; i < 5; i++) {
         NpcQuests.onKill(data);
      }

      CultivationData copy = new CultivationData();
      copy.load(data.write());
      helper.assertTrue(NpcQuests.status(copy, hunter, 100L, 0) == NpcQuests.Status.READY, "lima buruan harus menyelesaikan misi");
      NpcQuests.complete(copy, hunter, 100L);
      helper.assertTrue(copy.progress > 0.0, "misi memberi kultivasi");
      helper.assertTrue(NpcQuests.status(copy, hunter, 200L, 0) == NpcQuests.Status.COOLDOWN, "harus jeda sehari");
      helper.assertTrue(NpcQuests.status(copy, hunter, 24100L, 0) == NpcQuests.Status.AVAILABLE, "besok tersedia lagi");
      NpcKind master = NpcKind.KETUA_SEKTE;

      for (BossKind boss : BossKind.values()) {
         NpcQuests.accept(data, master);
         helper.assertTrue(NpcQuests.status(data, master, 0L, 0) == NpcQuests.Status.ACTIVE, "belum mengalahkan " + boss.id);
         data.bossMarks = data.bossMarks | boss.bit();
         helper.assertTrue(NpcQuests.status(data, master, 0L, 0) == NpcQuests.Status.READY, "tanda Dao menyelesaikan misi");
         NpcQuests.complete(data, master, 0L);
      }

      helper.assertTrue(NpcQuests.status(data, master, 0L, 0) == NpcQuests.Status.FINISHED, "rantai misi selesai");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcDuel(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      FakePlayer player = FakePlayerFactory.getMinecraft(level);
      CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
      npc.setKind(NpcKind.MURID_LUAR);
      BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
      npc.moveTo((double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, 0.0F, 0.0F);
      npc.startDuel(player);
      helper.assertTrue(npc.isDueling(player), "duel harus berjalan");
      npc.hurt(level.damageSources().generic(), 1000.0F);
      helper.assertTrue(npc.getHealth() == npc.getMaxHealth(), "pihak lain tidak boleh ikut melukai");
      npc.setHealth(npc.getMaxHealth() * 0.35F);
      helper.assertTrue(npc.suppression(new CultivationData()) < 1.0F, "fana tertekan oleh ranah Qi");
      npc.discard();
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void resourcesLoaded(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();

      for (String recipe : new String[]{
         "qi_pill",
         "foundation_pill",
         "golden_core_pill",
         "marrow_pill",
         "flying_sword",
         "meditation_mat",
         "dao_scroll",
         "talisman_tiger",
         "talisman_remnant",
         "talisman_demon"
      }) {
         helper.assertTrue(server.getRecipeManager().byKey(JalanDao.id(recipe)).isPresent(), "resep hilang: " + recipe);
      }

      Registry<PlacedFeature> features = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);

      for (String feature : new String[]{"spirit_stone_ore", "spirit_grass", "peta"}) {
         helper.assertTrue(features.containsKey(ResourceKey.create(Registries.PLACED_FEATURE, JalanDao.id(feature))), "worldgen hilang: " + feature);
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void realmsAndPaths(GameTestHelper helper) {
      helper.assertTrue(Realm.values().length == 16, "Fana ditambah 15 ranah");
      Map<Realm.Tier, List<Realm>> tiers = Arrays.stream(Realm.values()).collect(Collectors.groupingBy(r -> r.tier));
      helper.assertTrue(
         tiers.get(Realm.Tier.EARTH).size() == 6 && tiers.get(Realm.Tier.HEAVEN).size() == 5 && tiers.get(Realm.Tier.DIVINE).size() == 4,
         "pembagian tingkat salah"
      );

      for (Realm realm : Realm.values()) {
         helper.assertTrue(realm.strikeFraction() * (float)realm.tribulationStrikes() <= 1.4F, "tribulasi terlalu berat: " + realm);
      }

      for (CultivationPath path : CultivationPath.values()) {
         List<Technique> list = Technique.of(path);
         helper.assertTrue(list.size() == 5, "tiap jalan punya 5 teknik: " + path);
         helper.assertTrue(
            list.stream().anyMatch(t -> t.kind == Technique.Kind.MOVEMENT) && list.stream().anyMatch(t -> t.kind == Technique.Kind.BODY),
            "gerak dan raga: " + path
         );
         List<Technique> all = Technique.available(SpiritRoot.of(Element.FIRE), Realm.HEAVENLY_DAO, path);
         helper.assertTrue(all.size() == 6 && all.stream().allMatch(t -> t.path == path || t.element == Element.FIRE), "jurus jalan lain ikut terbuka: " + path);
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

   @GameTest(
      template = "empty"
   )
   public static void characterAndSect(GameTestHelper helper) {
      helper.assertTrue(CharacterCreation.clean("  Li §cWei\n  Han ", 32).equals("Li cWei Han"), "nama tidak dibersihkan");
      helper.assertTrue(CharacterCreation.clean("abcdefghijklmnopqrstu", 16).length() == 16, "nama tidak dipotong");
      CultivationData data = new CultivationData();
      data.created = true;
      data.fullName = "Li Wei Han";
      data.nickname = "Wei";
      data.path = CultivationPath.BUDDHIST;
      data.origin = Origin.SWAMP;
      SectDuties.join(data, Sect.MISTY_CLOUD, 0L);
      CultivationData copy = new CultivationData();
      copy.load(data.write());
      helper.assertTrue(
         copy.created
            && copy.nickname.equals("Wei")
            && copy.fullName.equals("Li Wei Han")
            && copy.path == CultivationPath.BUDDHIST
            && copy.origin == Origin.SWAMP
            && copy.sect == Sect.MISTY_CLOUD,
         "karakter hilang setelah disimpan"
      );
      long day = 24000L;
      helper.assertTrue(SectDuties.meditationBonus(copy, 0L) == 1.25, "bonus murid luar");
      helper.assertTrue(!SectDuties.complete(copy, SectDuties.Duty.OFFER, 3, day), "batu kurang");
      helper.assertTrue(SectDuties.complete(copy, SectDuties.Duty.OFFER, 4, day), "tugas harus selesai");
      helper.assertTrue(!SectDuties.complete(copy, SectDuties.Duty.OFFER, 4, day), "sekali sehari");
      helper.assertTrue(copy.contribution == 10, "jasa");
      helper.assertTrue(!SectDuties.suspended(copy, day * 4L) && SectDuties.suspended(copy, day * 5L), "tiga hari tenggang");
      helper.assertTrue(SectDuties.meditationBonus(copy, day * 5L) == 1.0, "hak dibekukan");

      for (int i = 0; i < 5; i++) {
         SectDuties.onKill(copy, day * 6L);
      }

      helper.assertTrue(SectDuties.complete(copy, SectDuties.Duty.HUNT, 0, day * 6L), "buruan sekte");
      CultivationData free = new CultivationData();
      SectDuties.join(free, Sect.NONE, 0L);
      helper.assertTrue(
         SectDuties.meditationBonus(free, 0L) == 1.0 && !SectDuties.suspended(free, day * 30L) && !SectDuties.complete(free, SectDuties.Duty.OFFER, 64, 0L),
         "tanpa sekte tidak ada hak dan kewajiban"
      );
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void birthplaces(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      MinecraftServer server = level.getServer();
      int i = 0;

      for (Origin origin : Origin.values()) {
         for (String folder : new String[]{"lahir", "harta"}) {
            helper.assertTrue(
               server.getLootData().getLootTable(JalanDao.id("chests/" + folder + "/" + origin.id())) != LootTable.EMPTY,
               "loot hilang: " + folder + " " + origin.id()
            );
         }

         SpawnSites.Result site = SpawnSites.create(level, origin, helper.absolutePos(new BlockPos(600 + 48 * i++, 1, 600)));
         BlockPos spawn = site.spawn();
         helper.assertTrue(level.getBlockState(spawn).is((Block)ModContent.MEDITATION_MAT.get()), "matras hilang: " + origin.id());
         helper.assertTrue(level.getBlockState(spawn.offset(0, 0, 3)).is((Block)StructureBlocks.DAO_CHEST.get()), "peti bekal hilang");
         helper.assertTrue(level.getBlockState(spawn.offset(-2, -2, 2)).is((Block)StructureBlocks.DAO_CHEST.get()), "peti harta hilang");
         helper.assertTrue(!level.getBlockState(spawn.offset(-2, -1, 2)).isAir(), "harta harus tertutup lantai");
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void structureBlocks(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      List<RegistryObject<Block>> all = StructureBlocks.ALL;
      HashSet<Item> made = new HashSet<>();

      for (Recipe<?> recipe : server.getRecipeManager().getRecipes()) {
         made.add(recipe.getResultItem(server.registryAccess()).getItem());
      }

      for (RegistryObject<Block> block : all) {
         helper.assertTrue(!made.contains(((Block)block.get()).asItem()), "blok bangunan punya resep: " + block.getId());
         helper.assertTrue(((Block)block.get()).getLootTable().equals(BuiltInLootTables.EMPTY), "blok bangunan menjatuhkan barang: " + block.getId());
      }

      for (String name : new String[]{
         "paviliun",
         "altar_urat",
         "makam_kuno",
         "sekte",
         "pulau_sekte",
         "pulau_roh",
         "pulau_kecil",
         "lahir_bamboo",
         "lahir_peach",
         "lahir_snow",
         "lahir_desert",
         "lahir_swamp",
         "lahir_plains"
      }) {
         CompoundTag saved = ((StructureTemplate)server.getStructureManager().get(JalanDao.id(name)).orElseThrow()).save(new CompoundTag());
         ListTag palette = saved.getList("palette", 10);

         for (int i = 0; i < palette.size(); i++) {
            String id = palette.getCompound(i).getString("Name");
            helper.assertTrue(
               id.startsWith("jalandao:") || id.equals("minecraft:air") || id.equals("minecraft:water") || id.equals("minecraft:spawner"),
               "blok bawaan di " + name + ": " + id
            );
         }
      }

      BlockPos relative = new BlockPos(1, 1, 1);
      helper.setBlock(relative, (Block)StructureBlocks.DAO_CHEST.get());
      DaoChestBlockEntity chest = (DaoChestBlockEntity)helper.getLevel().getBlockEntity(helper.absolutePos(relative));
      chest.setLootTable(JalanDao.id("chests/sekte_pusaka"), 5L);
      chest.unpackLootTable(null);
      helper.assertTrue(!chest.isEmpty(), "peti Dao tidak berisi jarahan");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void protectedArea(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      FakePlayer player = FakePlayerFactory.getMinecraft(level);
      BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
      helper.setBlock(new BlockPos(1, 2, 1), (Block)StructureBlocks.DAO_BRICKS.get());
      helper.assertTrue(!breakCanceled(level, at, player), "di luar area harus bisa dibongkar");
      ProtectionData.get(level).add(new BoundingBox(at));
      helper.assertTrue(breakCanceled(level, at, player), "area terlindungi masih bisa dibongkar");
      helper.setBlock(new BlockPos(1, 1, 1), (Block)StructureBlocks.DAO_CHEST.get());
      helper.assertTrue(!breakCanceled(level, at, player), "harta tersembunyi tidak bisa dibuka");
      Registry<Structure> structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
      Optional<Named<Structure>> tagged = structures.getTag(Protection.STRUCTURES);
      helper.assertTrue(tagged.isPresent() && tagged.get().size() == 7, "tag struktur terlindungi kosong");
      helper.succeed();
   }

   private static boolean breakCanceled(ServerLevel level, BlockPos at, Player player) {
      BreakEvent event = new BreakEvent(level, at, level.getBlockState(at), player);
      MinecraftForge.EVENT_BUS.post(event);
      return event.isCanceled();
   }

   @GameTest(
      template = "empty"
   )
   public static void duelTermsAndPunishment(GameTestHelper helper) {
      CultivationData data = new CultivationData();
      data.root = SpiritRoot.of(Element.FIRE);
      data.realm = Realm.QI;
      data.addProgress(1000000.0);
      DuelTerms terms = DuelTerms.of(data, NpcKind.MURID_LUAR, 100L);
      helper.assertTrue(terms.rewardAvailable() && terms.rewardProgress() > 0 && terms.penaltyProgress() > 0, "aturan duel salah");
      double before = data.progress;
      terms.punish(data, 100L);
      helper.assertTrue(data.progress == before - (double)terms.penaltyProgress(), "hukuman kultivasi salah");
      helper.assertTrue(DuelTerms.banSeconds(data, 100L) == 300, "jeda salah");
      helper.assertTrue(DuelTerms.banSeconds(data, 6100L) == 0, "jeda harus selesai");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void arenaAndGuide(GameTestHelper helper) {
      MinecraftServer server = helper.getLevel().getServer();
      ServerLevel arena = server.getLevel(Arena.DIMENSION);
      helper.assertTrue(arena != null, "dimensi arena tidak terdaftar");
      BlockPos center = Arena.center(3);
      Arena.build(arena, center);
      helper.assertTrue(arena.getBlockState(center).is((Block)StructureBlocks.COURTYARD_STONE.get()), "lantai arena hilang");
      helper.assertTrue(Protection.isProtected(arena, center), "arena harus terlindungi");
      helper.assertTrue(Arena.outside(center, (double)(center.getX() + 20), (double)(center.getY() + 1), (double)center.getZ()), "batas arena");
      helper.assertTrue(Guide.size() == 7, "halaman panduan: " + Guide.size());
      helper.succeed();
   }

   @GameTest(
      template = "empty",
      timeoutTicks = 400
   )
   public static void cultivatorFlies(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
      npc.setKind(NpcKind.PENDEKAR);
      BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
      helper.setBlock(new BlockPos(1, 1, 1), (Block)StructureBlocks.DAO_BRICKS.get());
      npc.moveTo((double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, 0.0F, 0.0F);
      npc.addTag("jalandao_terbang");
      level.addFreshEntity(npc);
      helper.runAfterDelay(60L, () -> {
         helper.assertTrue(npc.isAirborne() && npc.getY() > (double)(at.getY() + 2), "NPC tidak terbang: " + (npc.getY() - (double)at.getY()));
         npc.removeTag("jalandao_terbang");
      });
      helper.succeedWhen(() -> {
         helper.assertTrue(helper.getTick() > 61L && !npc.isAirborne() && !npc.isNoGravity(), "NPC belum mendarat");
         npc.discard();
      });
   }

   @GameTest(
      template = "empty"
   )
   public static void npcBrainChoices(GameTestHelper helper) {
      NpcBrain.Context c = new NpcBrain.Context();
      c.threatened = true;
      helper.assertTrue(NpcBrain.decide(c) == NpcBrain.Activity.FIGHT, "harus melawan");
      c.health = 0.2F;
      helper.assertTrue(NpcBrain.decide(c) == NpcBrain.Activity.FLEE, "harus kabur");
      c.threatened = false;
      helper.assertTrue(NpcBrain.decide(c) == NpcBrain.Activity.MEDITATE, "harus memulihkan diri");
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void residentRespawns(GameTestHelper helper) {
      ServerLevel level = helper.getLevel();
      BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
      RespawnData data = RespawnData.get(level);
      CultivatorEntity npc = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(level);
      npc.setKind(NpcKind.PETANI);
      npc.moveTo((double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, 0.0F, 0.0F);
      npc.settle(at);
      level.addFreshEntity(npc);
      npc.kill();
      RespawnData.Entry entry = data.waiting.stream().filter(e -> e.home().equals(at)).findFirst().orElse(null);
      helper.assertTrue(entry != null && entry.due() >= level.getGameTime() + 48000L, "kematian penetap tidak dicatat");
      NpcRespawn.revive(level, entry.due());
      helper.assertTrue(data.waiting.stream().noneMatch(e -> e.home().equals(at)), "NPC tidak muncul lagi");
      level.getEntitiesOfClass(CultivatorEntity.class, new AABB(at).inflate(2.0)).forEach(e -> e.discard());
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void sectLayoutCounts(GameTestHelper helper) {
      Class<Region> region = Region.class;
      EnumMap<Region, Integer> counts = new EnumMap<>(region);

      for (SectLayout.Place place : SectLayout.all(helper.getLevel().getSeed())) {
         helper.assertTrue(Region.at(place.x(), place.z()) == place.region(), "sekte salah wilayah: " + place.name());
         counts.merge(place.region(), Integer.valueOf(1), Integer::sum);
      }

      helper.assertTrue(counts.toString().equals("{CENTRAL=10, NORTH=4, SOUTH=7, EAST=4, WEST=3}"), "jumlah sekte: " + counts);
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void mapBlocksExist(GameTestHelper helper) {
      HashSet<String> used = new HashSet<>();
      used.add("jalandao:foundation_stone");

      for (MapPlan.Settlement town : MapPlan.SETTLEMENTS) {
         if (town.kind() != MapPlan.Kind.CAPITAL) {
            for (int x = 0; x < town.kind().size; x++) {
               for (int z = 0; z < town.kind().size; z++) {
                  CityShape.column(town, x, z, (y, blockx) -> used.add(blockx));
               }
            }
         }
      }

      RegistryLookup<Block> blocks = BuiltInRegistries.BLOCK.asLookup();

      for (String block : used) {
         try {
            BlockStateParser.parseForBlock(blocks, block, false);
         } catch (CommandSyntaxException var6) {
            helper.fail("blok peta tidak dikenal: " + block);
         }
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void sectShapes(GameTestHelper helper) {
      RegistryLookup<Block> blocks = BuiltInRegistries.BLOCK.asLookup();

      for (SectLayout.Place place : SectLayout.all(1L)) {
         Canvas canvas = SectShape.build(place.name());
         helper.assertTrue(canvas.npcs.size() == 9, "jumlah NPC salah di " + place.name());

         for (Coast.Facing facing : Coast.Facing.values()) {
            for (String block : new HashSet<>(canvas.blocks.values())) {
               try {
                  BlockStateParser.parseForBlock(blocks, facing.turn(block), false);
               } catch (CommandSyntaxException var12) {
                  helper.fail("blok sekte tidak dikenal: " + block);
               }
            }
         }
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void beastsReplaceHostiles(GameTestHelper helper) {
      for (BeastKind kind : BeastKind.values()) {
         BeastEntity beast = (BeastEntity)helper.spawn(ModEntities.beast(kind), new BlockPos(1, 2, 1));
         helper.assertTrue(beast.getMaxHealth() == (float)kind.health, "nyawa salah: " + kind.id);
         helper.assertTrue(
            helper.getLevel().getServer().getResourceManager().getResource(JalanDao.id("loot_tables/entities/" + kind.id + ".json")).isPresent(),
            "tanpa hasil buruan: " + kind.id
         );
         beast.discard();
      }

      for (EntityType<? extends Monster> type : List.of(EntityType.ZOMBIE, EntityType.CREEPER, EntityType.ENDERMAN)) {
         Monster mob = (Monster)type.create(helper.getLevel());
         mob.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))));
         helper.assertTrue(!helper.getLevel().addFreshEntity(mob), "mob bawaan masih muncul: " + type);
      }

      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void worldRegions(GameTestHelper helper) {
      helper.assertTrue(
         Region.at(0, 0) == Region.CENTRAL
            && Region.at(0, -9000) == Region.NORTH
            && Region.at(0, 9000) == Region.SOUTH
            && Region.at(9000, 0) == Region.EAST
            && Region.at(-9000, 0) == Region.WEST,
         "pembagian wilayah salah"
      );
      helper.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void soundsRegistered(GameTestHelper helper) {
      helper.assertTrue(ModSounds.GONG.isPresent() && ModSounds.MUSIC_MENU.isPresent(), "suara tidak terdaftar");
      helper.succeed();
   }
}
