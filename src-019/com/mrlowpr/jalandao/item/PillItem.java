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

   public PillItem(PillItem.Kind var1, Properties var2) {
      super(var2);
      this.kind = var1;
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      if (var2 instanceof ServerPlayer var5) {
         if (!this.consume(var5, isLow(var4) ? 0.5 : 1.0)) {
            return InteractionResultHolder.fail(var4);
         }

         Cultivation.sound(var5, SoundEvents.GENERIC_DRINK, 1.2F);
         var2.getCooldowns().addCooldown(this, 200);
         if (!var2.getAbilities().instabuild) {
            var4.shrink(1);
         }
      }

      return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide);
   }

   public static void markLow(ItemStack var0) {
      var0.getOrCreateTag().putBoolean("mutu_rendah", true);
   }

   private static boolean isLow(ItemStack var0) {
      return var0.getTag() != null && var0.getTag().getBoolean("mutu_rendah");
   }

   public Component getName(ItemStack var1) {
      Component var2 = super.getName(var1);
      return (Component)(isLow(var1) ? Component.translatable("item.jalandao.pill.low", new Object[]{var2}) : var2);
   }

   private boolean consume(ServerPlayer var1, double var2) {
      CultivationData var4 = CultivationData.get(var1);
      switch (this.kind) {
         case QI:
            var4.addProgress(var2 * 150.0 * var4.root.speed() * var4.realm.gain * (var4.path == null ? 1.0 : var4.path.pillFactor));
            var4.addQi((double)var4.maxQi() * 0.5 * var2);
            Cultivation.say(var1, ChatFormatting.AQUA, "message.jalandao.pill_qi");
            break;
         case FOUNDATION:
            if (var4.realm != Realm.QI) {
               return refuse(var1);
            }

            var4.pillBonus = 0.3 * var2;
            var4.addProgress(300.0 * var2);
            Cultivation.say(var1, ChatFormatting.AQUA, "message.jalandao.pill_foundation");
            break;
         case CORE:
            if (!var4.realm.atLeast(Realm.FOUNDATION) || var4.realm.tier != Realm.Tier.EARTH) {
               return refuse(var1);
            }

            var4.addProgress((double)var4.needed() * 0.25 * var2);
            var4.pillBonus = 0.2 * var2;
            Cultivation.say(var1, ChatFormatting.AQUA, "message.jalandao.pill_core");
            break;
         case MARROW:
            Cultivation.awaken(var1, var4);
      }

      Cultivation.commit(var1, var4);
      return true;
   }

   private static boolean refuse(ServerPlayer var0) {
      Cultivation.say(var0, ChatFormatting.RED, "message.jalandao.pill_wrong_realm");
      return false;
   }

   public void appendHoverText(ItemStack var1, @Nullable Level var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
   }

   public static enum Kind {
      QI,
      FOUNDATION,
      CORE,
      MARROW;
   }
}
