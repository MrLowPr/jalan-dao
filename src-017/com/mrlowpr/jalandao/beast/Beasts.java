package com.mrlowpr.jalandao.beast;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.Region;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Beasts {
   private Beasts() {
   }

   public static boolean banned(Entity entity) {
      EntityType<?> type = entity.getType();
      return entity instanceof Enemy
         && type != EntityType.ENDER_DRAGON
         && type != EntityType.WITHER
         && "minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())
         && !entity.getTags().contains("jalandao_servant");
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide && banned(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (event.getEntity() instanceof BeastEntity beast && beast.level().dimension() == Level.NETHER) {
         if (beast.kind().tier == BeastKind.Tier.COMMON && beast.getRandom().nextBoolean()) {
            event.getDrops().add(new ItemEntity(beast.level(), beast.getX(), beast.getY(), beast.getZ(), new ItemStack(Items.BLAZE_ROD)));
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onTick(LevelTickEvent event) {
      if (event.phase == Phase.END && event.level instanceof ServerLevel level) {
         if (level.dimension() == Level.OVERWORLD
            && level.getGameTime() % 1200L == 0L
            && level.getDifficulty() != Difficulty.PEACEFUL
            && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
            && !(level.getChunkSource().getGenerator() instanceof FlatLevelSource)) {
            for (ServerPlayer player : level.players()) {
               if (!player.isCreative() && !player.isSpectator()) {
                  int realm = CultivationData.get(player).realm.ordinal();
                  float roll = level.random.nextFloat();
                  BeastKind.Tier tier;
                  if (roll < 0.003F && realm >= 4) {
                     tier = BeastKind.Tier.LEGEND;
                  } else if (roll < 0.006F && realm >= 4 && level.isNight()) {
                     tier = BeastKind.Tier.FIEND;
                  } else {
                     if (!(roll < 0.046F) || realm < 1) {
                        continue;
                     }

                     tier = BeastKind.Tier.RULER;
                  }

                  appear(level, player, tier);
               }
            }
         }
      }
   }

   private static void appear(ServerLevel level, ServerPlayer player, BeastKind.Tier tier) {
      double angle = level.random.nextDouble() * Math.PI * 2.0;
      int distance = 32 + level.random.nextInt(24);
      int x = player.getBlockX() + (int)(Math.cos(angle) * (double)distance);
      int z = player.getBlockZ() + (int)(Math.sin(angle) * (double)distance);
      if (level.hasChunk(x >> 4, z >> 4)) {
         BlockPos at = new BlockPos(x, level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
         if (!Protection.isProtected(level, at)) {
            if (level.getEntitiesOfClass(BeastEntity.class, player.getBoundingBox().inflate(192.0), b -> b.kind().tier != BeastKind.Tier.COMMON).isEmpty()) {
               List<BeastKind> choices = new ArrayList<>();

               for (BeastKind kind : BeastKind.values()) {
                  if (kind.tier == tier && lives(kind, level, at)) {
                     choices.add(kind);
                  }
               }

               if (!choices.isEmpty()) {
                  BeastKind kindx = choices.get(level.random.nextInt(choices.size()));
                  if (ModEntities.beast(kindx).spawn(level, at, MobSpawnType.EVENT) != null) {
                     Component message = Component.translatable("message.jalandao.beast.appear", new Object[]{Component.translatable("entity.jalandao." + kindx.id)})
                        .withStyle(ChatFormatting.DARK_RED);

                     for (ServerPlayer near : level.players()) {
                        if (near.blockPosition().closerThan(at, 128.0)) {
                           near.displayClientMessage(message, false);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean lives(BeastKind kind, ServerLevel level, BlockPos at) {
      Holder<Biome> biome = level.getBiome(at);
      Region region = Region.at(at.getX(), at.getZ());
      boolean cold = ((Biome)biome.value()).coldEnoughToSnow(at);
      boolean dry = ((Biome)biome.value()).getPrecipitationAt(at) == Precipitation.NONE;
      boolean water = biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH);

      return switch (kind) {
         case JIALONG -> water || region == Region.SOUTH;
         case ZILEI_DIAO -> at.getY() > 90 || biome.is(BiomeTags.IS_MOUNTAIN);
         case JIUWEI_YAOHU -> biome.is(BiomeTags.IS_FOREST) || region == Region.EAST;
         case JINSHA_XIE -> dry || region == Region.WEST;
         case XUANBING_XIONG -> cold || region == Region.NORTH;
         case FENGHUANG -> dry || region == Region.SOUTH;
         case XUANWU -> water || region == Region.NORTH;
         case QILIN -> region == Region.CENTRAL;
         default -> true;
      };
   }

   @SubscribeEvent
   public static void onCommands(RegisterCommandsEvent event) {
      LiteralArgumentBuilder<CommandSourceStack> monster = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("monster").requires(s -> s.hasPermission(2));

      for (BeastKind kind : BeastKind.values()) {
         monster.then(Commands.literal(kind.id).executes(c -> {
            ServerPlayer player = ((CommandSourceStack)c.getSource()).getPlayerOrException();
            Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            BlockPos at = BlockPos.containing(player.position().add(look.scale(8.0)));
            return ModEntities.beast(kind).spawn(player.serverLevel(), at, MobSpawnType.COMMAND) != null ? 1 : 0;
         }));
      }

      event.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("kultivasi").then(monster));
   }
}
