package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastEntity;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.beast.BeastShape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

   public BeastModel(ModelPart var1, BeastKind var2) {
      this.root = var1;
      HashMap var3 = new HashMap();

      for (BeastShape.Bone var5 : BeastShape.of(var2).bones) {
         ModelPart var6 = var5.parent == null ? var1 : (ModelPart)var3.get(var5.parent.name);
         ModelPart var7 = var6.getChild(var5.name);
         var3.put(var5.name, var7);
         this.parts.add(new BeastModel.Part(var7, var5.name));
      }
   }

   public static ModelLayerLocation layer(BeastKind var0) {
      return new ModelLayerLocation(JalanDao.id("beast_" + var0.id), "main");
   }

   public static LayerDefinition create(BeastKind var0) {
      BeastShape var1 = BeastShape.of(var0);
      MeshDefinition var2 = new MeshDefinition();
      HashMap var3 = new HashMap();

      for (BeastShape.Bone var5 : var1.bones) {
         CubeListBuilder var6 = CubeListBuilder.create();

         for (BeastShape.Box var8 : var5.boxes) {
            var6.texOffs(var8.u, var8.v)
               .addBox((float)var8.x, (float)(-(var8.y + var8.h)), (float)(-(var8.z + var8.d)), (float)var8.w, (float)var8.h, (float)var8.d);
         }

         BeastShape.Bone var12 = var5.parent;
         float var13 = var5.x - (var12 == null ? 0.0F : var12.x);
         float var9 = 24.0F - var5.y - (var12 == null ? 0.0F : 24.0F - var12.y);
         float var10 = -var5.z + (var12 == null ? 0.0F : var12.z);
         PartDefinition var11 = var12 == null ? var2.getRoot() : (PartDefinition)var3.get(var12.name);
         var3.put(var5.name, var11.addOrReplaceChild(var5.name, var6, PartPose.offsetAndRotation(var13, var9, var10, var5.rx, var5.ry, var5.rz)));
      }

      return LayerDefinition.create(var2, 256, var1.textureHeight);
   }

   public ModelPart root() {
      return this.root;
   }

   public void setupAnim(BeastEntity var1, float var2, float var3, float var4, float var5, float var6) {
      this.root.getAllParts().forEach(ModelPart::resetPose);
      boolean var7 = var1.isCasting();
      boolean var8 = !var1.onGround();
      int var9 = 0;
      int var10 = 0;

      for (BeastModel.Part var12 : this.parts) {
         String var13 = var12.name();
         ModelPart var14 = var12.part();
         if (var13.startsWith("leg_")) {
            float var15 = var13.startsWith("leg_a") ? 0.0F : (float) Math.PI;
            var14.xRot = var14.xRot + Mth.cos(var2 * 0.6662F + var15) * var3;
         } else if (var13.equals("head")) {
            var14.yRot += var5 * (float) (Math.PI / 180.0) * 0.6F;
            var14.xRot += var6 * (float) (Math.PI / 180.0) * 0.6F - (var7 ? 0.25F : 0.0F);
         } else if (var13.equals("jaw")) {
            var14.xRot = var14.xRot + (var7 ? 0.55F : 0.04F + Mth.sin(var4 * 0.08F) * 0.04F);
         } else if (var13.startsWith("tail")) {
            var14.yRot = var14.yRot + Mth.sin(var4 * 0.1F + (float)(var9++) * 0.6F) * 0.18F;
         } else if (var13.startsWith("seg")) {
            var14.yRot = var14.yRot + Mth.sin(var4 * 0.12F - (float)(var10++) * 0.75F + var2 * 0.5F) * (0.09F + var3 * 0.12F);
         } else if (var13.startsWith("wing_")) {
            float var16 = var13.startsWith("wing_l") ? 1.0F : -1.0F;
            var14.zRot = var14.zRot + var16 * Mth.sin(var4 * (var8 ? 0.45F : 0.08F)) * (var8 ? 0.55F : 0.07F);
         } else if (var13.startsWith("claw")) {
            var14.yRot = var14.yRot + (float)(var13.equals("claw_l") ? 1 : -1) * (var7 ? 0.35F : Mth.sin(var4 * 0.09F) * 0.08F);
         } else if (var13.startsWith("sting") && var13.equals("sting1")) {
            var14.xRot = var14.xRot + (var7 ? 0.45F : Mth.sin(var4 * 0.07F) * 0.08F);
         }
      }
   }

   private static record Part(ModelPart part, String name) {
   }
}
