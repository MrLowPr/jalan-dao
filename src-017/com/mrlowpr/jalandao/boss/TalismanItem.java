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

   public TalismanItem(BossKind kind, Properties properties) {
      super(properties);
      this.kind = kind;
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
         ServerPlayer player = context.getPlayer() instanceof ServerPlayer s ? s : null;
         if (!BossSummoning.summon((ServerLevel)level, pos, this.kind, null, player)) {
            return InteractionResult.FAIL;
         } else {
            if (player == null || !player.getAbilities().instabuild) {
               context.getItemInHand().shrink(1);
            }

            return InteractionResult.CONSUME;
         }
      }
   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(
         Component.translatable("item.jalandao.talisman.desc", new Object[]{Component.translatable(this.kind.nameKey()), Component.translatable(this.kind.realm.key())})
            .withStyle(ChatFormatting.GRAY)
      );
   }
}
