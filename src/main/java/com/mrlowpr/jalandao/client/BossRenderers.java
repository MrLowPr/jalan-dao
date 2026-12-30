package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.boss.BossEntity;
import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class BossRenderers {
    private BossRenderers() {}

    private static ResourceLocation texture(String name) {
        return JalanDao.id("textures/entity/" + name + ".png");
    }

    /** Mata yang menyala di tempat gelap. */
    private static class GlowingEyes<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
        private final RenderType type;

        GlowingEyes(RenderLayerParent<T, M> parent, String name) {
            super(parent);
            this.type = RenderType.eyes(texture(name + "_eyes"));
        }

        @Override
        public RenderType renderType() {
            return type;
        }
    }

    public static class Tiger extends MobRenderer<JadeTigerEntity, JadeTigerModel> {
        public Tiger(EntityRendererProvider.Context context) {
            super(context, new JadeTigerModel(context.bakeLayer(BossModels.TIGER)), 0.9f);
            addLayer(new GlowingEyes<>(this, "jade_tiger"));
        }

        @Override
        public ResourceLocation getTextureLocation(JadeTigerEntity entity) {
            return texture("jade_tiger");
        }

        @Override
        protected void scale(JadeTigerEntity entity, PoseStack pose, float partialTick) {
            pose.scale(1.25f, 1.25f, 1.25f);
        }
    }

    /** Dipakai dua bos berbentuk manusia. */
    public static class Robed<T extends BossEntity> extends HumanoidMobRenderer<T, BossHumanoidModel<T>> {
        private final ResourceLocation skin;
        private final float size;

        public Robed(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float size) {
            super(context, new BossHumanoidModel<>(context.bakeLayer(layer)), 0.5f * size);
            this.skin = texture(name);
            this.size = size;
            addLayer(new GlowingEyes<>(this, name));
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return skin;
        }

        @Override
        protected void scale(T entity, PoseStack pose, float partialTick) {
            pose.scale(size, size, size);
        }
    }
}
