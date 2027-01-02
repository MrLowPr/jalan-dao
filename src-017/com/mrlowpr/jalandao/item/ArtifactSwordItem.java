package com.mrlowpr.jalandao.item;

import com.mrlowpr.jalandao.cultivation.Techniques;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class ArtifactSwordItem extends SwordItem {
   private final Techniques.Artifact artifact;

   public ArtifactSwordItem(Techniques.Artifact artifact, int damage, float speed, Properties properties) {
      super(Tiers.DIAMOND, damage, speed, properties);
      this.artifact = artifact;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player instanceof ServerPlayer server && Techniques.useArtifact(server, this.artifact)) {
         player.getCooldowns().addCooldown(this, this.artifact.cooldown);
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
   }
}
