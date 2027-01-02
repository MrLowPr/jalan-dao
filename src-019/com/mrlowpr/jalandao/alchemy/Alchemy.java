package com.mrlowpr.jalandao.alchemy;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import com.mrlowpr.jalandao.item.PillItem;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcInteraction;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.StructureBlocks;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao"
)
public final class Alchemy {
   public static final int START = 0;
   public static final int ADD = 1;
   public static final int FAN = 2;
   public static final int CLOSE = 3;
   private static final Map<UUID, Alchemy.Table> TABLES = new HashMap<>();

   private Alchemy() {
   }

   public static void clear() {
      TABLES.clear();
   }

   public static void open(ServerPlayer var0, BlockPos var1) {
      Alchemy.Table var2 = TABLES.get(var0.getUUID());
      if (var2 == null || var2.session == null) {
         var2 = new Alchemy.Table(var1.immutable());
         TABLES.put(var0.getUUID(), var2);
      }

      send(var0, var2, true);
   }

   public static void act(ServerPlayer var0, int var1, int var2) {
      Alchemy.Table var3 = TABLES.get(var0.getUUID());
      if (var3 != null) {
         if (var1 == 3) {
            if (var3.session != null && var3.session.outcome() == null) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
            }

            TABLES.remove(var0.getUUID());
         } else if (usable(var0, var3)) {
            if (var1 != 0 || var3.session != null && var3.session.outcome() == null) {
               if (var1 == 1 && var3.session != null && var2 >= 0 && var2 < PillRecipe.Ingredient.values().length) {
                  var3.session.add(PillRecipe.Ingredient.values()[var2]);
                  if (var3.session.outcome() != null) {
                     finish(var0, var3);
                  }

                  send(var0, var3, false);
               } else if (var1 == 2 && var3.session != null) {
                  var3.session.fan(var2 != 0);
               }
            } else {
               start(var0, var3, var2);
            }
         }
      }
   }

   private static void start(ServerPlayer var0, Alchemy.Table var1, int var2) {
      if (var2 >= 0 && var2 < PillRecipe.values().length) {
         PillRecipe var3 = PillRecipe.values()[var2];

         for (PillRecipe.Ingredient var7 : PillRecipe.Ingredient.values()) {
            if (!var0.getAbilities().instabuild && NpcInteraction.count(var0, item(var7)) < var3.count(var7)) {
               Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.alchemy.missing");
               return;
            }
         }

         for (PillRecipe.Ingredient var11 : PillRecipe.Ingredient.values()) {
            NpcInteraction.take(var0, item(var11), var3.count(var11));
         }

         var1.session = new AlchemySession(var3);
         send(var0, var1, false);
      }
   }

   public static Item item(PillRecipe.Ingredient var0) {
      return switch (var0) {
         case GRASS -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
         case CORE -> (Item)ModContent.BEAST_CORE.get();
         case STONE -> (Item)ModContent.SPIRIT_STONE.get();
      };
   }

   private static Item pill(PillRecipe var0) {
      return switch (var0) {
         case QI -> (Item)ModContent.QI_PILL.get();
         case FOUNDATION -> (Item)ModContent.FOUNDATION_PILL.get();
         case CORE -> (Item)ModContent.GOLDEN_CORE_PILL.get();
      };
   }

   private static boolean usable(ServerPlayer var0, Alchemy.Table var1) {
      return var0.isAlive()
         && var1.pos.closerToCenterThan(var0.position(), 8.0)
         && var0.level().getBlockState(var1.pos).is((Block)StructureBlocks.ALCHEMY_FURNACE.get());
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent var0) {
      if (var0.phase == Phase.END && var0.player instanceof ServerPlayer var1) {
         Alchemy.Table var3 = TABLES.get(var1.getUUID());
         if (var3 != null && var3.session != null && var3.session.outcome() == null) {
            if (!usable(var1, var3)) {
               Cultivation.say(var1, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
               TABLES.remove(var1.getUUID());
            } else if (var3.session.firing()) {
               if (var3.session.tick() != null) {
                  finish(var1, var3);
                  send(var1, var3, false);
               } else if (var1.tickCount % 2 == 0) {
                  send(var1, var3, false);
               }
            }
         }
      }
   }

   private static void finish(ServerPlayer var0, Alchemy.Table var1) {
      AlchemySession var2 = var1.session;
      switch (var2.outcome()) {
         case PERFECT:
         case LOW:
            boolean var3 = var2.outcome() == AlchemySession.Outcome.LOW;
            ItemStack var4 = new ItemStack(pill(var2.recipe), var3 ? 1 : var2.recipe.yield);
            if (var3) {
               PillItem.markLow(var4);
            } else {
               PlayerProfile.recordPerfectBrew(var0);
            }

            if (!var0.getInventory().add(var4)) {
               var0.drop(var4, false);
            }

            Cultivation.sound(var0, SoundEvents.BREWING_STAND_BREW, 1.2F);
            break;
         case EXPLODED:
            var0.serverLevel()
               .sendParticles(
                  ParticleTypes.EXPLOSION,
                  (double)var1.pos.getX() + 0.5,
                  (double)(var1.pos.getY() + 1),
                  (double)var1.pos.getZ() + 0.5,
                  4,
                  0.3,
                  0.3,
                  0.3,
                  0.0
               );
            Cultivation.sound(var0, SoundEvents.GENERIC_EXPLODE, 1.0F);
            var0.hurt(var0.damageSources().explosion(null, null), var0.getMaxHealth() * 0.4F);
            break;
         default:
            Cultivation.sound(var0, SoundEvents.FIRE_EXTINGUISH, 1.0F);
      }
   }

   private static void send(ServerPlayer var0, Alchemy.Table var1, boolean var2) {
      CompoundTag var3 = new CompoundTag();
      var3.putBoolean("open", var2);
      AlchemySession var4 = var1.session;
      if (var4 != null) {
         var3.putInt("recipe", var4.recipe.ordinal());
         var3.putInt("step", var4.step());
         var3.putInt("mistakes", var4.mistakes());
         var3.putBoolean("firing", var4.firing());
         var3.putFloat("heat", (float)var4.heat());
         var3.putFloat("zone", (float)var4.zone());
         var3.putInt("remaining", var4.remaining());
         if (var4.outcome() != null) {
            var3.putString("outcome", var4.outcome().name());
         }
      }

      Net.alchemy(var0, var3);
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent var0) {
      TABLES.remove(var0.getEntity().getUUID());
   }

   private static final class Table {
      final BlockPos pos;
      AlchemySession session;

      Table(BlockPos var1) {
         this.pos = var1;
      }
   }
}
