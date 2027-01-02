package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.block.DaoChestBlockEntity;
import com.mrlowpr.jalandao.block.MeditationMatBlock;
import com.mrlowpr.jalandao.block.SpiritGrassBlock;
import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.boss.BossSealBlock;
import com.mrlowpr.jalandao.boss.TalismanItem;
import com.mrlowpr.jalandao.cultivation.Techniques;
import com.mrlowpr.jalandao.item.ArtifactSwordItem;
import com.mrlowpr.jalandao.item.BloodPearlItem;
import com.mrlowpr.jalandao.item.DaoScrollItem;
import com.mrlowpr.jalandao.item.FlyingSwordItem;
import com.mrlowpr.jalandao.item.PillItem;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModContent {
   private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "jalandao");
   private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "jalandao");
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "jalandao");
   private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "jalandao");
   public static final RegistryObject<BlockEntityType<DaoChestBlockEntity>> DAO_CHEST_ENTITY = BLOCK_ENTITIES.register(
      "dao_chest", () -> Builder.of(DaoChestBlockEntity::new, new Block[]{(Block)StructureBlocks.DAO_CHEST.get()}).build(null)
   );
   public static final RegistryObject<Block> SPIRIT_STONE_ORE = block(
      "spirit_stone_ore", () -> new DropExperienceBlock(Properties.copy(Blocks.IRON_ORE), UniformInt.of(1, 4))
   );
   public static final RegistryObject<Block> DEEPSLATE_SPIRIT_STONE_ORE = block(
      "deepslate_spirit_stone_ore", () -> new DropExperienceBlock(Properties.copy(Blocks.DEEPSLATE_IRON_ORE), UniformInt.of(1, 4))
   );
   public static final RegistryObject<Block> SPIRIT_GRASS = block(
      "spirit_grass",
      () -> new SpiritGrassBlock(
            Properties.of()
               .mapColor(MapColor.PLANT)
               .noCollission()
               .instabreak()
               .sound(SoundType.GRASS)
               .lightLevel(s -> 6)
               .offsetType(OffsetType.XZ)
               .pushReaction(PushReaction.DESTROY)
         )
   );
   public static final RegistryObject<Block> MEDITATION_MAT = block(
      "meditation_mat",
      () -> new MeditationMatBlock(Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.3F).sound(SoundType.WOOL).noOcclusion())
   );
   public static final RegistryObject<Block> SPIRIT_VEIN_CORE = block(
      "spirit_vein_core",
      () -> new Block(Properties.of().mapColor(MapColor.COLOR_CYAN).strength(12.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 13))
   );
   public static final RegistryObject<Item> GOLD_COIN = ITEMS.register("gold_coin", () -> new Item(new net.minecraft.world.item.Item.Properties()));
   public static final RegistryObject<Item> SPIRIT_STONE = ITEMS.register("spirit_stone", () -> new Item(new net.minecraft.world.item.Item.Properties()));
   public static final RegistryObject<Item> BEAST_CORE = ITEMS.register(
      "beast_core", () -> new Item(new net.minecraft.world.item.Item.Properties().rarity(Rarity.UNCOMMON))
   );
   public static final RegistryObject<Item> QI_PILL = ITEMS.register(
      "qi_pill", () -> new PillItem(PillItem.Kind.QI, new net.minecraft.world.item.Item.Properties())
   );
   public static final RegistryObject<Item> FOUNDATION_PILL = ITEMS.register(
      "foundation_pill", () -> new PillItem(PillItem.Kind.FOUNDATION, new net.minecraft.world.item.Item.Properties().rarity(Rarity.UNCOMMON))
   );
   public static final RegistryObject<Item> GOLDEN_CORE_PILL = ITEMS.register(
      "golden_core_pill", () -> new PillItem(PillItem.Kind.CORE, new net.minecraft.world.item.Item.Properties().rarity(Rarity.RARE))
   );
   public static final RegistryObject<Item> MARROW_PILL = ITEMS.register(
      "marrow_pill", () -> new PillItem(PillItem.Kind.MARROW, new net.minecraft.world.item.Item.Properties().rarity(Rarity.EPIC))
   );
   public static final RegistryObject<Item> FLYING_SWORD = ITEMS.register(
      "flying_sword", () -> new FlyingSwordItem(new net.minecraft.world.item.Item.Properties().stacksTo(1).rarity(Rarity.RARE))
   );
   public static final RegistryObject<Item> DAO_SCROLL = ITEMS.register(
      "dao_scroll", () -> new DaoScrollItem(new net.minecraft.world.item.Item.Properties().stacksTo(1))
   );
   public static final RegistryObject<Block> SEAL_TIGER = seal("seal_tiger", BossKind.TIGER);
   public static final RegistryObject<Block> SEAL_REMNANT = seal("seal_remnant", BossKind.REMNANT);
   public static final RegistryObject<Block> SEAL_DEMON = seal("seal_demon", BossKind.DEMON);
   public static final RegistryObject<Item> TALISMAN_TIGER = ITEMS.register(
      "talisman_tiger", () -> new TalismanItem(BossKind.TIGER, new net.minecraft.world.item.Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON))
   );
   public static final RegistryObject<Item> TALISMAN_REMNANT = ITEMS.register(
      "talisman_remnant", () -> new TalismanItem(BossKind.REMNANT, new net.minecraft.world.item.Item.Properties().stacksTo(16).rarity(Rarity.RARE))
   );
   public static final RegistryObject<Item> TALISMAN_DEMON = ITEMS.register(
      "talisman_demon", () -> new TalismanItem(BossKind.DEMON, new net.minecraft.world.item.Item.Properties().stacksTo(16).rarity(Rarity.EPIC))
   );
   public static final RegistryObject<Item> JADE_CLAW = ITEMS.register(
      "jade_claw", () -> new ArtifactSwordItem(Techniques.Artifact.CLAW, 3, -2.0F, new net.minecraft.world.item.Item.Properties().rarity(Rarity.RARE))
   );
   public static final RegistryObject<Item> SOUL_SWORD = ITEMS.register(
      "soul_sword", () -> new ArtifactSwordItem(Techniques.Artifact.SOUL, 4, -2.4F, new net.minecraft.world.item.Item.Properties().rarity(Rarity.RARE))
   );
   public static final RegistryObject<Item> BLOOD_PEARL = ITEMS.register(
      "blood_pearl", () -> new BloodPearlItem(new net.minecraft.world.item.Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
   );

   private ModContent() {
   }

   static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
      RegistryObject<Block> block = BLOCKS.register(name, supplier);
      ITEMS.register(name, () -> new BlockItem((Block)block.get(), new net.minecraft.world.item.Item.Properties()));
      return block;
   }

   private static RegistryObject<Block> seal(String name, BossKind kind) {
      return block(
         name,
         () -> new BossSealBlock(
               kind, Properties.of().mapColor(MapColor.DEEPSLATE).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.STONE).lightLevel(s -> 7)
            )
      );
   }

   public static void register(IEventBus bus) {
      StructureBlocks.load();
      BLOCK_ENTITIES.register(bus);
      BLOCKS.register(bus);
      ITEMS.register(bus);
      TABS.register(bus);
   }

   static {
      TABS.register(
         "main",
         () -> CreativeModeTab.builder()
               .title(Component.translatable("itemGroup.jalandao"))
               .icon(() -> new ItemStack((ItemLike)FLYING_SWORD.get()))
               .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept((ItemLike)e.get())))
               .build()
      );
   }
}
