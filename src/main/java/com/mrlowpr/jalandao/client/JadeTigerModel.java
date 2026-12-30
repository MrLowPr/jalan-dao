package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.JadeTigerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class JadeTigerModel extends HierarchicalModel<JadeTigerEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightFront;
    private final ModelPart leftFront;
    private final ModelPart rightHind;
    private final ModelPart leftHind;

    public JadeTigerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.rightFront = root.getChild("right_front_leg");
        this.leftFront = root.getChild("left_front_leg");
        this.rightHind = root.getChild("right_hind_leg");
        this.leftHind = root.getChild("left_hind_leg");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(JadeTigerEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float swing = Mth.cos(limbSwing * 0.6662f) * 1.2f * limbSwingAmount;
        rightFront.xRot = swing;
        leftHind.xRot = swing;
        leftFront.xRot = -swing;
        rightHind.xRot = -swing;
        tail.yRot = Mth.sin(age * 0.12f) * 0.35f;
        // ancang-ancang: kepala merunduk, ekor terangkat
        tail.xRot = entity.isCasting() ? 1.1f : 0.6f;
        if (entity.isCasting()) {
            head.xRot += 0.45f;
            rightFront.xRot = -0.5f;
            leftFront.xRot = -0.5f;
        }
    }
}
