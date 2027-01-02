package com.mrlowpr.jalandao.boss;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class TalismanItem extends Item {
   private final BossKind kind;

   public TalismanItem(BossKind var1, Properties var2) {
      super(var2);
      this.kind = var1;
   }

   public InteractionResult useOn(UseOnContext var1) {
      Level var2 = var1.getLevel();
      if (var2.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockPos var3 = var1.getClickedPos().relative(var1.getClickedFace());
         ServerPlayer var4 = var1.getPlayer() instanceof ServerPlayer var5 ? var5 : null;
         if (!BossSummoning.summon((ServerLevel)var2, var3, this.kind, null, var4)) {
            return InteractionResult.FAIL;
         } else {
            if (var4 == null || !var4.getAbilities().instabuild) {
               var1.getItemInHand().shrink(1);
            }

            return InteractionResult.CONSUME;
         }
      }
   }

   public void appendHoverText(ItemStack var1, @Nullable Level var2, List<Component> var3, TooltipFlag var4) {
      var3.add(
         Component.translatable("item.jalandao.talisman.desc", new Object[]{Component.translatable(this.kind.nameKey()), Component.translatable(this.kind.realm.key())})
            .withStyle(ChatFormatting.GRAY)
      );
   }
}
