package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.beast.BeastShape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class BeastModel extends HierarchicalModel<BeastEntity> {
   private final ModelPart root;
   private final List<BeastModel.Part> parts = new ArrayList<>();

   public BeastModel(ModelPart root, BeastKind kind) {
      this.root = root;
      Map<String, ModelPart> found = new HashMap<>();

      for (BeastShape.Bone bone : BeastShape.of(kind).bones) {
         ModelPart parent = bone.parent == null ? root : found.get(bone.parent.name);
         ModelPart part = parent.getChild(bone.name);
         found.put(bone.name, part);
         this.parts.add(new BeastModel.Part(part, bone.name));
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
            cubes.texOffs(box.u, box.v)
               .addBox((float)box.x, (float)(-(box.y + box.h)), (float)(-(box.z + box.d)), (float)box.w, (float)box.h, (float)box.d);
         }

         BeastShape.Bone up = bone.parent;
         float x = bone.x - (up == null ? 0.0F : up.x);
         float y = 24.0F - bone.y - (up == null ? 0.0F : 24.0F - up.y);
         float z = -bone.z + (up == null ? 0.0F : up.z);
         PartDefinition parent = up == null ? mesh.getRoot() : made.get(up.name);
         made.put(bone.name, parent.addOrReplaceChild(bone.name, cubes, PartPose.offsetAndRotation(x, y, z, bone.rx, bone.ry, bone.rz)));
      }

      return LayerDefinition.create(mesh, 256, shape.textureHeight);
   }

   public ModelPart root() {
      return this.root;
   }

   public void setupAnim(BeastEntity beast, float swing, float amount, float age, float yaw, float pitch) {
      this.root.getAllParts().forEach(ModelPart::resetPose);
      boolean casting = beast.isCasting();
      boolean airborne = !beast.onGround();
      int tail = 0;
      int segment = 0;

      for (BeastModel.Part p : this.parts) {
         String name = p.name();
         ModelPart part = p.part();
         if (name.startsWith("leg_")) {
            float phase = name.startsWith("leg_a") ? 0.0F : (float) Math.PI;
            part.xRot = part.xRot + Mth.cos(swing * 0.6662F + phase) * amount;
         } else if (name.equals("head")) {
            part.yRot += yaw * (float) (Math.PI / 180.0) * 0.6F;
            part.xRot += pitch * (float) (Math.PI / 180.0) * 0.6F - (casting ? 0.25F : 0.0F);
         } else if (name.equals("jaw")) {
            part.xRot = part.xRot + (casting ? 0.55F : 0.04F + Mth.sin(age * 0.08F) * 0.04F);
         } else if (name.startsWith("tail")) {
            part.yRot = part.yRot + Mth.sin(age * 0.1F + (float)(tail++) * 0.6F) * 0.18F;
         } else if (name.startsWith("seg")) {
            part.yRot = part.yRot + Mth.sin(age * 0.12F - (float)(segment++) * 0.75F + swing * 0.5F) * (0.09F + amount * 0.12F);
         } else if (name.startsWith("wing_")) {
            float side = name.startsWith("wing_l") ? 1.0F : -1.0F;
            part.zRot = part.zRot + side * Mth.sin(age * (airborne ? 0.45F : 0.08F)) * (airborne ? 0.55F : 0.07F);
         } else if (name.startsWith("claw")) {
            part.yRot = part.yRot + (float)(name.equals("claw_l") ? 1 : -1) * (casting ? 0.35F : Mth.sin(age * 0.09F) * 0.08F);
         } else if (name.startsWith("sting") && name.equals("sting1")) {
            part.xRot = part.xRot + (casting ? 0.45F : Mth.sin(age * 0.07F) * 0.08F);
         }
      }
   }

   private static record Part(ModelPart part, String name) {
   }
}
