package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BeastRenderer extends MobRenderer<BeastEntity, BeastModel> {
   private final BeastKind kind;
   private final ResourceLocation texture;

   public BeastRenderer(Context var1, BeastKind var2) {
      super(var1, new BeastModel(var1.bakeLayer(BeastModel.layer(var2)), var2), var2.width * 0.5F);
      this.kind = var2;
      this.texture = JalanDao.id("textures/entity/beast/" + var2.id + ".png");
   }

   protected void scale(BeastEntity var1, PoseStack var2, float var3) {
      var2.scale(this.kind.scale, this.kind.scale, this.kind.scale);
   }

   public ResourceLocation getTextureLocation(BeastEntity var1) {
      return this.texture;
   }
}
