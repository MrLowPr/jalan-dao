package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mrlowpr.jalandao.npc.CultivatorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CultivatorRenderer extends HumanoidMobRenderer<CultivatorEntity, CultivatorModel> {
    public CultivatorRenderer(EntityRendererProvider.Context context) {
        super(context, new CultivatorModel(context.bakeLayer(BossModels.CULTIVATOR)), 0.5f);
        var items = context.getItemRenderer();
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffer, int light, CultivatorEntity entity, float limbSwing,
                               float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
                if (!entity.isAirborne()) return;
                pose.pushPose();
                // ruang model terbalik: kaki ada di y = +1,5
                pose.translate(0, 1.55, 0);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.mulPose(Axis.ZP.rotationDegrees(135));
                pose.scale(2.2f, 2.2f, 2.2f);
                items.renderStatic(new ItemStack(ModContent.FLYING_SWORD.get()), ItemDisplayContext.FIXED, light,
                        OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
                pose.popPose();
            }
        });
    }

    @Override
    public void render(CultivatorEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        if (entity.isMeditating()) pose.translate(0, -0.52, 0);
        super.render(entity, yaw, partialTick, pose, buffer, light);
        pose.popPose();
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
