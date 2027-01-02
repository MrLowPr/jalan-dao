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
import net.minecraft.client.renderer.entity.RenderLayerParent;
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
   public CultivatorRenderer(Context context) {
      super(context, new CultivatorModel(context.bakeLayer(BossModels.CULTIVATOR)), 0.5F);
      final ItemRenderer items = context.getItemRenderer();
      this.addLayer(
         new RenderLayer<CultivatorEntity, CultivatorModel>(this) {
            public void render(
               PoseStack pose,
               MultiBufferSource buffer,
               int light,
               CultivatorEntity entity,
               float limbSwing,
               float limbSwingAmount,
               float partialTick,
               float age,
               float headYaw,
               float headPitch
            ) {
               if (entity.isAirborne()) {
                  pose.pushPose();
                  pose.translate(0.0, 1.55, 0.0);
                  pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                  pose.mulPose(Axis.ZP.rotationDegrees(135.0F));
                  pose.scale(2.2F, 2.2F, 2.2F);
                  items.renderStatic(
                     new ItemStack((ItemLike)ModContent.FLYING_SWORD.get()),
                     ItemDisplayContext.FIXED,
                     light,
                     OverlayTexture.NO_OVERLAY,
                     pose,
                     buffer,
                     entity.level(),
                     entity.getId()
                  );
                  pose.popPose();
               }
            }
         }
      );
   }

   public void render(CultivatorEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
      pose.pushPose();
      if (entity.isMeditating()) {
         pose.translate(0.0, -0.52, 0.0);
      }

      super.render(entity, yaw, partialTick, pose, buffer, light);
      if (entity.kind() == NpcKind.GEROBAK) {
         pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
         part(pose, buffer, light, Blocks.BARREL.defaultBlockState(), -0.45, 0.35, -1.75, 0.9F, 0.65F, 1.0F);

         for (double side : new double[]{-0.6, 0.48}) {
            part(pose, buffer, light, Blocks.SPRUCE_PLANKS.defaultBlockState(), side, 0.0, -1.55, 0.12F, 0.65F, 0.65F);
         }

         for (double side : new double[]{-0.4, 0.32}) {
            part(pose, buffer, light, Blocks.SPRUCE_PLANKS.defaultBlockState(), side, 0.65, -0.8, 0.08F, 0.08F, 0.85F);
         }
      }

      pose.popPose();
   }

   private static void part(PoseStack pose, MultiBufferSource buffer, int light, BlockState state, double x, double y, double z, float w, float h, float d) {
      pose.pushPose();
      pose.translate(x, y, z);
      pose.scale(w, h, d);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffer, light, OverlayTexture.NO_OVERLAY);
      pose.popPose();
   }

   public ResourceLocation getTextureLocation(CultivatorEntity entity) {
      return JalanDao.id("textures/entity/npc/" + entity.kind().id + ".png");
   }

   protected boolean shouldShowName(CultivatorEntity entity) {
      return Minecraft.getInstance().screen instanceof PortraitScreen ? false : this.entityRenderDispatcher.distanceToSqr(entity) < 100.0;
   }
}
