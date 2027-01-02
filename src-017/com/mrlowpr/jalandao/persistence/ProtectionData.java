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

   public static ProtectionData get(ServerLevel level) {
      return (ProtectionData)level.getDataStorage().computeIfAbsent(ProtectionData::load, ProtectionData::new, "jalandao_protection");
   }

   private static ProtectionData load(CompoundTag tag) {
      ProtectionData data = new ProtectionData();
      int[] raw = tag.getIntArray("areas");

      for (int i = 0; i + 5 < raw.length; i += 6) {
         data.areas.add(new BoundingBox(raw[i], raw[i + 1], raw[i + 2], raw[i + 3], raw[i + 4], raw[i + 5]));
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag) {
      int[] raw = new int[this.areas.size() * 6];
      int i = 0;

      for (BoundingBox box : this.areas) {
         raw[i++] = box.minX();
         raw[i++] = box.minY();
         raw[i++] = box.minZ();
         raw[i++] = box.maxX();
         raw[i++] = box.maxY();
         raw[i++] = box.maxZ();
      }

      tag.putIntArray("areas", raw);
      return tag;
   }

   public void add(BoundingBox box) {
      this.areas.add(box);
      this.setDirty();
   }

   public boolean contains(BlockPos pos) {
      for (BoundingBox box : this.areas) {
         if (box.isInside(pos)) {
            return true;
         }
      }

      return false;
   }
}
