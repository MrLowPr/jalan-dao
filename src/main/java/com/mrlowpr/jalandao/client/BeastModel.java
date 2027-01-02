package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.beast.BeastShape;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Model monster dibangun dari BeastShape dan digerakkan menurut nama tulangnya. */
public class BeastModel extends HierarchicalModel<BeastEntity> {
    private record Part(ModelPart part, String name) {}

    private final ModelPart root;
    private final List<Part> parts = new ArrayList<>();

    public BeastModel(ModelPart root, BeastKind kind) {
        this.root = root;
        Map<String, ModelPart> found = new HashMap<>();
        for (BeastShape.Bone bone : BeastShape.of(kind).bones) {
            ModelPart parent = bone.parent == null ? root : found.get(bone.parent.name);
            ModelPart part = parent.getChild(bone.name);
            found.put(bone.name, part);
            parts.add(new Part(part, bone.name));
        }
    }

    public static ModelLayerLocation layer(BeastKind kind) {
        return new ModelLayerLocation(JalanDao.id("beast_" + kind.id), "main");
    }

    public static LayerDefinition create(BeastKind kind) {
        BeastShape shape = BeastShape.of(kind);
        MeshDefinition mesh = new MeshDefinition();
        Map<String, PartDefinition> made = new HashMap<>();
        for (BeastShape.Bone bone : shape.bones) {
            CubeListBuilder cubes = CubeListBuilder.create();
            for (BeastShape.Box box : bone.boxes) {
                // koordinat ModelPart: y ke bawah, depan ke -z
                cubes.texOffs(box.u, box.v).addBox(box.x, -(box.y + box.h), -(box.z + box.d), box.w, box.h, box.d);
            }
            BeastShape.Bone up = bone.parent;
            float x = bone.x - (up == null ? 0 : up.x);
            float y = 24 - bone.y - (up == null ? 0 : 24 - up.y);
            float z = -bone.z + (up == null ? 0 : up.z);
            PartDefinition parent = up == null ? mesh.getRoot() : made.get(up.name);
            made.put(bone.name, parent.addOrReplaceChild(bone.name, cubes,
                    PartPose.offsetAndRotation(x, y, z, bone.rx, bone.ry, bone.rz)));
        }
        return LayerDefinition.create(mesh, BeastShape.TEXTURE_WIDTH, shape.textureHeight);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(BeastEntity beast, float swing, float amount, float age, float yaw, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean casting = beast.isCasting();
        boolean airborne = !beast.onGround();
        int tail = 0;
        int segment = 0;
        for (Part p : parts) {
            String name = p.name();
            ModelPart part = p.part();
            if (name.startsWith("leg_")) {
                float phase = name.startsWith("leg_a") ? 0 : Mth.PI;
                part.xRot += Mth.cos(swing * 0.6662f + phase) * amount;
            } else if (name.equals("head")) {
                part.yRot += yaw * Mth.DEG_TO_RAD * 0.6f;
                part.xRot += pitch * Mth.DEG_TO_RAD * 0.6f - (casting ? 0.25f : 0);
            } else if (name.equals("jaw")) {
                part.xRot += casting ? 0.55f : 0.04f + Mth.sin(age * 0.08f) * 0.04f;
            } else if (name.startsWith("tail")) {
                part.yRot += Mth.sin(age * 0.1f + tail++ * 0.6f) * 0.18f;
            } else if (name.startsWith("seg")) {
                part.yRot += Mth.sin(age * 0.12f - segment++ * 0.75f + swing * 0.5f) * (0.09f + amount * 0.12f);
            } else if (name.startsWith("wing_")) {
                float side = name.startsWith("wing_l") ? 1 : -1;
                part.zRot += side * Mth.sin(age * (airborne ? 0.45f : 0.08f)) * (airborne ? 0.55f : 0.07f);
            } else if (name.startsWith("claw")) {
                part.yRot += (name.equals("claw_l") ? 1 : -1) * (casting ? 0.35f : Mth.sin(age * 0.09f) * 0.08f);
            } else if (name.startsWith("sting") && name.equals("sting1")) {
                part.xRot += casting ? 0.45f : Mth.sin(age * 0.07f) * 0.08f;
            }
        }
    }
}
