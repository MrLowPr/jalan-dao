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

   public ArtifactSwordItem(Techniques.Artifact var1, int var2, float var3, Properties var4) {
      super(Tiers.DIAMOND, var2, var3, var4);
      this.artifact = var1;
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      if (var2 instanceof ServerPlayer var5 && Techniques.useArtifact(var5, this.artifact)) {
         var2.getCooldowns().addCooldown(this, this.artifact.cooldown);
      }

      return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide);
   }

   public void appendHoverText(ItemStack var1, @Nullable Level var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
   }
}
