package com.mrlowpr.jalandao.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.alchemy.AlchemySession;
import com.mrlowpr.jalandao.alchemy.PillRecipe;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.block.AscensionGateBlock;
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
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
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
import com.mrlowpr.jalandao.worldgen.map.RoadLayout;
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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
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
   public static void ascensionGateRequirements(GameTestHelper var0) {
      ResourceKey var1 = AscensionGateBlock.HEAVEN;
      ResourceKey var2 = AscensionGateBlock.CELESTIAL;
      var0.assertTrue(
         AscensionGateBlock.requiredRealm(Level.OVERWORLD, var1) == Realm.EMPEROR, "Radiant tetap harus menerobos ke Emperor sebelum memasuki Heaven"
      );
      var0.assertTrue(AscensionGateBlock.requiredRealm(var1, var2) == Realm.YIN_YANG, "Heaven and Earth harus menerobos ke Yin and Yang");
      var0.assertTrue(
         AscensionGateBlock.requiredRealm(var2, var1) == Realm.MORTAL && AscensionGateBlock.requiredRealm(var1, Level.OVERWORLD) == Realm.MORTAL,
         "turun kembali tidak mensyaratkan ranah"
      );
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void playerProfileProgression(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.load(new CompoundTag());
      PlayerProfile var2 = PlayerProfile.from(var1);
      var0.assertTrue(
         var2.title() == PlayerProfile.Title.NONE && var2.job() == PlayerProfile.Job.NONE && var2.title().meditationMultiplier() == 1.0,
         "profil lama atau baru mulai tanpa gelar, profesi, dan bonus"
      );
      var1.contractsCompleted = 1;
      var0.assertTrue(
         PlayerProfile.from(var1).job() == PlayerProfile.Job.ADVENTURER && PlayerProfile.from(var1).title() == PlayerProfile.Title.NONE,
         "profesi muncul sebelum gelar"
      );
      var1.contractsCompleted = 4;
      var0.assertTrue(PlayerProfile.from(var1).title() == PlayerProfile.Title.CONTRACTOR, "empat misi membuka gelar");
      var1.perfectBrews = 8;
      CultivationData var3 = new CultivationData();
      var3.load(var1.write());
      var0.assertTrue(
         PlayerProfile.from(var3).title() == PlayerProfile.Title.PILL_ADEPT && var3.contractsCompleted == 4, "progres bertahan dan gelar tertinggi aktif"
      );

      for (BossKind var7 : BossKind.values()) {
         BossRewards.apply(var3, var7);
      }

      PlayerProfile var8 = PlayerProfile.from(var3);
      var0.assertTrue(
         var8.title() == PlayerProfile.Title.BEAST_CONQUEROR && var8.job() == PlayerProfile.Job.BEAST_HUNTER && var8.title().bonus() == 9,
         "tiga kemenangan unik membuka gelar tertinggi"
      );
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void alchemyRules(GameTestHelper var0) {
      AlchemySession var1 = new AlchemySession(PillRecipe.QI);

      for (int var2 = 0; var2 < 3; var2++) {
         var1.add(PillRecipe.Ingredient.CORE);
      }

      var0.assertTrue(var1.outcome() == AlchemySession.Outcome.RUINED, "tiga salah harus gagal");
      AlchemySession var5 = new AlchemySession(PillRecipe.QI);
      var5.recipe.order.forEach(var5::add);
      var0.assertTrue(var5.firing(), "urutan benar harus menyalakan api");

      for (int var3 = 0; var3 < 300 && var5.outcome() == null; var3++) {
         var5.fan(var5.heat() < var5.zone());
         var5.tick();
      }

      var0.assertTrue(var5.outcome() == AlchemySession.Outcome.PERFECT, "api terjaga harus sempurna");
      AlchemySession var6 = new AlchemySession(PillRecipe.QI);
      var6.recipe.order.forEach(var6::add);
      var6.fan(true);

      for (int var4 = 0; var4 < 100; var4++) {
         var6.tick();
      }

      var0.assertTrue(var6.outcome() == AlchemySession.Outcome.EXPLODED, "api berlebih harus meledak");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void questBoardRules(GameTestHelper var0) {
      BoardQuests var1 = new BoardQuests();
      Random var2 = new Random(11L);
      var1.update(0L, var2);
      var0.assertTrue(var1.open() >= 3 && var1.open() <= 8, "jumlah quest terbuka");
      UUID var3 = UUID.randomUUID();
      int var4 = var1.quests.get(0).id;
      var0.assertTrue(var1.accept(var4, var3, 0L, var2), "quest harus bisa diambil");
      var0.assertTrue(!var1.accept(var4, UUID.randomUUID(), 0L, var2), "quest tidak bisa diambil dua kali");
      BoardQuests.Quest var5 = BoardData.read(BoardData.write(var1.find(var4)));
      var0.assertTrue(var5 != null && var3.equals(var5.owner) && var5.count == var1.find(var4).count, "quest hilang saat disimpan");
      List var6 = var1.update(var1.find(var4).deadline, var2);
      var0.assertTrue(var6.size() == 1 && var1.find(var4) == null, "lewat batas harus hilang");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void realmProgression(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.root = SpiritRoot.of(Element.FIRE);

      int var2;
      for (var2 = 0; !var1.atPeak() && var2 < 200; var2++) {
         var1.addProgress(1.0E7);
         var0.assertTrue(var1.progress == (double)var1.needed(), "kultivasi harus berhenti di batas lapis");
         var1.advance();
      }

      var0.assertTrue(var1.realm == Realm.HEAVENLY_DAO, "harus bisa mencapai ranah tertinggi");
      var0.assertTrue(var2 == 51, "jumlah terobosan seharusnya 51, ternyata " + var2);
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void rootsAndTechniques(GameTestHelper var0) {
      Random var1 = new Random(7L);

      for (int var2 = 0; var2 < 2000; var2++) {
         SpiritRoot var3 = SpiritRoot.roll(var1);
         var0.assertTrue(!var3.elements().isEmpty(), "akar tidak boleh kosong");
         var0.assertTrue(!Technique.available(var3, Realm.QI, null).isEmpty(), "harus ada teknik");
         var0.assertTrue(Technique.available(var3, Realm.MORTAL, CultivationPath.DEMONIC).isEmpty(), "fana belum punya teknik");
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void saveAndLoad(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.root = SpiritRoot.of(Element.ICE);
      var1.realm = Realm.CORE;
      var1.stage = 2;
      var1.progress = 123.0;
      CultivationData var2 = new CultivationData();
      var2.load(var1.write());
      var0.assertTrue(var2.realm == Realm.CORE && var2.stage == 2 && var2.progress == 123.0 && var2.root.equals(var1.root), "data berubah setelah disimpan");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void chanceRisesWhileCultivating(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
      var1.realm = Realm.EMPEROR;
      double var2 = var1.successChance();
      var1.gainInsight(1.0);
      double var4 = var1.successChance() - var2;
      var0.assertTrue(var4 > 0.0, "bersila harus menaikkan peluang");
      var1.addProgress(1000000.0);
      double var6 = var1.successChance();
      var1.gainInsight(1.0);
      var0.assertTrue(var1.successChance() - var6 > var4 * 3.0, "harus lebih cepat setelah kultivasi penuh");

      for (int var8 = 0; var8 < 1000; var8++) {
         var1.gainInsight(2.0);
      }

      var0.assertTrue(var1.insight == 0.5, "tambahan peluang harus dibatasi");
      var0.assertTrue(var1.successChance() <= 1.0, "peluang tidak boleh lebih dari 100%");
      var1.advance();
      var0.assertTrue(var1.insight == 0.0, "tambahan peluang harus kembali nol setelah menerobos");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void structuresLoaded(GameTestHelper var0) {
      MinecraftServer var1 = var0.getLevel().getServer();
      Registry var2 = var1.registryAccess().registryOrThrow(Registries.STRUCTURE);
      Registry var3 = var1.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);

      for (String var7 : new String[]{"paviliun", "altar_urat", "makam_kuno"}) {
         var0.assertTrue(var2.containsKey(ResourceKey.create(Registries.STRUCTURE, JalanDao.id(var7))), "struktur hilang: " + var7);
         var0.assertTrue(var3.containsKey(ResourceKey.create(Registries.STRUCTURE_SET, JalanDao.id(var7))), "structure_set hilang: " + var7);
         Optional var8 = var1.getStructureManager().get(JalanDao.id(var7));
         var0.assertTrue(var8.isPresent() && ((StructureTemplate)var8.get()).getSize().getX() > 5, "template hilang: " + var7);
      }

      Map var10 = Map.of("altar_urat", ModContent.SEAL_TIGER, "makam_kuno", ModContent.SEAL_REMNANT, "sekte", ModContent.SEAL_DEMON);
      var10.forEach(
         (var2x, var3x) -> var0.assertTrue(
               !((StructureTemplate)var1.getStructureManager().get(JalanDao.id(var2x)).orElseThrow())
                  .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), (Block)var3x.get())
                  .isEmpty(),
               "segel hilang dari struktur: " + var2x
            )
      );
      Map var11 = Map.of("paviliun", 1, "altar_urat", 1, "sekte", 10, "sekte_sejuk", 10);
      var11.forEach((var2x, var3x) -> {
         CompoundTag var4 = ((StructureTemplate)var1.getStructureManager().get(JalanDao.id(var2x)).orElseThrow()).save(new CompoundTag());
         var0.assertTrue(var4.getList("entities", 10).size() == var3x, "jumlah NPC salah di " + var2x);
      });

      for (BossKind var9 : BossKind.values()) {
         var0.assertTrue(var1.getLootData().getLootTable(JalanDao.id("entities/" + var9.id)) != LootTable.EMPTY, "jarahan bos hilang: " + var9.id);
      }

      for (String var18 : new String[]{"paviliun", "altar", "makam", "makam_kecil", "sekte", "sekte_pusaka"}) {
         var0.assertTrue(var1.getLootData().getLootTable(JalanDao.id("chests/" + var18)) != LootTable.EMPTY, "loot hilang: " + var18);
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void attributesScale(GameTestHelper var0) {
      FakePlayer var1 = FakePlayerFactory.getMinecraft(var0.getLevel());
      CultivationData var2 = new CultivationData();
      var2.realm = Realm.CORE;
      Cultivation.applyAttributes(var1, var2);
      float var3 = var1.getMaxHealth();
      var2.realm = Realm.MORTAL;
      Cultivation.applyAttributes(var1, var2);
      var0.assertTrue(var1.getMaxHealth() == 8.0F && var3 > 8.0F, "Fana 4 hati, Core Formation lebih banyak");
      var0.assertTrue(
         Realm.SPIRIT.maxHearts(2) < Realm.RADIANT.maxHearts(2)
            && Realm.RADIANT.maxHearts(2) == 10
            && Realm.HEAVEN_EARTH.maxHearts(2) == 15
            && Realm.HEAVENLY_DAO.maxHearts(2) == 25,
         "batas hati tiap tingkat"
      );
      var0.assertTrue(
         !Realm.MORTAL.canSense(Realm.EMPEROR)
            && Realm.MORTAL.canSense(Realm.NASCENT)
            && !Realm.EMPEROR.canSense(Realm.SUPREME)
            && Realm.EMPEROR.canSense(Realm.SAINT)
            && !Realm.SPIRIT.canSense(Realm.RADIANT)
            && Realm.RADIANT.canSense(Realm.RADIANT),
         "aturan membaca ranah"
      );
      var0.succeed();
   }

   @GameTest(
      template = "empty",
      timeoutTicks = 200
   )
   public static void bossPhases(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      BlockPos var2 = var0.absolutePos(new BlockPos(1, 2, 1));
      BossEntity var3 = (BossEntity)BossKind.TIGER.type().create(var1);
      var3.moveTo((double)var2.getX() + 0.5, (double)var2.getY(), (double)var2.getZ() + 0.5, 0.0F, 0.0F);
      var3.awaken(var2, null, 1);
      var1.addFreshEntity(var3);
      var0.assertTrue(var3.getPhase() == 1, "harus mulai di fase 1");
      var3.hurt(var1.damageSources().generic(), 10000.0F);
      var0.assertTrue(var3.getHealth() >= var3.getMaxHealth() * 0.84F, "damage satu pukulan harus dibatasi");
      var3.setHealth(var3.getMaxHealth() * 0.5F);
      var0.runAfterDelay(10L, () -> {
         var0.assertTrue(var3.getPhase() == 2, "seharusnya fase 2, ternyata " + var3.getPhase());
         float var3x = var3.getHealth();
         var3.invulnerableTime = 0;
         var3.hurt(var1.damageSources().generic(), 5.0F);
         var0.assertTrue(var3.getHealth() == var3x, "bos harus kebal saat berganti fase");
         var3.setHealth(var3.getMaxHealth() * 0.2F);
      });
      var0.runAfterDelay(20L, () -> {
         var0.assertTrue(var3.getPhase() == 3, "seharusnya fase 3, ternyata " + var3.getPhase());
         var3.kill();
         var0.assertTrue(!var3.isAlive(), "perintah kill harus tetap mempan");
         var0.succeed();
      });
   }

   @GameTest(
      template = "empty"
   )
   public static void bossSeal(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      BlockPos var2 = new BlockPos(1, 1, 1);
      var0.setBlock(var2, (Block)ModContent.SEAL_REMNANT.get());
      BlockPos var3 = var0.absolutePos(var2);
      FakePlayer var4 = FakePlayerFactory.getMinecraft(var1);
      BlockHitResult var5 = new BlockHitResult(Vec3.atCenterOf(var3), Direction.UP, var3, false);
      AABB var6 = new AABB(var3).inflate(8.0);
      var1.getBlockState(var3).use(var1, var4, InteractionHand.MAIN_HAND, var5);
      var0.assertTrue(var1.getEntitiesOfClass(BossEntity.class, var6).isEmpty(), "klik pertama hanya memberi peringatan");
      var1.getBlockState(var3).use(var1, var4, InteractionHand.MAIN_HAND, var5);
      List var7 = var1.getEntitiesOfClass(BossEntity.class, var6, var0x -> var0x.kind() == BossKind.REMNANT);
      var0.assertTrue(var7.size() == 1, "klik kedua harus membangkitkan bos, jumlahnya " + var7.size());
      var0.assertTrue((Boolean)var1.getBlockState(var3).getValue(BossSealBlock.DORMANT), "segel harus beristirahat");
      var1.getBlockState(var3).tick(var1, var3, var1.random);
      var0.assertTrue(!(Boolean)var1.getBlockState(var3).getValue(BossSealBlock.DORMANT), "segel harus pulih");
      var7.forEach(var0x -> var0x.discard());
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void bossRewardsAndPressure(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
      var1.realm = Realm.EMPEROR;
      double var2 = var1.successChance();
      var0.assertTrue(BossRewards.apply(var1, BossKind.TIGER), "kemenangan pertama memberi tanda");
      var0.assertTrue(var1.progress > 0.0 && var1.successChance() > var2 + 0.19, "hadiah kultivasi dan peluang");
      var1.realm = Realm.QI;
      var0.assertTrue(!BossRewards.apply(var1, BossKind.TIGER) && var1.markCount() == 1, "tanda tidak boleh dobel");
      CultivationData var4 = new CultivationData();
      var4.load(var1.write());
      var0.assertTrue(var4.bossMarks == var1.bossMarks, "tanda Dao harus tersimpan");
      BossEntity var5 = (BossEntity)BossKind.DEMON.type().create(var0.getLevel());
      var0.assertTrue(var5.suppression(var1) < 1.0F, "ranah rendah harus tertekan");
      var1.realm = Realm.CORE;
      var0.assertTrue(var5.suppression(var1) == 1.0F, "ranah setara tidak tertekan");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcRoster(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      var0.assertTrue(NpcKind.values().length == 22, "harus ada 22 jenis NPC");
      EnumSet var2 = EnumSet.noneOf(Realm.class);

      for (NpcKind var6 : NpcKind.values()) {
         var2.add(var6.realm);
         CultivatorEntity var7 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
         var7.setKind(var6);
         var0.assertTrue((double)var7.getMaxHealth() == var6.maxHealth() && var7.getHealth() == var7.getMaxHealth(), "nyawa salah: " + var6.id);
         CompoundTag var8 = new CompoundTag();
         var7.saveWithoutId(var8);
         CultivatorEntity var9 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
         var9.load(var8);
         var0.assertTrue(var9.kind() == var6 && (double)var9.getMaxHealth() == var6.maxHealth(), "jenis hilang setelah disimpan: " + var6.id);
         CompoundTag var10 = new CompoundTag();
         var10.putString("Kind", var6.id);
         CultivatorEntity var11 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
         var11.load(var10);
         var0.assertTrue(var11.kind() == var6 && (double)var11.getHealth() == var6.maxHealth(), "NPC struktur salah: " + var6.id);
         var0.assertTrue(!var6.can(NpcKind.Cap.TRADE) || !var7.getOffers().isEmpty(), "dagangan kosong: " + var6.id);
         var0.assertTrue(!var6.can(NpcKind.Cap.QUEST) || !NpcQuests.of(var6).isEmpty(), "misi kosong: " + var6.id);
      }

      EnumSet var12 = EnumSet.range(Realm.MORTAL, Realm.EMPEROR);
      var0.assertTrue(var2.containsAll(var12), "ranah Bumi sampai Kaisar harus punya NPC");
      RandomSource var13 = RandomSource.create(3L);

      for (int var14 = 0; var14 < 2000; var14++) {
         NpcKind var15 = NpcSpawner.pick(var13, Realm.MORTAL, false);
         var0.assertTrue(!var15.hostile() || var15.realm.ordinal() <= Realm.QI.ordinal(), "musuh terlalu kuat untuk fana: " + var15.id);
         var0.assertTrue(!NpcSpawner.pick(var13, Realm.SPIRIT, true).hostile(), "Peaceful tidak boleh ada musuh");
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcQuests(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      NpcKind var2 = NpcKind.PEMBURU;
      var0.assertTrue(NpcQuests.status(var1, var2, 100L, 0) == NpcQuests.Status.AVAILABLE, "misi harus tersedia");
      var0.assertTrue(!NpcQuests.onKill(var1), "belum ada misi yang diterima");
      NpcQuests.accept(var1, var2);

      for (int var3 = 0; var3 < 5; var3++) {
         NpcQuests.onKill(var1);
      }

      CultivationData var9 = new CultivationData();
      var9.load(var1.write());
      var0.assertTrue(NpcQuests.status(var9, var2, 100L, 0) == NpcQuests.Status.READY, "lima buruan harus menyelesaikan misi");
      NpcQuests.complete(var9, var2, 100L);
      var0.assertTrue(var9.progress > 0.0, "misi memberi kultivasi");
      var0.assertTrue(NpcQuests.status(var9, var2, 200L, 0) == NpcQuests.Status.COOLDOWN, "harus jeda sehari");
      var0.assertTrue(NpcQuests.status(var9, var2, 24100L, 0) == NpcQuests.Status.AVAILABLE, "besok tersedia lagi");
      NpcKind var4 = NpcKind.KETUA_SEKTE;

      for (BossKind var8 : BossKind.values()) {
         NpcQuests.accept(var1, var4);
         var0.assertTrue(NpcQuests.status(var1, var4, 0L, 0) == NpcQuests.Status.ACTIVE, "belum mengalahkan " + var8.id);
         var1.bossMarks = var1.bossMarks | var8.bit();
         var0.assertTrue(NpcQuests.status(var1, var4, 0L, 0) == NpcQuests.Status.READY, "tanda Dao menyelesaikan misi");
         NpcQuests.complete(var1, var4, 0L);
      }

      var0.assertTrue(NpcQuests.status(var1, var4, 0L, 0) == NpcQuests.Status.FINISHED, "rantai misi selesai");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void npcDuel(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      FakePlayer var2 = FakePlayerFactory.getMinecraft(var1);
      CultivatorEntity var3 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
      var3.setKind(NpcKind.MURID_LUAR);
      BlockPos var4 = var0.absolutePos(new BlockPos(1, 2, 1));
      var3.moveTo((double)var4.getX() + 0.5, (double)var4.getY(), (double)var4.getZ() + 0.5, 0.0F, 0.0F);
      var3.startDuel(var2);
      var0.assertTrue(var3.isDueling(var2), "duel harus berjalan");
      var3.hurt(var1.damageSources().generic(), 1000.0F);
      var0.assertTrue(var3.getHealth() == var3.getMaxHealth(), "pihak lain tidak boleh ikut melukai");
      var3.setHealth(var3.getMaxHealth() * 0.35F);
      var0.assertTrue(var3.suppression(new CultivationData()) < 1.0F, "fana tertekan oleh ranah Qi");
      var3.discard();
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void resourcesLoaded(GameTestHelper var0) {
      MinecraftServer var1 = var0.getLevel().getServer();

      for (String var5 : new String[]{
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
         var0.assertTrue(var1.getRecipeManager().byKey(JalanDao.id(var5)).isPresent(), "resep hilang: " + var5);
      }

      Registry var7 = var1.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);

      for (String var6 : new String[]{"spirit_stone_ore", "spirit_grass", "peta"}) {
         var0.assertTrue(var7.containsKey(ResourceKey.create(Registries.PLACED_FEATURE, JalanDao.id(var6))), "worldgen hilang: " + var6);
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void realmsAndPaths(GameTestHelper var0) {
      var0.assertTrue(Realm.values().length == 16, "Fana ditambah 15 ranah");
      Map var1 = Arrays.stream(Realm.values()).collect(Collectors.groupingBy(var0x -> var0x.tier));
      var0.assertTrue(
         ((List)var1.get(Realm.Tier.EARTH)).size() == 6 && ((List)var1.get(Realm.Tier.HEAVEN)).size() == 5 && ((List)var1.get(Realm.Tier.DIVINE)).size() == 4,
         "pembagian tingkat salah"
      );

      for (Realm var5 : Realm.values()) {
         var0.assertTrue(var5.strikeFraction() * (float)var5.tribulationStrikes() <= 1.4F, "tribulasi terlalu berat: " + var5);
      }

      for (CultivationPath var13 : CultivationPath.values()) {
         List var6 = Technique.of(var13);
         var0.assertTrue(var6.size() == 5, "tiap jalan punya 5 teknik: " + var13);
         var0.assertTrue(
            var6.stream().anyMatch(var0x -> var0x.kind == Technique.Kind.MOVEMENT) && var6.stream().anyMatch(var0x -> var0x.kind == Technique.Kind.BODY),
            "gerak dan raga: " + var13
         );
         List var7 = Technique.available(SpiritRoot.of(Element.FIRE), Realm.HEAVENLY_DAO, var13);
         var0.assertTrue(
            var7.size() == 6 && var7.stream().allMatch(var1x -> var1x.path == var13 || var1x.element == Element.FIRE),
            "jurus jalan lain ikut terbuka: " + var13
         );
         var0.assertTrue(Sect.choices(var13).size() >= 2 && Sect.choices(var13).get(0) == Sect.NONE, "pilihan sekte: " + var13);
      }

      CultivationData var9 = new CultivationData();
      var9.root = SpiritRoot.of(Element.METAL, Element.WOOD, Element.WATER, Element.FIRE);
      var9.realm = Realm.EMPEROR;
      double var11 = var9.successChance();
      var9.path = CultivationPath.RIGHTEOUS;
      var0.assertTrue(var9.successChance() > var11 + 0.09, "Jalan Lurus menambah peluang");
      var9.path = CultivationPath.DEMONIC;
      var0.assertTrue(var9.successChance() < var11 - 0.09, "Jalan Iblis mengurangi peluang");
      var9.path = null;
      var9.origin = Origin.PEACH;
      var0.assertTrue(var9.successChance() > var11 + 0.04, "anugerah Bukit Persik");
      int var14 = var9.maxQi();
      var9.origin = Origin.SNOW;
      var0.assertTrue(var9.maxQi() == var14 * 5 / 4, "anugerah Puncak Salju");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void characterAndSect(GameTestHelper var0) {
      var0.assertTrue(CharacterCreation.clean("  Li §cWei\n  Han ", 32).equals("Li cWei Han"), "nama tidak dibersihkan");
      var0.assertTrue(CharacterCreation.clean("abcdefghijklmnopqrstu", 16).length() == 16, "nama tidak dipotong");
      CultivationData var1 = new CultivationData();
      var1.created = true;
      var1.fullName = "Li Wei Han";
      var1.nickname = "Wei";
      var1.path = CultivationPath.BUDDHIST;
      var1.origin = Origin.SWAMP;
      SectDuties.join(var1, Sect.MISTY_CLOUD, 0L);
      CultivationData var2 = new CultivationData();
      var2.load(var1.write());
      var0.assertTrue(
         var2.created
            && var2.nickname.equals("Wei")
            && var2.fullName.equals("Li Wei Han")
            && var2.path == CultivationPath.BUDDHIST
            && var2.origin == Origin.SWAMP
            && var2.sect == Sect.MISTY_CLOUD,
         "karakter hilang setelah disimpan"
      );
      long var3 = 24000L;
      var0.assertTrue(SectDuties.meditationBonus(var2, 0L) == 1.25, "bonus murid luar");
      var0.assertTrue(!SectDuties.complete(var2, SectDuties.Duty.OFFER, 3, var3), "batu kurang");
      var0.assertTrue(SectDuties.complete(var2, SectDuties.Duty.OFFER, 4, var3), "tugas harus selesai");
      var0.assertTrue(!SectDuties.complete(var2, SectDuties.Duty.OFFER, 4, var3), "sekali sehari");
      var0.assertTrue(var2.contribution == 10, "jasa");
      var0.assertTrue(!SectDuties.suspended(var2, var3 * 4L) && SectDuties.suspended(var2, var3 * 5L), "tiga hari tenggang");
      var0.assertTrue(SectDuties.meditationBonus(var2, var3 * 5L) == 1.0, "hak dibekukan");

      for (int var5 = 0; var5 < 5; var5++) {
         SectDuties.onKill(var2, var3 * 6L);
      }

      var0.assertTrue(SectDuties.complete(var2, SectDuties.Duty.HUNT, 0, var3 * 6L), "buruan sekte");
      CultivationData var6 = new CultivationData();
      SectDuties.join(var6, Sect.NONE, 0L);
      var0.assertTrue(
         SectDuties.meditationBonus(var6, 0L) == 1.0 && !SectDuties.suspended(var6, var3 * 30L) && !SectDuties.complete(var6, SectDuties.Duty.OFFER, 64, 0L),
         "tanpa sekte tidak ada hak dan kewajiban"
      );
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void birthplaces(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      MinecraftServer var2 = var1.getServer();
      int var3 = 0;

      for (Origin var7 : Origin.values()) {
         for (String var11 : new String[]{"lahir", "harta"}) {
            var0.assertTrue(
               var2.getLootData().getLootTable(JalanDao.id("chests/" + var11 + "/" + var7.id())) != LootTable.EMPTY, "loot hilang: " + var11 + " " + var7.id()
            );
         }

         SpawnSites.Result var12 = SpawnSites.create(var1, var7, var0.absolutePos(new BlockPos(600 + 48 * var3++, 1, 600)));
         BlockPos var13 = var12.spawn();
         var0.assertTrue(var1.getBlockState(var13).is((Block)ModContent.MEDITATION_MAT.get()), "matras hilang: " + var7.id());
         var0.assertTrue(var1.getBlockState(var13.offset(0, 0, 3)).is((Block)StructureBlocks.DAO_CHEST.get()), "peti bekal hilang");
         var0.assertTrue(var1.getBlockState(var13.offset(-2, -2, 2)).is((Block)StructureBlocks.DAO_CHEST.get()), "peti harta hilang");
         var0.assertTrue(!var1.getBlockState(var13.offset(-2, -1, 2)).isAir(), "harta harus tertutup lantai");
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void structureBlocks(GameTestHelper var0) {
      MinecraftServer var1 = var0.getLevel().getServer();
      List var2 = StructureBlocks.ALL;
      HashSet var3 = new HashSet();

      for (Recipe var5 : var1.getRecipeManager().getRecipes()) {
         var3.add(var5.getResultItem(var1.registryAccess()).getItem());
      }

      for (RegistryObject var15 : var2) {
         var0.assertTrue(!var3.contains(((Block)var15.get()).asItem()), "blok bangunan punya resep: " + var15.getId());
         var0.assertTrue(((Block)var15.get()).getLootTable().equals(BuiltInLootTables.EMPTY), "blok bangunan menjatuhkan barang: " + var15.getId());
      }

      for (String var7 : new String[]{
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
         CompoundTag var8 = ((StructureTemplate)var1.getStructureManager().get(JalanDao.id(var7)).orElseThrow()).save(new CompoundTag());
         ListTag var9 = var8.getList("palette", 10);

         for (int var10 = 0; var10 < var9.size(); var10++) {
            String var11 = var9.getCompound(var10).getString("Name");
            var0.assertTrue(
               var11.startsWith("jalandao:") || var11.equals("minecraft:air") || var11.equals("minecraft:water") || var11.equals("minecraft:spawner"),
               "blok bawaan di " + var7 + ": " + var11
            );
         }
      }

      BlockPos var14 = new BlockPos(1, 1, 1);
      var0.setBlock(var14, (Block)StructureBlocks.DAO_CHEST.get());
      DaoChestBlockEntity var17 = (DaoChestBlockEntity)var0.getLevel().getBlockEntity(var0.absolutePos(var14));
      var17.setLootTable(JalanDao.id("chests/sekte_pusaka"), 5L);
      var17.unpackLootTable(null);
      var0.assertTrue(!var17.isEmpty(), "peti Dao tidak berisi jarahan");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void protectedArea(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      FakePlayer var2 = FakePlayerFactory.getMinecraft(var1);
      BlockPos var3 = var0.absolutePos(new BlockPos(1, 2, 1));
      var0.setBlock(new BlockPos(1, 2, 1), (Block)StructureBlocks.DAO_BRICKS.get());
      var0.assertTrue(!breakCanceled(var1, var3, var2), "di luar area harus bisa dibongkar");
      ProtectionData.get(var1).add(new BoundingBox(var3));
      var0.assertTrue(breakCanceled(var1, var3, var2), "area terlindungi masih bisa dibongkar");
      var0.setBlock(new BlockPos(1, 1, 1), (Block)StructureBlocks.DAO_CHEST.get());
      var0.assertTrue(!breakCanceled(var1, var3, var2), "harta tersembunyi tidak bisa dibuka");
      Registry var4 = var1.registryAccess().registryOrThrow(Registries.STRUCTURE);
      Optional var5 = var4.getTag(Protection.STRUCTURES);
      var0.assertTrue(var5.isPresent() && ((Named)var5.get()).size() == 7, "tag struktur terlindungi kosong");
      var0.succeed();
   }

   private static boolean breakCanceled(ServerLevel var0, BlockPos var1, Player var2) {
      BreakEvent var3 = new BreakEvent(var0, var1, var0.getBlockState(var1), var2);
      MinecraftForge.EVENT_BUS.post(var3);
      return var3.isCanceled();
   }

   @GameTest(
      template = "empty"
   )
   public static void duelTermsAndPunishment(GameTestHelper var0) {
      CultivationData var1 = new CultivationData();
      var1.root = SpiritRoot.of(Element.FIRE);
      var1.realm = Realm.QI;
      var1.addProgress(1000000.0);
      DuelTerms var2 = DuelTerms.of(var1, NpcKind.MURID_LUAR, 100L);
      var0.assertTrue(var2.rewardAvailable() && var2.rewardProgress() > 0 && var2.penaltyProgress() > 0, "aturan duel salah");
      double var3 = var1.progress;
      var2.punish(var1, 100L);
      var0.assertTrue(var1.progress == var3 - (double)var2.penaltyProgress(), "hukuman kultivasi salah");
      var0.assertTrue(DuelTerms.banSeconds(var1, 100L) == 300, "jeda salah");
      var0.assertTrue(DuelTerms.banSeconds(var1, 6100L) == 0, "jeda harus selesai");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void arenaAndGuide(GameTestHelper var0) {
      MinecraftServer var1 = var0.getLevel().getServer();
      ServerLevel var2 = var1.getLevel(Arena.DIMENSION);
      var0.assertTrue(var2 != null, "dimensi arena tidak terdaftar");
      BlockPos var3 = Arena.center(3);
      Arena.build(var2, var3);
      var0.assertTrue(var2.getBlockState(var3).is((Block)StructureBlocks.COURTYARD_STONE.get()), "lantai arena hilang");
      var0.assertTrue(Protection.isProtected(var2, var3), "arena harus terlindungi");
      var0.assertTrue(Arena.outside(var3, (double)(var3.getX() + 20), (double)(var3.getY() + 1), (double)var3.getZ()), "batas arena");
      var0.assertTrue(Guide.size() == 7, "halaman panduan: " + Guide.size());
      var0.succeed();
   }

   @GameTest(
      template = "empty",
      timeoutTicks = 400
   )
   public static void cultivatorFlies(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      CultivatorEntity var2 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
      var2.setKind(NpcKind.PENDEKAR);
      BlockPos var3 = var0.absolutePos(new BlockPos(1, 2, 1));
      var0.setBlock(new BlockPos(1, 1, 1), (Block)StructureBlocks.DAO_BRICKS.get());
      var2.moveTo((double)var3.getX() + 0.5, (double)var3.getY(), (double)var3.getZ() + 0.5, 0.0F, 0.0F);
      var2.addTag("jalandao_terbang");
      var1.addFreshEntity(var2);
      var0.runAfterDelay(
         60L,
         () -> {
            var0.assertTrue(
               var2.isAirborne() && var2.getY() > (double)(var3.getY() + 2), "NPC tidak terbang: " + (var2.getY() - (double)var3.getY())
            );
            var2.removeTag("jalandao_terbang");
         }
      );
      var0.succeedWhen(() -> {
         var0.assertTrue(var0.getTick() > 61L && !var2.isAirborne() && !var2.isNoGravity(), "NPC belum mendarat");
         var2.discard();
      });
   }

   @GameTest(
      template = "empty"
   )
   public static void npcBrainChoices(GameTestHelper var0) {
      NpcBrain.Context var1 = new NpcBrain.Context();
      var1.threatened = true;
      var0.assertTrue(NpcBrain.decide(var1) == NpcBrain.Activity.FIGHT, "harus melawan");
      var1.health = 0.2F;
      var0.assertTrue(NpcBrain.decide(var1) == NpcBrain.Activity.FLEE, "harus kabur");
      var1.threatened = false;
      var0.assertTrue(NpcBrain.decide(var1) == NpcBrain.Activity.MEDITATE, "harus memulihkan diri");
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void residentRespawns(GameTestHelper var0) {
      ServerLevel var1 = var0.getLevel();
      BlockPos var2 = var0.absolutePos(new BlockPos(1, 2, 1));
      RespawnData var3 = RespawnData.get(var1);
      CultivatorEntity var4 = (CultivatorEntity)((EntityType)ModEntities.CULTIVATOR.get()).create(var1);
      var4.setKind(NpcKind.PETANI);
      var4.moveTo((double)var2.getX() + 0.5, (double)var2.getY(), (double)var2.getZ() + 0.5, 0.0F, 0.0F);
      var4.settle(var2);
      var1.addFreshEntity(var4);
      var4.kill();
      RespawnData.Entry var5 = var3.waiting.stream().filter(var1x -> var1x.home().equals(var2)).findFirst().orElse(null);
      var0.assertTrue(var5 != null && var5.due() >= var1.getGameTime() + 48000L, "kematian penetap tidak dicatat");
      NpcRespawn.revive(var1, var5.due());
      var0.assertTrue(var3.waiting.stream().noneMatch(var1x -> var1x.home().equals(var2)), "NPC tidak muncul lagi");
      var1.getEntitiesOfClass(CultivatorEntity.class, new AABB(var2).inflate(2.0)).forEach(var0x -> var0x.discard());
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void sectLayoutCounts(GameTestHelper var0) {
      Class<Region> var1 = Region.class;
      EnumMap var2 = new EnumMap<>(var1);

      for (SectLayout.Place var4 : SectLayout.all(var0.getLevel().getSeed())) {
         var0.assertTrue(Region.at(var4.x(), var4.z()) == var4.region(), "sekte salah wilayah: " + var4.name());
         var2.merge(var4.region(), Integer.valueOf(1), Integer::sum);
      }

      var0.assertTrue(var2.toString().equals("{CENTRAL=10, NORTH=4, SOUTH=7, EAST=4, WEST=3}"), "jumlah sekte: " + var2);
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void mapBlocksExist(GameTestHelper var0) {
      HashSet var1 = new HashSet();
      var1.add("jalandao:foundation_stone");

      for (MapPlan.Settlement var3 : MapPlan.SETTLEMENTS) {
         if (var3.kind() != MapPlan.Kind.CAPITAL) {
            for (int var4 = 0; var4 < var3.kind().size; var4++) {
               for (int var5 = 0; var5 < var3.kind().size; var5++) {
                  CityShape.column(var3, var4, var5, (var1x, var2) -> var1.add(var2));
               }
            }
         }
      }

      RegistryLookup var7 = BuiltInRegistries.BLOCK.asLookup();

      for (String var9 : var1) {
         try {
            BlockStateParser.parseForBlock(var7, var9, false);
         } catch (CommandSyntaxException var6) {
            var0.fail("blok peta tidak dikenal: " + var9);
         }
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void sectShapes(GameTestHelper var0) {
      RegistryLookup var1 = BuiltInRegistries.BLOCK.asLookup();

      for (SectLayout.Place var3 : SectLayout.all(1L)) {
         Canvas var4 = SectShape.build(var3.name());
         var0.assertTrue(var4.npcs.size() == 9, "jumlah NPC salah di " + var3.name());

         for (Coast.Facing var8 : Coast.Facing.values()) {
            for (String var10 : new HashSet<>(var4.blocks.values())) {
               try {
                  BlockStateParser.parseForBlock(var1, var8.turn(var10), false);
               } catch (CommandSyntaxException var12) {
                  var0.fail("blok sekte tidak dikenal: " + var10);
               }
            }
         }
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void beastsReplaceHostiles(GameTestHelper var0) {
      for (BeastKind var4 : BeastKind.values()) {
         BeastEntity var5 = (BeastEntity)var0.spawn(ModEntities.beast(var4), new BlockPos(1, 2, 1));
         var0.assertTrue(var5.getMaxHealth() == (float)var4.health, "nyawa salah: " + var4.id);
         var0.assertTrue(
            var0.getLevel().getServer().getResourceManager().getResource(JalanDao.id("loot_tables/entities/" + var4.id + ".json")).isPresent(),
            "tanpa hasil buruan: " + var4.id
         );
         var5.discard();
      }

      for (EntityType var7 : List.of(EntityType.ZOMBIE, EntityType.CREEPER, EntityType.ENDERMAN)) {
         Monster var8 = (Monster)var7.create(var0.getLevel());
         var8.setPos(Vec3.atCenterOf(var0.absolutePos(new BlockPos(1, 2, 1))));
         var0.assertTrue(!var0.getLevel().addFreshEntity(var8), "mob bawaan masih muncul: " + var7);
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void worldRegions(GameTestHelper var0) {
      var0.assertTrue(
         Region.at(0, 0) == Region.CENTRAL
            && Region.at(0, -9000) == Region.NORTH
            && Region.at(0, 9000) == Region.SOUTH
            && Region.at(9000, 0) == Region.EAST
            && Region.at(-9000, 0) == Region.WEST,
         "pembagian wilayah salah"
      );
      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void roadLayoutAndBlocks(GameTestHelper var0) {
      RegistryLookup var1 = BuiltInRegistries.BLOCK.asLookup();

      for (String var5 : new String[]{
         "jalandao:road_lantern_post[facing=north]",
         "jalandao:road_lantern_post[facing=east]",
         "jalandao:road_milestone[facing=south]",
         "jalandao:road_milestone[facing=west]",
         "jalandao:blossom_trunk",
         "jalandao:spirit_leaves[persistent=true]"
      }) {
         try {
            BlockStateParser.parseForBlock(var1, var5, false);
         } catch (CommandSyntaxException var7) {
            var0.fail("blok jalan tidak dikenal: " + var5);
         }
      }

      MapPlan.Segment var8 = new MapPlan.Segment(0, 0, 0, 120);
      List var9 = List.of(var8);
      List var10 = RoadLayout.treesForChunk(var9, var9, List.of(), var0x -> Coast.Facing.SOUTH, 0, 16);
      var0.assertTrue(!var10.isEmpty(), "pohon pinggir jalan harus muncul");

      for (RoadLayout.TreeSpot var6 : var10) {
         var0.assertTrue(RoadLayout.measure(var8, var6.x(), var6.z()).dist() >= 5.2, "pohon menembus badan jalan");
      }

      var0.succeed();
   }

   @GameTest(
      template = "empty"
   )
   public static void soundsRegistered(GameTestHelper var0) {
      var0.assertTrue(ModSounds.GONG.isPresent() && ModSounds.MUSIC_MENU.isPresent(), "suara tidak terdaftar");
      var0.succeed();
   }
}
