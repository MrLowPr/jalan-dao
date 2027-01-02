package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BossModels {
   public static final ModelLayerLocation TIGER = layer("jade_tiger");
   public static final ModelLayerLocation REMNANT = layer("tomb_remnant");
   public static final ModelLayerLocation ELDER = layer("blood_elder");
   public static final ModelLayerLocation CULTIVATOR = layer("cultivator");

   private BossModels() {
   }

   private static ModelLayerLocation layer(String name) {
      return new ModelLayerLocation(JalanDao.id(name), "main");
   }

   public static LayerDefinition tiger() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -6.0F, -12.0F, 14.0F, 12.0F, 24.0F), PartPose.offset(0.0F, 9.0F, 2.0F)
      );
      PartDefinition head = root.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(78, 0)
            .addBox(-6.0F, -5.0F, -10.0F, 12.0F, 10.0F, 10.0F)
            .texOffs(78, 22)
            .addBox(-3.0F, 1.0F, -14.0F, 6.0F, 4.0F, 4.0F),
         PartPose.offset(0.0F, 6.0F, -9.0F)
      );
      head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(100, 22).addBox(-6.0F, -8.0F, -5.0F, 3.0F, 3.0F, 2.0F), PartPose.ZERO);
      head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(100, 22).addBox(3.0F, -8.0F, -5.0F, 3.0F, 3.0F, 2.0F), PartPose.ZERO);
      CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 38).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F);
      root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-5.0F, 12.0F, -7.0F));
      root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(5.0F, 12.0F, -7.0F));
      root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-5.0F, 12.0F, 11.0F));
      root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(5.0F, 12.0F, 11.0F));
      root.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(24, 38).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 14.0F),
         PartPose.offsetAndRotation(0.0F, 6.0F, 13.0F, 0.6F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(mesh, 128, 64);
   }

   private static MeshDefinition robed() {
      MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      mesh.getRoot()
         .getChild("body")
         .addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, 11.0F, -2.5F, 9.0F, 11.0F, 5.0F), PartPose.ZERO);
      return mesh;
   }

   public static LayerDefinition remnant() {
      return LayerDefinition.create(robed(), 64, 64);
   }

   public static LayerDefinition elder() {
      MeshDefinition mesh = robed();
      PartDefinition head = mesh.getRoot().getChild("head");
      CubeListBuilder horn = CubeListBuilder.create().texOffs(32, 32).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
      head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-3.0F, -7.0F, -2.0F, 0.2F, 0.0F, -0.45F));
      head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 0.2F, 0.0F, 0.45F));
      return LayerDefinition.create(mesh, 64, 64);
   }
}
