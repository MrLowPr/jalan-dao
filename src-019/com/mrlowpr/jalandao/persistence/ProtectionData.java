package com.mrlowpr.jalandao.persistence;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

public class ProtectionData extends SavedData {
   private static final String NAME = "jalandao_protection";
   private final List<BoundingBox> areas = new ArrayList<>();

   public static ProtectionData get(ServerLevel var0) {
      return (ProtectionData)var0.getDataStorage().computeIfAbsent(ProtectionData::load, ProtectionData::new, "jalandao_protection");
   }

   private static ProtectionData load(CompoundTag var0) {
      ProtectionData var1 = new ProtectionData();
      int[] var2 = var0.getIntArray("areas");

      for (byte var3 = 0; var3 + 5 < var2.length; var3 += 6) {
         var1.areas.add(new BoundingBox(var2[var3], var2[var3 + 1], var2[var3 + 2], var2[var3 + 3], var2[var3 + 4], var2[var3 + 5]));
      }

      return var1;
   }

   public CompoundTag save(CompoundTag var1) {
      int[] var2 = new int[this.areas.size() * 6];
      int var3 = 0;

      for (BoundingBox var5 : this.areas) {
         var2[var3++] = var5.minX();
         var2[var3++] = var5.minY();
         var2[var3++] = var5.minZ();
         var2[var3++] = var5.maxX();
         var2[var3++] = var5.maxY();
         var2[var3++] = var5.maxZ();
      }

      var1.putIntArray("areas", var2);
      return var1;
   }

   public void add(BoundingBox var1) {
      this.areas.add(var1);
      this.setDirty();
   }

   public boolean contains(BlockPos var1) {
      for (BoundingBox var3 : this.areas) {
         if (var3.isInside(var1)) {
            return true;
         }
      }

      return false;
   }
}
