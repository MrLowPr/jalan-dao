package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BeastRenderer extends MobRenderer<BeastEntity, BeastModel> {
    private final BeastKind kind;
    private final ResourceLocation texture;

    public BeastRenderer(EntityRendererProvider.Context context, BeastKind kind) {
        super(context, new BeastModel(context.bakeLayer(BeastModel.layer(kind)), kind), kind.width * 0.5f);
        this.kind = kind;
        this.texture = JalanDao.id("textures/entity/beast/" + kind.id + ".png");
    }

    @Override
    protected void scale(BeastEntity beast, PoseStack pose, float partialTick) {
        pose.scale(kind.scale, kind.scale, kind.scale);
    }

    @Override
    public ResourceLocation getTextureLocation(BeastEntity beast) {
        return texture;
    }
}
