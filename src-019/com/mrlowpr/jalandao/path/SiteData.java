package com.mrlowpr.jalandao.path;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class SiteData extends SavedData {
   private final CompoundTag tag;

   private SiteData(CompoundTag var1) {
      this.tag = var1;
   }

   public static SiteData get(ServerLevel var0) {
      return (SiteData)var0.getServer().overworld().getDataStorage().computeIfAbsent(SiteData::new, () -> new SiteData(new CompoundTag()), "jalandao_sites");
   }

   public CompoundTag save(CompoundTag var1) {
      return var1.merge(this.tag);
   }

   public int camps(Origin var1) {
      return this.tag.getInt(var1.id() + "_camps");
   }

   public BlockPos center(Origin var1) {
      return this.tag.contains(var1.id()) ? BlockPos.of(this.tag.getLong(var1.id())) : null;
   }

   public BlockPos hall(Origin var1) {
      String var2 = var1.id() + "_hall";
      return this.tag.contains(var2) ? BlockPos.of(this.tag.getLong(var2)) : null;
   }

   public void hall(Origin var1, BlockPos var2) {
      this.tag.putLong(var1.id() + "_hall", var2.asLong());
      this.setDirty();
   }

   public void addCamp(Origin var1, BlockPos var2) {
      if (!this.tag.contains(var1.id())) {
         this.tag.putLong(var1.id(), var2.asLong());
      }

      this.tag.putInt(var1.id() + "_camps", this.camps(var1) + 1);
      this.setDirty();
   }
}
