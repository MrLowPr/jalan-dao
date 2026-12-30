package com.mrlowpr.jalandao.mixin;

import com.mrlowpr.jalandao.client.ClientHooks;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mengubah pose model pemain menjadi bersila selama meditasi. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void jalandao$sitCrossLegged(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                         float age, float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player) || !ClientHooks.MEDITATORS.contains(entity.getId())) return;
        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        float breath = Mth.sin(age * 0.07f) * 0.03f;

        // kaki ke depan lalu menyilang; sedikit beda tinggi supaya tidak saling tembus rata
        jalandao$rotate(model.rightLeg, -1.52f, -0.75f, 0);
        jalandao$rotate(model.leftLeg, -1.36f, 0.75f, 0);
        // tangan bertemu di depan perut (dantian)
        jalandao$rotate(model.rightArm, -0.75f + breath, -0.45f, 0);
        jalandao$rotate(model.leftArm, -0.75f + breath, 0.45f, 0);
        jalandao$rotate(model.head, 0.15f, 0, 0);

        model.hat.copyFrom(model.head);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
    }

    private static void jalandao$rotate(ModelPart part, float x, float y, float z) {
        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }
}
