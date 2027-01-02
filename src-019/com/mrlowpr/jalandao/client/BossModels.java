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

   private static ModelLayerLocation layer(String var0) {
      return new ModelLayerLocation(JalanDao.id(var0), "main");
   }

   public static LayerDefinition tiger() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-7.0F, -6.0F, -12.0F, 14.0F, 12.0F, 24.0F)
            .texOffs(0, 65)
            .addBox(-9.0F, -6.0F, -13.0F, 18.0F, 10.0F, 11.0F)
            .texOffs(67, 71)
            .addBox(-6.0F, -9.0F, -12.0F, 12.0F, 4.0F, 15.0F),
         PartPose.offset(0.0F, 9.0F, 2.0F)
      );

      for (int var6 : new int[]{-1, 1}) {
         var2.addOrReplaceChild(
            "armor_" + var6,
            CubeListBuilder.create().texOffs(0, 91).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 8.0F, 13.0F),
            PartPose.offsetAndRotation((float)var6 * 7.0F, -2.0F, -5.0F, 0.08F, 0.0F, (float)var6 * 0.27F)
         );
         var2.addOrReplaceChild(
            "mane_" + var6,
            CubeListBuilder.create().texOffs(42, 97).addBox(-2.0F, -5.0F, -4.0F, 5.0F, 12.0F, 8.0F),
            PartPose.offsetAndRotation((float)var6 * 6.0F, -3.0F, -11.0F, 0.18F, 0.0F, (float)var6 * 0.34F)
         );
      }

      PartDefinition var7 = var1.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(78, 0)
            .addBox(-6.0F, -5.0F, -10.0F, 12.0F, 10.0F, 10.0F)
            .texOffs(78, 22)
            .addBox(-3.0F, 1.0F, -14.0F, 6.0F, 4.0F, 4.0F)
            .texOffs(78, 94)
            .addBox(-5.0F, -7.0F, -10.5F, 10.0F, 3.0F, 5.0F)
            .texOffs(108, 96)
            .addBox(-4.0F, 4.0F, -13.0F, 2.0F, 5.0F, 2.0F)
            .texOffs(108, 96)
            .addBox(2.0F, 4.0F, -13.0F, 2.0F, 5.0F, 2.0F),
         PartPose.offset(0.0F, 6.0F, -9.0F)
      );
      var7.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(100, 22).addBox(-6.0F, -8.0F, -5.0F, 3.0F, 3.0F, 2.0F), PartPose.ZERO);
      var7.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(100, 22).addBox(3.0F, -8.0F, -5.0F, 3.0F, 3.0F, 2.0F), PartPose.ZERO);
      CubeListBuilder var8 = CubeListBuilder.create().texOffs(0, 38).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F);
      var1.addOrReplaceChild("right_front_leg", var8, PartPose.offset(-5.0F, 12.0F, -7.0F));
      var1.addOrReplaceChild("left_front_leg", var8, PartPose.offset(5.0F, 12.0F, -7.0F));
      var1.addOrReplaceChild("right_hind_leg", var8, PartPose.offset(-5.0F, 12.0F, 11.0F));
      var1.addOrReplaceChild("left_hind_leg", var8, PartPose.offset(5.0F, 12.0F, 11.0F));
      PartDefinition var9 = var1.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(24, 38).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 14.0F),
         PartPose.offsetAndRotation(0.0F, 6.0F, 13.0F, 0.6F, 0.0F, 0.0F)
      );
      var9.addOrReplaceChild(
         "tail_blade",
         CubeListBuilder.create().texOffs(0, 115).addBox(-2.5F, -2.0F, -1.0F, 5.0F, 4.0F, 8.0F),
         PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, -0.31F, 0.19F, 0.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   private static MeshDefinition robed(boolean var0) {
      MeshDefinition var1 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition var2 = var1.getRoot();
      PartDefinition var3 = var2.getChild("body");
      var3.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, 11.0F, -2.5F, 9.0F, 11.0F, 5.0F), PartPose.ZERO);
      var3.addOrReplaceChild(
         "mantle",
         CubeListBuilder.create()
            .texOffs(0, 64)
            .addBox(-6.5F, -1.0F, -3.5F, 13.0F, 4.0F, 7.0F)
            .texOffs(43, 65)
            .addBox(-4.5F, 5.0F, -3.0F, 9.0F, 4.0F, 6.0F),
         PartPose.ZERO
      );
      var3.addOrReplaceChild(
         "back_panel",
         CubeListBuilder.create().texOffs(0, 78).addBox(-5.5F, 0.0F, 0.0F, 11.0F, 17.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 2.5F, var0 ? 0.25F : 0.13F, 0.0F, 0.0F)
      );

      for (int var7 : new int[]{-1, 1}) {
         String var8 = var7 < 0 ? "right_arm" : "left_arm";
         var2.getChild(var8)
            .addOrReplaceChild("gauntlet", CubeListBuilder.create().texOffs(30, 82).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.ZERO);
         var3.addOrReplaceChild(
            "hem_" + var7,
            CubeListBuilder.create().texOffs(56, 80).addBox(-2.0F, 0.0F, -2.7F, 4.0F, 12.0F, 2.0F),
            PartPose.offsetAndRotation((float)var7 * 2.65F, 10.0F, 0.0F, 0.07F, 0.0F, (float)var7 * 0.09F)
         );
      }

      return var1;
   }

   public static LayerDefinition remnant() {
      MeshDefinition var0 = robed(false);
      PartDefinition var1 = var0.getRoot().getChild("head");
      var1.addOrReplaceChild(
         "crown",
         CubeListBuilder.create()
            .texOffs(0, 104)
            .addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 8.0F)
            .texOffs(38, 104)
            .addBox(-3.0F, -12.0F, -4.0F, 6.0F, 4.0F, 6.0F),
         PartPose.ZERO
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition elder() {
      MeshDefinition var0 = robed(true);
      PartDefinition var1 = var0.getRoot().getChild("head");
      CubeListBuilder var2 = CubeListBuilder.create().texOffs(32, 32).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
      var1.addOrReplaceChild("right_horn", var2, PartPose.offsetAndRotation(-3.0F, -7.0F, -2.0F, 0.2F, 0.0F, -0.45F));
      var1.addOrReplaceChild("left_horn", var2, PartPose.offsetAndRotation(3.0F, -7.0F, -2.0F, 0.2F, 0.0F, 0.45F));
      PartDefinition var3 = var0.getRoot().getChild("body");

      for (int var7 : new int[]{-1, 1}) {
         var3.addOrReplaceChild(
            "spike_" + var7,
            CubeListBuilder.create()
               .texOffs(73, 80)
               .addBox(-2.0F, -8.0F, -2.0F, 4.0F, 10.0F, 4.0F)
               .texOffs(90, 80)
               .addBox(-1.0F, -12.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation((float)var7 * 5.5F, 0.0F, 1.5F, 0.27F, 0.0F, (float)var7 * 0.38F)
         );
      }

      return LayerDefinition.create(var0, 128, 128);
   }
}
