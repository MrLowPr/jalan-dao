package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.block.DaoChestBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraftforge.registries.RegistryObject;

public final class StructureBlocks {
   public static final List<RegistryObject<Block>> ALL = new ArrayList<>();
   public static final RegistryObject<Block> DAO_BRICKS = add("dao_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CRACKED_DAO_BRICKS = add("cracked_dao_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> MOSSY_DAO_BRICKS = add("mossy_dao_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CARVED_DAO_STONE = add("carved_dao_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> DAO_BRICK_STAIRS = add(
      "dao_brick_stairs", () -> new StairBlock(() -> ((Block)DAO_BRICKS.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> DAO_BRICK_WALL = add("dao_brick_wall", () -> new WallBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> POLISHED_DAO_STONE = add("polished_dao_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> COURTYARD_STONE = add("courtyard_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> COURTYARD_SLAB = add("courtyard_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CLOUD_WALL = add("cloud_wall", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> JADE_SLATE = add("jade_slate", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> NIGHT_BRICKS = add("night_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CRACKED_NIGHT_BRICKS = add("cracked_night_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> NIGHT_TILES = add("night_tiles", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> NIGHT_STONE = add("night_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CARVED_NIGHT_STONE = add("carved_night_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> SEAL_OBSIDIAN = add("seal_obsidian", () -> new Block(props(4.0F, 8.0F, SoundType.STONE).lightLevel(var0 -> 10)));
   public static final RegistryObject<Block> SUN_BRICKS = add("sun_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> SUN_PILLAR = add("sun_pillar", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CARVED_SUN_STONE = add("carved_sun_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> MARSH_BRICKS = add("marsh_bricks", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> MARSH_EARTH = add("marsh_earth", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> ALCHEMY_FLOOR = add("alchemy_floor", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> GILDED_PLAQUE = add("gilded_plaque", () -> new Block(props(4.0F, 8.0F, SoundType.METAL)));
   public static final RegistryObject<Block> FOUNDATION_STONE = add("foundation_stone", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> FOUNDATION_EARTH = add("foundation_earth", () -> new Block(props(1.0F, 1.0F, SoundType.GRAVEL)));
   public static final RegistryObject<Block> SPIRIT_SOIL = add("spirit_soil", () -> new Block(props(1.0F, 1.0F, SoundType.GRAVEL)));
   public static final RegistryObject<Block> JADE_TILE = add("jade_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> JADE_TILE_STAIRS = add(
      "jade_tile_stairs", () -> new StairBlock(() -> ((Block)JADE_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> JADE_TILE_SLAB = add("jade_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CRIMSON_TILE = add("crimson_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CRIMSON_TILE_STAIRS = add(
      "crimson_tile_stairs", () -> new StairBlock(() -> ((Block)CRIMSON_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> CRIMSON_TILE_SLAB = add("crimson_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> BLOSSOM_TILE = add("blossom_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> BLOSSOM_TILE_STAIRS = add(
      "blossom_tile_stairs", () -> new StairBlock(() -> ((Block)BLOSSOM_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> BLOSSOM_TILE_SLAB = add("blossom_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> NIGHT_TILE = add("night_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> NIGHT_TILE_STAIRS = add(
      "night_tile_stairs", () -> new StairBlock(() -> ((Block)NIGHT_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> NIGHT_TILE_SLAB = add("night_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> SUN_TILE = add("sun_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> SUN_TILE_STAIRS = add(
      "sun_tile_stairs", () -> new StairBlock(() -> ((Block)SUN_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> SUN_TILE_SLAB = add("sun_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> MARSH_TILE = add("marsh_tile", () -> new Block(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> MARSH_TILE_STAIRS = add(
      "marsh_tile_stairs", () -> new StairBlock(() -> ((Block)MARSH_TILE.get()).defaultBlockState(), props(4.0F, 8.0F, SoundType.STONE))
   );
   public static final RegistryObject<Block> MARSH_TILE_SLAB = add("marsh_tile_slab", () -> new SlabBlock(props(4.0F, 8.0F, SoundType.STONE)));
   public static final RegistryObject<Block> CRIMSON_PLANKS = add("crimson_planks", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BLOSSOM_PLANKS = add("blossom_planks", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> PINE_PLANKS = add("pine_planks", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BAMBOO_FLOOR = add("bamboo_floor", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BAMBOO_WEAVE = add("bamboo_weave", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> CRIMSON_PILLAR = add("crimson_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BLOSSOM_PILLAR = add("blossom_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BLOSSOM_TRUNK = add("blossom_trunk", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> PINE_PILLAR = add("pine_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> BAMBOO_PILLAR = add("bamboo_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> MANGROVE_PILLAR = add("mangrove_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> OAK_PILLAR = add("oak_pillar", () -> new RotatedPillarBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> CRIMSON_FENCE = add("crimson_fence", () -> new FenceBlock(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> DAO_LANTERN = add(
      "dao_lantern", () -> new LanternBlock(props(4.0F, 8.0F, SoundType.METAL).noOcclusion().lightLevel(var0 -> 15))
   );
   public static final RegistryObject<Block> SOUL_DAO_LANTERN = add(
      "soul_dao_lantern", () -> new LanternBlock(props(4.0F, 8.0F, SoundType.METAL).noOcclusion().lightLevel(var0 -> 10))
   );
   public static final RegistryObject<Block> SPIRIT_LEAVES = add(
      "spirit_leaves",
      () -> new LeavesBlock(props(0.5F, 0.5F, SoundType.GRASS).noOcclusion().isSuffocating((var0, var1, var2) -> false).isViewBlocking((var0, var1, var2) -> false))
   );
   public static final RegistryObject<Block> ANCIENT_WEB = add("ancient_web", () -> new WebBlock(props(0.5F, 0.5F, SoundType.GRASS).noCollission()));
   public static final RegistryObject<Block> SPIRIT_CRYSTAL = add(
      "spirit_crystal", () -> new AmethystClusterBlock(7, 3, props(4.0F, 8.0F, SoundType.STONE).noOcclusion().lightLevel(var0 -> 5))
   );
   public static final RegistryObject<Block> SCROLL_SHELF = add("scroll_shelf", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> ALCHEMY_FURNACE = add("alchemy_furnace", () -> new Block(props(4.0F, 8.0F, SoundType.METAL)));
   public static final RegistryObject<Block> QUEST_BOARD = add("quest_board", () -> new Block(props(3.0F, 5.0F, SoundType.WOOD)));
   public static final RegistryObject<Block> DAO_CHEST = add("dao_chest", () -> new DaoChestBlock(props(3.0F, 5.0F, SoundType.WOOD)));

   private StructureBlocks() {
   }

   private static Properties props(float var0, float var1, SoundType var2) {
      return Properties.of().strength(var0, var1).sound(var2).noLootTable();
   }

   private static RegistryObject<Block> add(String var0, Supplier<Block> var1) {
      RegistryObject var2 = ModContent.block(var0, var1);
      ALL.add(var2);
      return var2;
   }

   static void load() {
   }
}
