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

   private static ResourceLocation texture(String var0) {
      return JalanDao.id("textures/entity/" + var0 + ".png");
   }

   private static class GlowingEyes<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
      private final RenderType type;

      GlowingEyes(RenderLayerParent<T, M> var1, String var2) {
         super(var1);
         this.type = RenderType.eyes(BossRenderers.texture(var2 + "_eyes"));
      }

      public RenderType renderType() {
         return this.type;
      }
   }

   public static class Robed<T extends BossEntity> extends HumanoidMobRenderer<T, BossHumanoidModel<T>> {
      private final ResourceLocation skin;
      private final float size;

      public Robed(Context var1, ModelLayerLocation var2, String var3, float var4) {
         super(var1, new BossHumanoidModel(var1.bakeLayer(var2)), 0.5F * var4);
         this.skin = BossRenderers.texture(var3);
         this.size = var4;
         this.addLayer(new BossRenderers.GlowingEyes(this, var3));
      }

      public ResourceLocation getTextureLocation(T var1) {
         return this.skin;
      }

      protected void scale(T var1, PoseStack var2, float var3) {
         var2.scale(this.size, this.size, this.size);
      }
   }

   public static class Tiger extends MobRenderer<JadeTigerEntity, JadeTigerModel> {
      public Tiger(Context var1) {
         super(var1, new JadeTigerModel(var1.bakeLayer(BossModels.TIGER)), 0.9F);
         this.addLayer(new BossRenderers.GlowingEyes(this, "jade_tiger"));
      }

      public ResourceLocation getTextureLocation(JadeTigerEntity var1) {
         return BossRenderers.texture("jade_tiger");
      }

      protected void scale(JadeTigerEntity var1, PoseStack var2, float var3) {
         var2.scale(1.25F, 1.25F, 1.25F);
      }
   }
}
