package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.BossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Model manusia yang mengangkat kedua tangan saat menyiapkan jurus. */
public class BossHumanoidModel<T extends BossEntity> extends HumanoidModel<T> {
    public BossHumanoidModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        if (!entity.isCasting()) return;
        float sway = Mth.sin(age * 0.6f) * 0.1f;
        rightArm.xRot = -2.5f + sway;
        leftArm.xRot = -2.5f - sway;
        rightArm.zRot = 0.3f;
        leftArm.zRot = -0.3f;
    }
}
