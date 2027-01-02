package com.mrlowpr.jalandao.beast;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.worldgen.Region;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

   public static boolean banned(Entity var0) {
      EntityType var1 = var0.getType();
      return var0 instanceof Enemy
         && var1 != EntityType.ENDER_DRAGON
         && var1 != EntityType.WITHER
         && "minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(var1).getNamespace())
         && !var0.getTags().contains("jalandao_servant");
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent var0) {
      if (!var0.getLevel().isClientSide && banned(var0.getEntity())) {
         var0.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent var0) {
      if (var0.getEntity() instanceof BeastEntity var1 && var1.level().dimension() == Level.NETHER) {
         if (var1.kind().tier == BeastKind.Tier.COMMON && var1.getRandom().nextBoolean()) {
            var0.getDrops().add(new ItemEntity(var1.level(), var1.getX(), var1.getY(), var1.getZ(), new ItemStack(Items.BLAZE_ROD)));
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onTick(LevelTickEvent var0) {
      if (var0.phase == Phase.END && var0.level instanceof ServerLevel var1) {
         if (var1.dimension() == Level.OVERWORLD
            && var1.getGameTime() % 1200L == 0L
            && var1.getDifficulty() != Difficulty.PEACEFUL
            && var1.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
            && !(var1.getChunkSource().getGenerator() instanceof FlatLevelSource)) {
            for (ServerPlayer var3 : var1.players()) {
               if (!var3.isCreative() && !var3.isSpectator()) {
                  int var4 = CultivationData.get(var3).realm.ordinal();
                  float var5 = var1.random.nextFloat();
                  BeastKind.Tier var6;
                  if (var5 < 0.003F && var4 >= 4) {
                     var6 = BeastKind.Tier.LEGEND;
                  } else if (var5 < 0.006F && var4 >= 4 && var1.isNight()) {
                     var6 = BeastKind.Tier.FIEND;
                  } else {
                     if (!(var5 < 0.046F) || var4 < 1) {
                        continue;
                     }

                     var6 = BeastKind.Tier.RULER;
                  }

                  appear(var1, var3, var6);
               }
            }
         }
      }
   }

   private static void appear(ServerLevel var0, ServerPlayer var1, BeastKind.Tier var2) {
      double var3 = var0.random.nextDouble() * Math.PI * 2.0;
      int var5 = 32 + var0.random.nextInt(24);
      int var6 = var1.getBlockX() + (int)(Math.cos(var3) * (double)var5);
      int var7 = var1.getBlockZ() + (int)(Math.sin(var3) * (double)var5);
      if (var0.hasChunk(var6 >> 4, var7 >> 4)) {
         BlockPos var8 = new BlockPos(var6, var0.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var6, var7), var7);
         if (!Protection.isProtected(var0, var8)) {
            if (var0.getEntitiesOfClass(BeastEntity.class, var1.getBoundingBox().inflate(192.0), var0x -> var0x.kind().tier != BeastKind.Tier.COMMON).isEmpty()) {
               ArrayList var9 = new ArrayList();

               for (BeastKind var13 : BeastKind.values()) {
                  if (var13.tier == var2 && lives(var13, var0, var8)) {
                     var9.add(var13);
                  }
               }

               if (!var9.isEmpty()) {
                  BeastKind var14 = (BeastKind)var9.get(var0.random.nextInt(var9.size()));
                  if (ModEntities.beast(var14).spawn(var0, var8, MobSpawnType.EVENT) != null) {
                     MutableComponent var15 = Component.translatable(
                           "message.jalandao.beast.appear", new Object[]{Component.translatable("entity.jalandao." + var14.id)}
                        )
                        .withStyle(ChatFormatting.DARK_RED);

                     for (ServerPlayer var17 : var0.players()) {
                        if (var17.blockPosition().closerThan(var8, 128.0)) {
                           var17.displayClientMessage(var15, false);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean lives(BeastKind var0, ServerLevel var1, BlockPos var2) {
      Holder var3 = var1.getBiome(var2);
      Region var4 = Region.at(var2.getX(), var2.getZ());
      boolean var5 = ((Biome)var3.value()).coldEnoughToSnow(var2);
      boolean var6 = ((Biome)var3.value()).getPrecipitationAt(var2) == Precipitation.NONE;
      boolean var7 = var3.is(BiomeTags.IS_RIVER) || var3.is(BiomeTags.IS_OCEAN) || var3.is(BiomeTags.IS_BEACH);

      return switch (var0) {
         case JIALONG -> var7 || var4 == Region.SOUTH;
         case ZILEI_DIAO -> var2.getY() > 90 || var3.is(BiomeTags.IS_MOUNTAIN);
         case JIUWEI_YAOHU -> var3.is(BiomeTags.IS_FOREST) || var4 == Region.EAST;
         case JINSHA_XIE -> var6 || var4 == Region.WEST;
         case XUANBING_XIONG -> var5 || var4 == Region.NORTH;
         case FENGHUANG, ZHUQUE -> var6 || var4 == Region.SOUTH;
         case QINGLONG -> var7 || var4 == Region.EAST;
         case BAIHU -> var5 || var4 == Region.WEST;
         case XUANWU -> var7 || var4 == Region.NORTH;
         case QILIN -> var4 == Region.CENTRAL;
         default -> true;
      };
   }

   @SubscribeEvent
   public static void onCommands(RegisterCommandsEvent var0) {
      LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)Commands.literal("monster").requires(var0x -> var0x.hasPermission(2));

      for (BeastKind var5 : BeastKind.values()) {
         var1.then(Commands.literal(var5.id).executes(var1x -> {
            ServerPlayer var2 = ((CommandSourceStack)var1x.getSource()).getPlayerOrException();
            Vec3 var3 = var2.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            BlockPos var4 = BlockPos.containing(var2.position().add(var3.scale(8.0)));
            return ModEntities.beast(var5).spawn(var2.serverLevel(), var4, MobSpawnType.COMMAND) != null ? 1 : 0;
         }));
      }

      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("kultivasi").then(var1));
   }
}
