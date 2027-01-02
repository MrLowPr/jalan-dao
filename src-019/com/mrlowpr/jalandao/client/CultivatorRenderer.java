package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CultivatorRenderer extends HumanoidMobRenderer<CultivatorEntity, CultivatorModel> {
   public CultivatorRenderer(Context var1) {
      super(var1, new CultivatorModel(var1.bakeLayer(BossModels.CULTIVATOR)), 0.5F);
      final ItemRenderer var2 = var1.getItemRenderer();
      this.addLayer(
         new RenderLayer<CultivatorEntity, CultivatorModel>(this) {
            public void render(
               PoseStack var1,
               MultiBufferSource var2x,
               int var3,
               CultivatorEntity var4,
               float var5,
               float var6,
               float var7,
               float var8,
               float var9,
               float var10
            ) {
               if (var4.isAirborne()) {
                  var1.pushPose();
                  var1.translate(0.0, 1.55, 0.0);
                  var1.mulPose(Axis.XP.rotationDegrees(90.0F));
                  var1.mulPose(Axis.ZP.rotationDegrees(135.0F));
                  var1.scale(2.2F, 2.2F, 2.2F);
                  var2.renderStatic(
                     new ItemStack((ItemLike)ModContent.FLYING_SWORD.get()),
                     ItemDisplayContext.FIXED,
                     var3,
                     OverlayTexture.NO_OVERLAY,
                     var1,
                     var2x,
                     var4.level(),
                     var4.getId()
                  );
                  var1.popPose();
               }
            }
         }
      );
   }

   public void render(CultivatorEntity var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      var4.pushPose();
      if (var1.isMeditating()) {
         var4.translate(0.0, -0.52, 0.0);
      }

      super.render(var1, var2, var3, var4, var5, var6);
      if (var1.kind() == NpcKind.GEROBAK) {
         var4.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(var3, var1.yBodyRotO, var1.yBodyRot)));
         part(var4, var5, var6, Blocks.BARREL.defaultBlockState(), -0.45, 0.35, -1.75, 0.9F, 0.65F, 1.0F);

         for (double var10 : new double[]{-0.6, 0.48}) {
            part(var4, var5, var6, Blocks.SPRUCE_PLANKS.defaultBlockState(), var10, 0.0, -1.55, 0.12F, 0.65F, 0.65F);
         }

         for (double var15 : new double[]{-0.4, 0.32}) {
            part(var4, var5, var6, Blocks.SPRUCE_PLANKS.defaultBlockState(), var15, 0.65, -0.8, 0.08F, 0.08F, 0.85F);
         }
      }

      var4.popPose();
   }

   private static void part(
      PoseStack var0, MultiBufferSource var1, int var2, BlockState var3, double var4, double var6, double var8, float var10, float var11, float var12
   ) {
      var0.pushPose();
      var0.translate(var4, var6, var8);
      var0.scale(var10, var11, var12);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(var3, var0, var1, var2, OverlayTexture.NO_OVERLAY);
      var0.popPose();
   }

   public ResourceLocation getTextureLocation(CultivatorEntity var1) {
      return JalanDao.id("textures/entity/npc/" + var1.kind().id + ".png");
   }

   protected boolean shouldShowName(CultivatorEntity var1) {
      return Minecraft.getInstance().screen instanceof PortraitScreen ? false : this.entityRenderDispatcher.distanceToSqr(var1) < 100.0;
   }
}
