package com.mrlowpr.jalandao.alchemy;

import com.mrlowpr.jalandao.cultivation.Cultivation;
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

   public static void open(ServerPlayer player, BlockPos pos) {
      Alchemy.Table current = TABLES.get(player.getUUID());
      if (current == null || current.session == null) {
         current = new Alchemy.Table(pos.immutable());
         TABLES.put(player.getUUID(), current);
      }

      send(player, current, true);
   }

   public static void act(ServerPlayer player, int action, int value) {
      Alchemy.Table table = TABLES.get(player.getUUID());
      if (table != null) {
         if (action == 3) {
            if (table.session != null && table.session.outcome() == null) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
            }

            TABLES.remove(player.getUUID());
         } else if (usable(player, table)) {
            if (action != 0 || table.session != null && table.session.outcome() == null) {
               if (action == 1 && table.session != null && value >= 0 && value < PillRecipe.Ingredient.values().length) {
                  table.session.add(PillRecipe.Ingredient.values()[value]);
                  if (table.session.outcome() != null) {
                     finish(player, table);
                  }

                  send(player, table, false);
               } else if (action == 2 && table.session != null) {
                  table.session.fan(value != 0);
               }
            } else {
               start(player, table, value);
            }
         }
      }
   }

   private static void start(ServerPlayer player, Alchemy.Table table, int index) {
      if (index >= 0 && index < PillRecipe.values().length) {
         PillRecipe recipe = PillRecipe.values()[index];

         for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
            if (!player.getAbilities().instabuild && NpcInteraction.count(player, item(ingredient)) < recipe.count(ingredient)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.missing");
               return;
            }
         }

         for (PillRecipe.Ingredient ingredientx : PillRecipe.Ingredient.values()) {
            NpcInteraction.take(player, item(ingredientx), recipe.count(ingredientx));
         }

         table.session = new AlchemySession(recipe);
         send(player, table, false);
      }
   }

   public static Item item(PillRecipe.Ingredient ingredient) {
      return switch (ingredient) {
         case GRASS -> ((Block)ModContent.SPIRIT_GRASS.get()).asItem();
         case CORE -> (Item)ModContent.BEAST_CORE.get();
         case STONE -> (Item)ModContent.SPIRIT_STONE.get();
      };
   }

   private static Item pill(PillRecipe recipe) {
      return switch (recipe) {
         case QI -> (Item)ModContent.QI_PILL.get();
         case FOUNDATION -> (Item)ModContent.FOUNDATION_PILL.get();
         case CORE -> (Item)ModContent.GOLDEN_CORE_PILL.get();
      };
   }

   private static boolean usable(ServerPlayer player, Alchemy.Table table) {
      return player.isAlive()
         && table.pos.closerToCenterThan(player.position(), 8.0)
         && player.level().getBlockState(table.pos).is((Block)StructureBlocks.ALCHEMY_FURNACE.get());
   }

   @SubscribeEvent
   public static void tick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer player) {
         Alchemy.Table table = TABLES.get(player.getUUID());
         if (table != null && table.session != null && table.session.outcome() == null) {
            if (!usable(player, table)) {
               Cultivation.say(player, ChatFormatting.RED, "message.jalandao.alchemy.abandoned");
               TABLES.remove(player.getUUID());
            } else if (table.session.firing()) {
               if (table.session.tick() != null) {
                  finish(player, table);
                  send(player, table, false);
               } else if (player.tickCount % 2 == 0) {
                  send(player, table, false);
               }
            }
         }
      }
   }

   private static void finish(ServerPlayer player, Alchemy.Table table) {
      AlchemySession session = table.session;
      switch (session.outcome()) {
         case PERFECT:
         case LOW:
            boolean low = session.outcome() == AlchemySession.Outcome.LOW;
            ItemStack stack = new ItemStack(pill(session.recipe), low ? 1 : session.recipe.yield);
            if (low) {
               PillItem.markLow(stack);
            }

            if (!player.getInventory().add(stack)) {
               player.drop(stack, false);
            }

            Cultivation.sound(player, SoundEvents.BREWING_STAND_BREW, 1.2F);
            break;
         case EXPLODED:
            player.serverLevel()
               .sendParticles(
                  ParticleTypes.EXPLOSION,
                  (double)table.pos.getX() + 0.5,
                  (double)(table.pos.getY() + 1),
                  (double)table.pos.getZ() + 0.5,
                  4,
                  0.3,
                  0.3,
                  0.3,
                  0.0
               );
            Cultivation.sound(player, SoundEvents.GENERIC_EXPLODE, 1.0F);
            player.hurt(player.damageSources().explosion(null, null), player.getMaxHealth() * 0.4F);
            break;
         default:
            Cultivation.sound(player, SoundEvents.FIRE_EXTINGUISH, 1.0F);
      }
   }

   private static void send(ServerPlayer player, Alchemy.Table table, boolean open) {
      CompoundTag tag = new CompoundTag();
      tag.putBoolean("open", open);
      AlchemySession session = table.session;
      if (session != null) {
         tag.putInt("recipe", session.recipe.ordinal());
         tag.putInt("step", session.step());
         tag.putInt("mistakes", session.mistakes());
         tag.putBoolean("firing", session.firing());
         tag.putFloat("heat", (float)session.heat());
         tag.putFloat("zone", (float)session.zone());
         tag.putInt("remaining", session.remaining());
         if (session.outcome() != null) {
            tag.putString("outcome", session.outcome().name());
         }
      }

      Net.alchemy(player, tag);
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      TABLES.remove(event.getEntity().getUUID());
   }

   private static final class Table {
      final BlockPos pos;
      AlchemySession session;

      Table(BlockPos pos) {
         this.pos = pos;
      }
   }
}
