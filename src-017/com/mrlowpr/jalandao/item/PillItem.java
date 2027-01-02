package com.mrlowpr.jalandao.item;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Realm;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class PillItem extends Item {
   private final PillItem.Kind kind;
   private static final String LOW = "mutu_rendah";

   public PillItem(PillItem.Kind kind, Properties properties) {
      super(properties);
      this.kind = kind;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player instanceof ServerPlayer server) {
         if (!this.consume(server, isLow(stack) ? 0.5 : 1.0)) {
            return InteractionResultHolder.fail(stack);
         }

         Cultivation.sound(server, SoundEvents.GENERIC_DRINK, 1.2F);
         player.getCooldowns().addCooldown(this, 200);
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   public static void markLow(ItemStack stack) {
      stack.getOrCreateTag().putBoolean("mutu_rendah", true);
   }

   private static boolean isLow(ItemStack stack) {
      return stack.getTag() != null && stack.getTag().getBoolean("mutu_rendah");
   }

   public Component getName(ItemStack stack) {
      Component name = super.getName(stack);
      return (Component)(isLow(stack) ? Component.translatable("item.jalandao.pill.low", new Object[]{name}) : name);
   }

   private boolean consume(ServerPlayer player, double quality) {
      CultivationData data = CultivationData.get(player);
      switch (this.kind) {
         case QI:
            data.addProgress(quality * 150.0 * data.root.speed() * data.realm.gain * (data.path == null ? 1.0 : data.path.pillFactor));
            data.addQi((double)data.maxQi() * 0.5 * quality);
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_qi");
            break;
         case FOUNDATION:
            if (data.realm != Realm.QI) {
               return refuse(player);
            }

            data.pillBonus = 0.3 * quality;
            data.addProgress(300.0 * quality);
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_foundation");
            break;
         case CORE:
            if (!data.realm.atLeast(Realm.FOUNDATION) || data.realm.tier != Realm.Tier.EARTH) {
               return refuse(player);
            }

            data.addProgress((double)data.needed() * 0.25 * quality);
            data.pillBonus = 0.2 * quality;
            Cultivation.say(player, ChatFormatting.AQUA, "message.jalandao.pill_core");
            break;
         case MARROW:
            Cultivation.awaken(player, data);
      }

      Cultivation.commit(player, data);
      return true;
   }

   private static boolean refuse(ServerPlayer player) {
      Cultivation.say(player, ChatFormatting.RED, "message.jalandao.pill_wrong_realm");
      return false;
   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
   }

   public static enum Kind {
      QI,
      FOUNDATION,
      CORE,
      MARROW;
   }
}
