package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CultivatorRenderer extends HumanoidMobRenderer<CultivatorEntity, CultivatorModel> {
    public CultivatorRenderer(EntityRendererProvider.Context context) {
        super(context, new CultivatorModel(context.bakeLayer(BossModels.CULTIVATOR)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(CultivatorEntity entity) {
        return JalanDao.id("textures/entity/npc/" + entity.kind().id + ".png");
    }

    @Override
    protected boolean shouldShowName(CultivatorEntity entity) {
        // jangan gambar nama di dalam potret layar dialog
        if (Minecraft.getInstance().screen instanceof PortraitScreen) return false;
        return entityRenderDispatcher.distanceToSqr(entity) < 100;
    }
}
