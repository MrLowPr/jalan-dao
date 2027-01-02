package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class BossRenderers {
   private BossRenderers() {
   }

   private static ResourceLocation texture(String name) {
      return JalanDao.id("textures/entity/" + name + ".png");
   }

   private static class GlowingEyes<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
      private final RenderType type;

      GlowingEyes(RenderLayerParent<T, M> parent, String name) {
         super(parent);
         this.type = RenderType.eyes(BossRenderers.texture(name + "_eyes"));
      }

      public RenderType renderType() {
         return this.type;
      }
   }

   public static class Robed<T extends BossEntity> extends HumanoidMobRenderer<T, BossHumanoidModel<T>> {
      private final ResourceLocation skin;
      private final float size;

      public Robed(Context context, ModelLayerLocation layer, String name, float size) {
         super(context, new BossHumanoidModel(context.bakeLayer(layer)), 0.5F * size);
         this.skin = BossRenderers.texture(name);
         this.size = size;
         this.addLayer(new BossRenderers.GlowingEyes(this, name));
      }

      public ResourceLocation getTextureLocation(T entity) {
         return this.skin;
      }

      protected void scale(T entity, PoseStack pose, float partialTick) {
         pose.scale(this.size, this.size, this.size);
      }
   }

   public static class Tiger extends MobRenderer<JadeTigerEntity, JadeTigerModel> {
      public Tiger(Context context) {
         super(context, new JadeTigerModel(context.bakeLayer(BossModels.TIGER)), 0.9F);
         this.addLayer(new BossRenderers.GlowingEyes(this, "jade_tiger"));
      }

      public ResourceLocation getTextureLocation(JadeTigerEntity entity) {
         return BossRenderers.texture("jade_tiger");
      }

      protected void scale(JadeTigerEntity entity, PoseStack pose, float partialTick) {
         pose.scale(1.25F, 1.25F, 1.25F);
      }
   }
}
