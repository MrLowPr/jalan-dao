package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.npc.NpcKind;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
        if (entity.kind() == NpcKind.GEROBAK) {
            pose.mulPose(Axis.YP.rotationDegrees(-net.minecraft.util.Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
            // bak gerobak di belakang, dua roda, dan dua gagang ke tangan penarik
            part(pose, buffer, light, Blocks.BARREL.defaultBlockState(), -0.45, 0.35, -1.75, 0.9f, 0.65f, 1.0f);
            for (double side : new double[]{-0.6, 0.48}) {
                part(pose, buffer, light, Blocks.SPRUCE_PLANKS.defaultBlockState(), side, 0.0, -1.55, 0.12f, 0.65f, 0.65f);
            }
            for (double side : new double[]{-0.4, 0.32}) {
                part(pose, buffer, light, Blocks.SPRUCE_PLANKS.defaultBlockState(), side, 0.65, -0.8, 0.08f, 0.08f, 0.85f);
            }
        }
        pose.popPose();
    }

    private static void part(PoseStack pose, MultiBufferSource buffer, int light, BlockState state,
                             double x, double y, double z, float w, float h, float d) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(w, h, d);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffer, light, OverlayTexture.NO_OVERLAY);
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
