package com.mrlowpr.jalandao.path;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class SiteData extends SavedData {
   private final CompoundTag tag;

   private SiteData(CompoundTag tag) {
      this.tag = tag;
   }

   public static SiteData get(ServerLevel level) {
      return (SiteData)level.getServer().overworld().getDataStorage().computeIfAbsent(SiteData::new, () -> new SiteData(new CompoundTag()), "jalandao_sites");
   }

   public CompoundTag save(CompoundTag out) {
      return out.merge(this.tag);
   }

   public int camps(Origin origin) {
      return this.tag.getInt(origin.id() + "_camps");
   }

   public BlockPos center(Origin origin) {
      return this.tag.contains(origin.id()) ? BlockPos.of(this.tag.getLong(origin.id())) : null;
   }

   public BlockPos hall(Origin origin) {
      String key = origin.id() + "_hall";
      return this.tag.contains(key) ? BlockPos.of(this.tag.getLong(key)) : null;
   }

   public void hall(Origin origin, BlockPos at) {
      this.tag.putLong(origin.id() + "_hall", at.asLong());
      this.setDirty();
   }

   public void addCamp(Origin origin, BlockPos at) {
      if (!this.tag.contains(origin.id())) {
         this.tag.putLong(origin.id(), at.asLong());
      }

      this.tag.putInt(origin.id() + "_camps", this.camps(origin) + 1);
      this.setDirty();
   }
}
